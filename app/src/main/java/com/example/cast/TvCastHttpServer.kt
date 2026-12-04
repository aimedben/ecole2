package com.example.cast

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedOutputStream
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Embedded LAN HTTP server used when casting to Google Cast / Chromecast / Google TV
 * via the Default Media Receiver (`CC1AD845`) or local Android TV receiver.
 *
 * Uses an atomic latest-frame slot ("drop-old-keep-newest") and low-delay TCP socket options
 * so the TV always receives the freshest frame with zero buffer backlog.
 */
class TvCastHttpServer {

    private data class FramePacket(
        val version: Long,
        val bytes: ByteArray
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val currentPacket = AtomicReference(FramePacket(0L, ByteArray(0)))
    private val frameVersion = AtomicLong(0L)
    private val activeStreamClients = java.util.concurrent.atomic.AtomicInteger(0)
    private val frameMonitor = Object()

    @Volatile
    private var serverSocket: ServerSocket? = null

    @Volatile
    private var serverJob: Job? = null

    @Volatile
    var port: Int = DEFAULT_HTTP_PORT
        private set

    val isRunning: Boolean
        get() = serverJob?.isActive == true && serverSocket?.isClosed == false

    fun hasActiveStreamClients(): Boolean = activeStreamClients.get() > 0

    fun updateFrame(jpegBytes: ByteArray): Long {
        val ver = frameVersion.incrementAndGet()
        currentPacket.set(FramePacket(ver, jpegBytes))
        synchronized(frameMonitor) {
            frameMonitor.notifyAll()
        }
        return ver
    }

    fun currentVersion(): Long = frameVersion.get()

    fun buildFrameUrl(hostIp: String, version: Long = frameVersion.get()): String {
        return "http://$hostIp:$port/horizon-tv-$version.jpg"
    }

    fun buildLiveStreamUrl(hostIp: String): String {
        return "http://$hostIp:$port/horizon-live-stream.mjpg"
    }

    fun ensureStarted(): Int {
        if (isRunning) return port
        synchronized(this) {
            if (isRunning) return port
            val ss = runCatching { ServerSocket(DEFAULT_HTTP_PORT) }
                .getOrElse { ServerSocket(0) }
            serverSocket = ss
            port = ss.localPort
            serverJob = scope.launch {
                try {
                    while (isActive && !ss.isClosed) {
                        val client = ss.accept()
                        launch { handleClient(client) }
                    }
                } catch (err: Throwable) {
                    if (isActive) {
                        Log.w("TvCastHttpServer", "HTTP server stopped: ${err.message}")
                    }
                }
            }
            return port
        }
    }

    private fun handleClient(socket: Socket) {
        socket.use { sock ->
            runCatching {
                sock.tcpNoDelay = true
                runCatching { sock.trafficClass = 0x10 } // IPTOS_LOWDELAY
                runCatching { sock.sendBufferSize = 524_288 } // Large burst buffer prevents progressive trickle
                sock.soTimeout = 4000

                val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                val requestLine = reader.readLine() ?: return
                val parts = requestLine.split(" ")
                val method = parts.getOrElse(0) { "GET" }.uppercase()
                val path = parts.getOrElse(1) { "/" }

                // Consume remaining HTTP request headers before responding
                var line = reader.readLine()
                while (!line.isNullOrEmpty()) {
                    line = reader.readLine()
                }

                val rawOut = sock.getOutputStream()
                val out = BufferedOutputStream(rawOut, 131_072)

                if (method == "OPTIONS") {
                    val corsHeaders = buildString {
                        append("HTTP/1.1 204 No Content\r\n")
                        append("Access-Control-Allow-Origin: *\r\n")
                        append("Access-Control-Allow-Methods: GET, HEAD, OPTIONS\r\n")
                        append("Access-Control-Allow-Headers: *\r\n")
                        append("Connection: close\r\n\r\n")
                    }
                    out.write(corsHeaders.toByteArray(Charsets.US_ASCII))
                    out.flush()
                    return
                }

                if (path.startsWith("/status")) {
                    val body = "{\"status\":\"ok\",\"version\":${frameVersion.get()},\"cachedPhotos\":${StudentPhotoMemoryCache.cachedCount()},\"streamClients\":${activeStreamClients.get()}}"
                        .toByteArray(Charsets.UTF_8)
                    val headers = buildString {
                        append("HTTP/1.1 200 OK\r\n")
                        append("Content-Type: application/json\r\n")
                        append("Content-Length: ${body.size}\r\n")
                        append("Access-Control-Allow-Origin: *\r\n")
                        append("Cache-Control: no-store\r\n")
                        append("Connection: close\r\n\r\n")
                    }
                    out.write(headers.toByteArray(Charsets.US_ASCII))
                    if (method != "HEAD") {
                        out.write(body)
                    }
                    out.flush()
                    return
                }

                if (path.startsWith("/student-photo/")) {
                    val uid = path.removePrefix("/student-photo/").substringBefore(".jpg").substringBefore("?")
                    val photoBytes = StudentPhotoMemoryCache.getCompactJpegBytes(studentUid = uid)
                    if (photoBytes == null || photoBytes.isEmpty()) {
                        val notFound = "Not found".toByteArray(Charsets.UTF_8)
                        val headers = buildString {
                            append("HTTP/1.1 404 Not Found\r\n")
                            append("Content-Type: text/plain\r\n")
                            append("Content-Length: ${notFound.size}\r\n")
                            append("Access-Control-Allow-Origin: *\r\n")
                            append("Connection: close\r\n\r\n")
                        }
                        out.write(headers.toByteArray(Charsets.US_ASCII))
                        if (method != "HEAD") out.write(notFound)
                        out.flush()
                        return
                    }
                    val headers = buildString {
                        append("HTTP/1.1 200 OK\r\n")
                        append("Content-Type: image/jpeg\r\n")
                        append("Content-Length: ${photoBytes.size}\r\n")
                        append("Access-Control-Allow-Origin: *\r\n")
                        append("Cache-Control: public, max-age=86400\r\n")
                        append("Connection: close\r\n\r\n")
                    }
                    out.write(headers.toByteArray(Charsets.US_ASCII))
                    if (method != "HEAD") out.write(photoBytes)
                    out.flush()
                    return
                }

                if (path.startsWith("/horizon-live-stream")) {
                    val initialBoundary = "--$MJPEG_BOUNDARY\r\n".toByteArray(Charsets.US_ASCII)
                    val trailingBoundary = "\r\n--$MJPEG_BOUNDARY\r\n".toByteArray(Charsets.US_ASCII)
                    val streamHeaders = buildString {
                        append("HTTP/1.1 200 OK\r\n")
                        append("Content-Type: multipart/x-mixed-replace; boundary=$MJPEG_BOUNDARY\r\n")
                        append("Access-Control-Allow-Origin: *\r\n")
                        append("Cache-Control: no-store, no-cache, must-revalidate, max-age=0\r\n")
                        append("Pragma: no-cache\r\n")
                        append("X-Accel-Buffering: no\r\n")
                        append("Connection: close\r\n\r\n")
                    }
                    rawOut.write(streamHeaders.toByteArray(Charsets.US_ASCII))
                    rawOut.write(initialBoundary)
                    rawOut.flush()
                    if (method == "HEAD") return

                    runCatching { sock.soTimeout = 0 }
                    activeStreamClients.incrementAndGet()
                    try {
                        var lastSentVersion = -1L
                        var lastPushMs = System.currentTimeMillis()
                        while (isRunning && !sock.isClosed) {
                            val packet = currentPacket.get()
                            val now = System.currentTimeMillis()
                            val shouldKeepaliveRefresh = packet.bytes.isNotEmpty() && (now - lastPushMs >= 20_000L)
                            if (packet.bytes.isNotEmpty() && (packet.version != lastSentVersion || shouldKeepaliveRefresh)) {
                                lastSentVersion = packet.version
                                lastPushMs = now
                                val partHeader = buildString(64) {
                                    append("Content-Type: image/jpeg\r\nContent-Length: ")
                                    append(packet.bytes.size)
                                    append("\r\n\r\n")
                                }.toByteArray(Charsets.US_ASCII)
                                val chunk = ByteArray(partHeader.size + packet.bytes.size + trailingBoundary.size)
                                System.arraycopy(partHeader, 0, chunk, 0, partHeader.size)
                                System.arraycopy(packet.bytes, 0, chunk, partHeader.size, packet.bytes.size)
                                System.arraycopy(trailingBoundary, 0, chunk, partHeader.size + packet.bytes.size, trailingBoundary.size)
                                // Single unbuffered TCP burst + immediate trailing boundary causes Cast/Blink
                                // to decode and paint the frame instantaneously with zero parser buffering.
                                rawOut.write(chunk)
                                rawOut.flush()
                                if (currentPacket.get().version != lastSentVersion) {
                                    continue
                                }
                            }
                            synchronized(frameMonitor) {
                                if (isRunning && currentPacket.get().version == lastSentVersion) {
                                    frameMonitor.wait(500L)
                                }
                            }
                        }
                    } finally {
                        activeStreamClients.decrementAndGet()
                    }
                    return
                }

                val bytes = currentPacket.get().bytes
                if (bytes.isEmpty()) {
                    val emptyMsg = "Frame not ready".toByteArray(Charsets.UTF_8)
                    val headers = buildString {
                        append("HTTP/1.1 503 Service Unavailable\r\n")
                        append("Content-Type: text/plain\r\n")
                        append("Content-Length: ${emptyMsg.size}\r\n")
                        append("Access-Control-Allow-Origin: *\r\n")
                        append("Retry-After: 1\r\n")
                        append("Connection: close\r\n\r\n")
                    }
                    out.write(headers.toByteArray(Charsets.US_ASCII))
                    if (method != "HEAD") out.write(emptyMsg)
                    out.flush()
                    return
                }

                val headers = buildString {
                    append("HTTP/1.1 200 OK\r\n")
                    append("Content-Type: image/jpeg\r\n")
                    append("Content-Length: ${bytes.size}\r\n")
                    append("Accept-Ranges: none\r\n")
                    append("Access-Control-Allow-Origin: *\r\n")
                    append("Cache-Control: no-store, no-cache, must-revalidate, max-age=0\r\n")
                    append("Pragma: no-cache\r\n")
                    append("Connection: close\r\n\r\n")
                }
                out.write(headers.toByteArray(Charsets.US_ASCII))
                if (method != "HEAD") {
                    out.write(bytes)
                }
                out.flush()
            }
        }
    }

    fun stop() {
        synchronized(this) {
            runCatching { serverSocket?.close() }
            serverSocket = null
            serverJob?.cancel()
            serverJob = null
        }
        synchronized(frameMonitor) {
            frameMonitor.notifyAll()
        }
    }

    companion object {
        const val DEFAULT_HTTP_PORT = 8943
        const val MJPEG_BOUNDARY = "horizonframe"
    }
}
