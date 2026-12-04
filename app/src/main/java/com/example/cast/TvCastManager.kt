package com.example.cast

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.mediarouter.media.MediaRouteSelector
import androidx.mediarouter.media.MediaRouter
import com.example.ui.i18n.HorizonStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.vision.DetectedFaceBox
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

import com.example.data.local.entity.StudentEntity
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import java.io.BufferedOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

@Serializable
data class TvCastEvent(
    val type: String, // ACCEPTED, ALREADY_CHECKED_IN, UNKNOWN, TEST, STREAM_STATUS, PHOTO_SYNC
    val studentUid: String = "",
    val displayName: String = "",
    val className: String = "",
    val gender: String = "F",
    val timeFormatted: String = "",
    val presentCount: Int = 0,
    val remainingCount: Int = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val profilePhotoUri: String? = null,
    val liveStreamUrl: String? = null,
    val schoolName: String? = null,
    val photoBase64: String? = null,
    val todayMealDayIndex: Int? = null,
    val todayMealMainDish: String = "",
    val todayMealSideDish: String = "",
    val todayMealDessert: String = "",
    val todayMealStyleKey: String = "",
    val todayMealMainPhotoUri: String? = null,
    val todayMealSidePhotoUri: String? = null,
    val todayMealDessertPhotoUri: String? = null
)

enum class CastMediaMode {
    NONE,
    STATIC_WELCOME_SNAPSHOT,
    LIVE_CAMERA_MJPEG
}

enum class CastDeviceTransport {
    GOOGLE_CAST,
    LOCAL_ANDROID_TV
}

data class DiscoveredTvDevice(
    val id: String,
    val name: String,
    val transport: CastDeviceTransport,
    val hostAddress: String? = null,
    val port: Int = LOCAL_TV_PORT,
    val mediaRouteId: String? = null
)

data class CastConnectionState(
    val isScanning: Boolean = false,
    val discoveredDevices: List<DiscoveredTvDevice> = emptyList(),
    val connectedDevice: DiscoveredTvDevice? = null,
    val googleCastAvailable: Boolean = false,
    val googleCastStatusNote: String = "",
    val lastBroadcastSummary: String? = null
)

const val LOCAL_TV_SERVICE_TYPE = "_ecolehorizon._tcp."
const val LOCAL_TV_SERVICE_NAME = "TV Cantine - École"
const val LOCAL_TV_PORT = 8942

class TvCastManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val localTvSendDispatcher = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "HorizonLocalTvSender").apply { isDaemon = true }
    }.asCoroutineDispatcher()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val json = Json { ignoreUnknownKeys = true }

    private val httpServer = TvCastHttpServer()
    private val frameRenderer = TvFrameRenderer(context)

    private val _state = MutableStateFlow(CastConnectionState())
    val state: StateFlow<CastConnectionState> = _state.asStateFlow()

    private val nsdManager: NsdManager? by lazy {
        context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    }

    private var castContext: CastContext? = null
    private var mediaRouter: MediaRouter? = null
    private var routeSelector: MediaRouteSelector? = null
    private var activeCastSession: CastSession? = null
    private var nsdDiscoveryListener: NsdManager.DiscoveryListener? = null
    private var activeRouteCallback: MediaRouter.Callback? = null

    private var currentLanguage: String = "FR"
    private fun strings(): HorizonStrings = stringsForLanguage(currentLanguage)

    @Volatile
    private var latestSnapshot: TvDisplaySnapshot = TvDisplaySnapshot(languageCode = currentLanguage)

    @Volatile
    private var latestActiveStudents: List<StudentEntity> = emptyList()

    @Volatile
    private var isCameraLiveStreaming: Boolean = false

    @Volatile
    private var loadedCastMediaMode: CastMediaMode = CastMediaMode.NONE

    @Volatile
    private var usePersistentMjpegStream: Boolean = true

    @Volatile
    private var isPersistentStreamLoadedOnCast: Boolean = false

    @Volatile
    private var mjpegStreamLoadedAtMs: Long = 0L

    @Volatile
    private var lastLoadedSnapshotKey: String? = null

    @Volatile
    private var lastLocalTvSnapshotKey: String? = null

    @Volatile
    private var pendingForceReload: Boolean = false

    @Volatile
    private var cachedLanIp: String? = null

    @Volatile
    private var cachedLanIpAtMs: Long = 0L

    private val isEncodingLiveFrame = AtomicBoolean(false)
    private val isPriorityCastRenderActive = AtomicBoolean(false)
    private val cameraStreamGeneration = AtomicLong(0L)
    private val castRenderGeneration = AtomicLong(0L)

    private var castRenderJob: Job? = null
    private var prewarmJob: Job? = null
    private var photoSyncJob: Job? = null
    private var localKeepaliveJob: Job? = null
    private var castSdkInitState: String = "NONE" // GMS_MISSING, READY, UNAVAILABLE

    private val localSocketLock = Any()
    private var persistentLocalHost: String? = null
    private var persistentLocalPort: Int = LOCAL_TV_PORT
    private var persistentLocalSocket: Socket? = null
    private var persistentLocalOut: BufferedOutputStream? = null

    private val castRoutes = linkedMapOf<String, MediaRouter.RouteInfo>()
    private val nsdDevices = linkedMapOf<String, DiscoveredTvDevice>()
    private val syncedPhotoSignaturesByDeviceId = ConcurrentHashMap<String, MutableMap<String, String>>()

    private val sessionListener = object : SessionManagerListener<CastSession> {
        override fun onSessionStarting(session: CastSession) {}
        override fun onSessionStarted(session: CastSession, sessionId: String) {
            onGoogleCastSessionReady(session, sessionId)
        }

        override fun onSessionStartFailed(session: CastSession, error: Int) {
            activeCastSession = null
            resetCastMediaTracking()
            httpServer.stop()
            _state.value = _state.value.copy(
                connectedDevice = null,
                googleCastStatusNote = String.format(strings().castStatusFailedFmt, error)
            )
        }

        override fun onSessionEnding(session: CastSession) {}
        override fun onSessionEnded(session: CastSession, error: Int) {
            activeCastSession = null
            resetCastMediaTracking()
            httpServer.stop()
            if (_state.value.connectedDevice?.transport == CastDeviceTransport.GOOGLE_CAST) {
                _state.value = _state.value.copy(
                    connectedDevice = null,
                    lastBroadcastSummary = null
                )
            }
        }

        override fun onSessionResuming(session: CastSession, sessionId: String) {}
        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
            onGoogleCastSessionReady(session, session.sessionId ?: "resumed")
        }

        override fun onSessionResumeFailed(session: CastSession, error: Int) {
            activeCastSession = null
            resetCastMediaTracking()
            httpServer.stop()
        }

        override fun onSessionSuspended(session: CastSession, reason: Int) {}
    }

    private fun resetCastMediaTracking() {
        loadedCastMediaMode = CastMediaMode.NONE
        usePersistentMjpegStream = true
        isPersistentStreamLoadedOnCast = false
        mjpegStreamLoadedAtMs = 0L
        lastLoadedSnapshotKey = null
        lastLocalTvSnapshotKey = null
        pendingForceReload = false
        cachedLanIp = null
        cachedLanIpAtMs = 0L
    }

    init {
        initGoogleCastSdk()
    }

    fun isAnyTvConnected(): Boolean = _state.value.connectedDevice != null

    fun isReadyForLiveFrame(): Boolean = false

    fun currentSnapshot(): TvDisplaySnapshot = latestSnapshot

    fun onStudentsUpdated(students: List<StudentEntity>) {
        val active = students.filter { it.isActive }
        latestActiveStudents = active
        frameRenderer.clearPreRenderedCache()
        prewarmCastFrames(active)
        val device = _state.value.connectedDevice
        if (device?.transport == CastDeviceTransport.LOCAL_ANDROID_TV) {
            syncStudentPhotosToLocalTv(device, active)
        }
    }

    fun prewarmCastFrames(students: List<StudentEntity> = latestActiveStudents) {
        if (students.isEmpty()) return
        prewarmJob?.cancel()
        prewarmJob = scope.launch(Dispatchers.Default) {
            frameRenderer.prewarmStudentResultFrames(
                students = students,
                baseSnapshot = latestSnapshot.copy(activeEvent = null),
                shouldContinue = { isActive && !isPriorityCastRenderActive.get() }
            )
        }
    }

    fun setCameraStreamingActive(active: Boolean) {
        // Live camera video streaming to TV is intentionally disabled: TVs always show the
        // welcome home screen while scanning and flip directly to Green/Orange/Red results.
        isCameraLiveStreaming = false
        cameraStreamGeneration.incrementAndGet()
        val device = _state.value.connectedDevice ?: return
        if (device.transport == CastDeviceTransport.GOOGLE_CAST) {
            if (loadedCastMediaMode != CastMediaMode.STATIC_WELCOME_SNAPSHOT) {
                pushSnapshotToGoogleCast(latestSnapshot, retryOnFailure = true, forceReload = true)
            }
        } else {
            sendStreamStatusToLocalTv(device, active = false)
        }
    }

    fun pushLiveCameraFrame(
        cameraBitmap: Bitmap,
        mirror: Boolean,
        snapshot: TvDisplaySnapshot = latestSnapshot,
        faceBoxes: List<DetectedFaceBox>
    ) {
        runCatching { cameraBitmap.recycle() }
    }

    private fun onGoogleCastSessionReady(session: CastSession, sessionId: String) {
        activeCastSession = session
        resetCastMediaTracking()
        val deviceName = session.castDevice?.friendlyName ?: "Google Cast TV"
        _state.value = _state.value.copy(
            connectedDevice = DiscoveredTvDevice(
                id = "cast-${session.castDevice?.deviceId ?: sessionId}",
                name = deviceName,
                transport = CastDeviceTransport.GOOGLE_CAST
            ),
            googleCastStatusNote = String.format(strings().castStatusConnectedFmt, deviceName)
        )
        pushSnapshotToGoogleCast(latestSnapshot, retryOnFailure = true, forceReload = true)
        prewarmCastFrames()
    }

    fun updateLanguage(languageCode: String) {
        if (currentLanguage.equals(languageCode, ignoreCase = true)) return
        currentLanguage = languageCode
        latestSnapshot = latestSnapshot.copy(languageCode = languageCode)
        frameRenderer.clearPreRenderedCache()
        val s = strings()
        val refreshedNote = when {
            _state.value.connectedDevice?.transport == CastDeviceTransport.GOOGLE_CAST ->
                String.format(s.castStatusConnectedFmt, _state.value.connectedDevice?.name ?: "")
            castSdkInitState == "GMS_MISSING" -> s.castStatusGmsMissing
            castSdkInitState == "READY" -> s.castStatusReady
            castSdkInitState == "UNAVAILABLE" -> s.castStatusUnavailable
            else -> _state.value.googleCastStatusNote
        }
        _state.value = _state.value.copy(googleCastStatusNote = refreshedNote)
        prewarmCastFrames()
    }

    fun updateTvSnapshot(snapshot: TvDisplaySnapshot, pushToActiveCast: Boolean = false) {
        latestSnapshot = snapshot
        if (!pushToActiveCast) return
        val device = _state.value.connectedDevice ?: return
        when (device.transport) {
            CastDeviceTransport.GOOGLE_CAST -> {
                val session = activeCastSession ?: castContext?.sessionManager?.currentCastSession
                if (session != null && session.isConnected) {
                    pushSnapshotToGoogleCast(
                        snapshot = snapshot,
                        retryOnFailure = loadedCastMediaMode == CastMediaMode.NONE,
                        forceReload = false
                    )
                }
            }
            CastDeviceTransport.LOCAL_ANDROID_TV -> {
                if (snapshot.activeEvent == null) {
                    val sig = buildSnapshotVisualKey(snapshot)
                    if (lastLocalTvSnapshotKey != sig) {
                        lastLocalTvSnapshotKey = sig
                        sendStreamStatusToLocalTv(device, active = false)
                    }
                }
            }
        }
    }

    private fun initGoogleCastSdk() {
        mainHandler.post {
            val gmsStatus = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
            if (gmsStatus != ConnectionResult.SUCCESS) {
                castSdkInitState = "GMS_MISSING"
                _state.value = _state.value.copy(
                    googleCastAvailable = false,
                    googleCastStatusNote = strings().castStatusGmsMissing
                )
                return@post
            }

            runCatching {
                val ctx = CastContext.getSharedInstance(context)
                castContext = ctx
                ctx.sessionManager.addSessionManagerListener(sessionListener, CastSession::class.java)
                mediaRouter = MediaRouter.getInstance(context)
                routeSelector = MediaRouteSelector.Builder()
                    .addControlCategory(
                        CastMediaControlIntent.categoryForCast(HorizonCastOptionsProvider.DEFAULT_CAST_APP_ID)
                    )
                    .build()
                castSdkInitState = "READY"
                _state.value = _state.value.copy(
                    googleCastAvailable = true,
                    googleCastStatusNote = strings().castStatusReady
                )

                val existingSession = ctx.sessionManager.currentCastSession
                if (existingSession != null && existingSession.isConnected) {
                    onGoogleCastSessionReady(existingSession, existingSession.sessionId ?: "active")
                }
            }.onFailure { err ->
                Log.w("TvCastManager", "Google Cast init unavailable", err)
                castSdkInitState = "UNAVAILABLE"
                _state.value = _state.value.copy(
                    googleCastAvailable = false,
                    googleCastStatusNote = strings().castStatusUnavailable
                )
            }
        }
    }

    fun startDiscovery() {
        _state.value = _state.value.copy(isScanning = true)

        // 1. Google Cast MediaRouter discovery
        mainHandler.post {
            val router = mediaRouter
            val selector = routeSelector
            if (router != null && selector != null) {
                if (activeRouteCallback == null) {
                    activeRouteCallback = object : MediaRouter.Callback() {
                        override fun onRouteAdded(router: MediaRouter, route: MediaRouter.RouteInfo) {
                            castRoutes[route.id] = route
                            publishDeviceList()
                        }

                        override fun onRouteRemoved(router: MediaRouter, route: MediaRouter.RouteInfo) {
                            castRoutes.remove(route.id)
                            publishDeviceList()
                        }

                        override fun onRouteChanged(router: MediaRouter, route: MediaRouter.RouteInfo) {
                            castRoutes[route.id] = route
                            publishDeviceList()
                        }
                    }
                }
                router.addCallback(
                    selector,
                    activeRouteCallback!!,
                    MediaRouter.CALLBACK_FLAG_REQUEST_DISCOVERY
                )
                router.routes.filter { it.matchesSelector(selector) && !it.isDefault }.forEach {
                    castRoutes[it.id] = it
                }
                publishDeviceList()
            }
        }

        // 2. Local Android TV NSD discovery (works 100% without Internet!)
        startNsdDiscovery()
    }

    fun stopDiscovery() {
        _state.value = _state.value.copy(isScanning = false)
        mainHandler.post {
            activeRouteCallback?.let { cb ->
                mediaRouter?.removeCallback(cb)
            }
        }
        stopNsdDiscovery()
    }

    private fun startNsdDiscovery() {
        stopNsdDiscovery()
        val manager = nsdManager ?: return
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}
            override fun onServiceFound(service: NsdServiceInfo) {
                if (service.serviceType.contains("ecolehorizon")) {
                    @Suppress("DEPRECATION")
                    manager.resolveService(service, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                        override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                            @Suppress("DEPRECATION")
                            val host = serviceInfo.host?.hostAddress ?: return
                            val device = DiscoveredTvDevice(
                                id = "local-$host:${serviceInfo.port}",
                                name = serviceInfo.serviceName.ifBlank { LOCAL_TV_SERVICE_NAME },
                                transport = CastDeviceTransport.LOCAL_ANDROID_TV,
                                hostAddress = host,
                                port = serviceInfo.port
                            )
                            nsdDevices[device.id] = device
                            publishDeviceList()
                        }
                    })
                }
            }

            override fun onServiceLost(service: NsdServiceInfo) {
                nsdDevices.entries.removeIf { it.value.name == service.serviceName }
                publishDeviceList()
            }

            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                Log.w("TvCastManager", "NSD start failed: $errorCode")
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
        }
        nsdDiscoveryListener = listener
        runCatching {
            manager.discoverServices(LOCAL_TV_SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun stopNsdDiscovery() {
        val listener = nsdDiscoveryListener ?: return
        nsdDiscoveryListener = null
        runCatching { nsdManager?.stopServiceDiscovery(listener) }
    }

    private fun publishDeviceList() {
        val castList = castRoutes.values.map { r ->
            DiscoveredTvDevice(
                id = "cast-${r.id}",
                name = r.name,
                transport = CastDeviceTransport.GOOGLE_CAST,
                mediaRouteId = r.id
            )
        }
        val combined = (castList + nsdDevices.values.toList()).distinctBy { it.id }
        _state.value = _state.value.copy(discoveredDevices = combined)
    }

    fun connectToDevice(device: DiscoveredTvDevice) {
        when (device.transport) {
            CastDeviceTransport.GOOGLE_CAST -> {
                mainHandler.post {
                    val route = castRoutes[device.mediaRouteId]
                    if (route != null) {
                        mediaRouter?.selectRoute(route)
                        _state.value = _state.value.copy(connectedDevice = device)
                        val existingSession = activeCastSession ?: castContext?.sessionManager?.currentCastSession
                        if (route.isSelected && existingSession != null && existingSession.isConnected) {
                            onGoogleCastSessionReady(existingSession, existingSession.sessionId ?: "active")
                        }
                    }
                }
            }
            CastDeviceTransport.LOCAL_ANDROID_TV -> {
                syncedPhotoSignaturesByDeviceId.remove(device.id)
                lastLocalTvSnapshotKey = buildSnapshotVisualKey(latestSnapshot)
                _state.value = _state.value.copy(
                    connectedDevice = device,
                    lastBroadcastSummary = String.format(strings().castLocalConnectedFmt, device.name)
                )
                startLocalTvKeepalive(device)
                sendStreamStatusToLocalTv(device, active = false)
                syncStudentPhotosToLocalTv(device, latestActiveStudents)
            }
        }
    }

    fun connectDirectLocalIp(ipAddress: String, port: Int = LOCAL_TV_PORT) {
        val cleanIp = ipAddress.trim()
        if (cleanIp.isEmpty()) return
        val device = DiscoveredTvDevice(
            id = "local-$cleanIp:$port",
            name = "Android TV ($cleanIp)",
            transport = CastDeviceTransport.LOCAL_ANDROID_TV,
            hostAddress = cleanIp,
            port = port
        )
        nsdDevices[device.id] = device
        publishDeviceList()
        connectToDevice(device)
    }

    fun disconnect() {
        val current = _state.value.connectedDevice
        cameraStreamGeneration.incrementAndGet()
        resetCastMediaTracking()
        photoSyncJob?.cancel()
        localKeepaliveJob?.cancel()
        httpServer.stop()
        if (current?.transport == CastDeviceTransport.GOOGLE_CAST) {
            mainHandler.post {
                runCatching {
                    castContext?.sessionManager?.endCurrentSession(true)
                    mediaRouter?.defaultRoute?.let { mediaRouter?.selectRoute(it) }
                }
            }
        } else if (current?.transport == CastDeviceTransport.LOCAL_ANDROID_TV) {
            syncedPhotoSignaturesByDeviceId.remove(current.id)
            sendStreamStatusToLocalTv(current, active = false)
        }
        closePersistentLocalSocket()
        _state.value = _state.value.copy(
            connectedDevice = null,
            lastBroadcastSummary = null
        )
    }

    private fun closePersistentLocalSocket() {
        synchronized(localSocketLock) {
            runCatching { persistentLocalOut?.close() }
            runCatching { persistentLocalSocket?.close() }
            persistentLocalOut = null
            persistentLocalSocket = null
            persistentLocalHost = null
        }
    }

    private fun ensureLocalTvOutStreamLocked(host: String, port: Int): BufferedOutputStream {
        val existing = persistentLocalOut
        val sock = persistentLocalSocket
        if (existing != null &&
            sock != null &&
            !sock.isClosed &&
            sock.isConnected &&
            persistentLocalHost == host &&
            persistentLocalPort == port
        ) {
            return existing
        }
        runCatching { existing?.close() }
        runCatching { sock?.close() }

        val newSock = Socket()
        newSock.tcpNoDelay = true
        runCatching { newSock.trafficClass = 0x10 } // IPTOS_LOWDELAY
        newSock.connect(InetSocketAddress(host, port), 800)
        val out = BufferedOutputStream(newSock.getOutputStream(), 8192)
        persistentLocalHost = host
        persistentLocalPort = port
        persistentLocalSocket = newSock
        persistentLocalOut = out
        return out
    }

    private fun sendLineOverPersistentLocalSocket(host: String, port: Int, line: String): Boolean {
        val bytes = (line + "\n").toByteArray(Charsets.UTF_8)
        synchronized(localSocketLock) {
            // Fast path on already-open TCP socket (sub-5ms LAN dispatch)
            runCatching {
                val out = ensureLocalTvOutStreamLocked(host, port)
                out.write(bytes)
                out.flush()
                return true
            }
            // One transparent reconnect attempt if the previous TCP socket closed cleanly
            closePersistentLocalSocket()
            return runCatching {
                val out = ensureLocalTvOutStreamLocked(host, port)
                out.write(bytes)
                out.flush()
                true
            }.getOrDefault(false)
        }
    }

    private fun startLocalTvKeepalive(device: DiscoveredTvDevice) {
        val host = device.hostAddress ?: return
        localKeepaliveJob?.cancel()
        localKeepaliveJob = scope.launch(localTvSendDispatcher) {
            // Pre-connect socket immediately so the very first check-in has 0ms TCP setup lag
            sendLineOverPersistentLocalSocket(host, device.port, "{\"type\":\"PING\"}")
            while (isActive && _state.value.connectedDevice?.id == device.id) {
                delay(4_000L)
                if (!isActive || _state.value.connectedDevice?.id != device.id) break
                sendLineOverPersistentLocalSocket(host, device.port, "{\"type\":\"PING\"}")
            }
        }
    }

    fun syncStudentPhotosToLocalTv(
        device: DiscoveredTvDevice,
        students: List<StudentEntity> = latestActiveStudents
    ) {
        val host = device.hostAddress ?: return
        val active = students.filter { it.isActive && !it.profilePhotoUri.isNullOrBlank() }
        if (active.isEmpty()) return

        photoSyncJob?.cancel()
        photoSyncJob = scope.launch(Dispatchers.IO) {
            delay(350L)
            val sentMap = syncedPhotoSignaturesByDeviceId.getOrPut(device.id) { ConcurrentHashMap() }
            val pending = active.mapNotNull { stu ->
                val bytes = StudentPhotoMemoryCache.getCompactJpegBytes(stu.studentUid, stu.profilePhotoUri)
                    ?: return@mapNotNull null
                val sig = StudentPhotoMemoryCache.computePhotoSignature(stu.profilePhotoUri, bytes.size)
                if (sentMap[stu.studentUid] == sig) return@mapNotNull null
                Triple(stu, bytes, sig)
            }
            if (pending.isEmpty()) return@launch

            runCatching {
                Socket().use { socket ->
                    socket.tcpNoDelay = true
                    socket.soTimeout = 4000
                    socket.connect(InetSocketAddress(host, device.port), 1200)
                    val writer = PrintWriter(socket.getOutputStream(), false)
                    for ((stu, bytes, sig) in pending) {
                        val payload = json.encodeToString(
                            TvCastEvent(
                                type = "PHOTO_SYNC",
                                studentUid = stu.studentUid,
                                profilePhotoUri = stu.profilePhotoUri,
                                photoBase64 = StudentPhotoMemoryCache.encodePhotoToBase64(bytes)
                            )
                        )
                        writer.println(payload)
                        sentMap[stu.studentUid] = sig
                    }
                    writer.flush()
                }
            }.onFailure { err ->
                Log.w("TvCastManager", "Local TV photo preload sync skipped/failed: ${err.message}")
            }
        }
    }

    private fun sendStreamStatusToLocalTv(device: DiscoveredTvDevice, active: Boolean) {
        val host = device.hostAddress ?: return
        val snap = latestSnapshot
        scope.launch(localTvSendDispatcher) {
            val payload = json.encodeToString(
                TvCastEvent(
                    type = "STREAM_STATUS",
                    studentUid = snap.latestStudentUid.orEmpty(),
                    displayName = snap.latestStudentName.orEmpty(),
                    className = snap.latestStudentClass.orEmpty(),
                    gender = snap.latestStudentGender ?: "F",
                    presentCount = snap.presentCount,
                    remainingCount = snap.remainingCount,
                    profilePhotoUri = snap.latestStudentPhotoUri,
                    liveStreamUrl = null,
                    schoolName = snap.schoolName,
                    todayMealDayIndex = snap.todayMealDayIndex,
                    todayMealMainDish = snap.todayMealMainDish,
                    todayMealSideDish = snap.todayMealSideDish,
                    todayMealDessert = snap.todayMealDessert,
                    todayMealStyleKey = snap.todayMealStyleKey,
                    todayMealMainPhotoUri = snap.todayMealMainPhotoUri,
                    todayMealSidePhotoUri = snap.todayMealSidePhotoUri,
                    todayMealDessertPhotoUri = snap.todayMealDessertPhotoUri
                )
            )
            sendLineOverPersistentLocalSocket(host, device.port, payload)
        }
    }

    fun sendCheckInEvent(event: TvCastEvent, snapshot: TvDisplaySnapshot? = null) {
        val mergedSnapshot = (snapshot ?: latestSnapshot).copy(activeEvent = event)
        latestSnapshot = mergedSnapshot

        val device = _state.value.connectedDevice ?: return

        when (device.transport) {
            CastDeviceTransport.GOOGLE_CAST -> {
                val payload = json.encodeToString(event)
                mainHandler.post {
                    val session = activeCastSession ?: castContext?.sessionManager?.currentCastSession
                    if (session != null && session.isConnected) {
                        runCatching {
                            session.sendMessage(HorizonCastOptionsProvider.HORIZON_CAST_NAMESPACE, payload)
                        }
                    }
                }
                pushSnapshotToGoogleCast(
                    snapshot = mergedSnapshot,
                    retryOnFailure = false,
                    forceReload = loadedCastMediaMode != CastMediaMode.STATIC_WELCOME_SNAPSHOT
                )
            }
            CastDeviceTransport.LOCAL_ANDROID_TV -> {
                val host = device.hostAddress ?: return
                scope.launch(localTvSendDispatcher) {
                    // Never send heavy Base64 photo payloads during check-in; TV resolves from its preloaded cache
                    val enrichedEvent = event.copy(
                        liveStreamUrl = null,
                        schoolName = mergedSnapshot.schoolName,
                        photoBase64 = null
                    )
                    val payload = json.encodeToString(enrichedEvent)
                    val delivered = sendLineOverPersistentLocalSocket(host, device.port, payload)
                    if (delivered) {
                        _state.value = _state.value.copy(
                            lastBroadcastSummary = String.format(
                                strings().castBroadcastLocalFmt,
                                event.displayName.ifEmpty { event.type }
                            )
                        )
                    } else {
                        Log.w("TvCastManager", "Local TV send failed")
                        _state.value = _state.value.copy(
                            lastBroadcastSummary = String.format(
                                strings().castBroadcastUnreachableFmt,
                                host,
                                device.port
                            )
                        )
                    }
                }
            }
        }
    }

    private fun resolveCachedWifiLanIp(): String? {
        val now = System.currentTimeMillis()
        val cached = cachedLanIp
        if (!cached.isNullOrBlank() && now - cachedLanIpAtMs < 5_000L) {
            return cached
        }
        val fresh = resolveWifiLanIpv4Address(context)
        if (!fresh.isNullOrBlank()) {
            cachedLanIp = fresh
            cachedLanIpAtMs = now
        }
        return fresh
    }

    private fun pushSnapshotToGoogleCast(
        snapshot: TvDisplaySnapshot,
        retryOnFailure: Boolean,
        forceReload: Boolean = false
    ) {
        val visualKey = buildSnapshotVisualKey(snapshot)
        if (!forceReload &&
            !pendingForceReload &&
            loadedCastMediaMode == CastMediaMode.STATIC_WELCOME_SNAPSHOT &&
            lastLoadedSnapshotKey == visualKey
        ) {
            return
        }
        pendingForceReload = pendingForceReload || forceReload || loadedCastMediaMode != CastMediaMode.STATIC_WELCOME_SNAPSHOT
        val shouldRetry = retryOnFailure || loadedCastMediaMode == CastMediaMode.NONE
        val generation = castRenderGeneration.incrementAndGet()
        val isEventPriority = snapshot.activeEvent != null

        castRenderJob?.cancel()
        castRenderJob = scope.launch(Dispatchers.Default) {
            val localIp = resolveCachedWifiLanIp()
            if (localIp.isNullOrBlank()) {
                _state.value = _state.value.copy(
                    lastBroadcastSummary = "Wi-Fi LAN IP indisponible pour Google Cast"
                )
                return@launch
            }

            runCatching { httpServer.ensureStarted() }.getOrElse { err ->
                Log.w("TvCastManager", "Failed to start HTTP frame server", err)
                return@launch
            }

            if (isEventPriority) {
                isPriorityCastRenderActive.set(true)
            }
            val jpegBytes = try {
                runCatching { frameRenderer.renderJpegFrame(snapshot) }.getOrNull()
            } finally {
                if (isEventPriority) {
                    isPriorityCastRenderActive.set(false)
                }
            } ?: return@launch

            if (castRenderGeneration.get() != generation) return@launch
            val frameVersion = httpServer.updateFrame(jpegBytes)

            val now = System.currentTimeMillis()
            val mjpegPipeAlive = httpServer.hasActiveStreamClients() || (now - mjpegStreamLoadedAtMs < 2_500L)

            // If the persistent MJPEG frame stream is already loaded and open on Cast, updating the
            // HTTP server slot swaps the TV frame immediately with ZERO black-screen reload!
            if (usePersistentMjpegStream && isPersistentStreamLoadedOnCast && mjpegPipeAlive && !forceReload) {
                lastLoadedSnapshotKey = visualKey
                loadedCastMediaMode = CastMediaMode.STATIC_WELCOME_SNAPSHOT
                pendingForceReload = false
                val summaryLabel = snapshot.activeEvent?.let { ev ->
                    ev.displayName.ifEmpty { ev.type }
                } ?: strings().tvScreenDesc
                _state.value = _state.value.copy(
                    lastBroadcastSummary = String.format(strings().castBroadcastGoogleFmt, summaryLabel)
                )
                return@launch
            }

            val mediaUrl = if (usePersistentMjpegStream) {
                httpServer.buildLiveStreamUrl(localIp)
            } else {
                httpServer.buildFrameUrl(localIp, frameVersion)
            }

            mainHandler.post {
                loadMediaOnRemoteMediaClient(
                    mediaUrl = mediaUrl,
                    fallbackStaticUrl = httpServer.buildFrameUrl(localIp, frameVersion),
                    targetMode = CastMediaMode.STATIC_WELCOME_SNAPSHOT,
                    visualKey = visualKey,
                    snapshot = snapshot,
                    remainingRetries = if (shouldRetry) 2 else 1
                )
            }
        }
    }

    private fun loadMediaOnRemoteMediaClient(
        mediaUrl: String,
        fallbackStaticUrl: String,
        targetMode: CastMediaMode,
        visualKey: String?,
        snapshot: TvDisplaySnapshot,
        remainingRetries: Int
    ) {
        val session = activeCastSession ?: castContext?.sessionManager?.currentCastSession
        if (session == null || !session.isConnected) return

        val remoteMediaClient = session.remoteMediaClient
        if (remoteMediaClient == null) {
            if (remainingRetries > 0) {
                mainHandler.postDelayed(
                    {
                        loadMediaOnRemoteMediaClient(
                            mediaUrl,
                            fallbackStaticUrl,
                            targetMode,
                            visualKey,
                            snapshot,
                            remainingRetries - 1
                        )
                    },
                    600L
                )
            }
            return
        }

        val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_PHOTO).apply {
            putString(MediaMetadata.KEY_TITLE, snapshot.schoolName.ifBlank { strings().appName })
        }
        val mediaInfo = MediaInfo.Builder(mediaUrl)
            .setStreamType(MediaInfo.STREAM_TYPE_NONE)
            .setContentType("image/jpeg")
            .setContentUrl(mediaUrl)
            .setMetadata(metadata)
            .build()

        val request = MediaLoadRequestData.Builder()
            .setMediaInfo(mediaInfo)
            .setAutoplay(true)
            .build()

        remoteMediaClient.load(request).setResultCallback { result ->
            if (result.status.isSuccess) {
                loadedCastMediaMode = targetMode
                lastLoadedSnapshotKey = visualKey
                pendingForceReload = false
                if (usePersistentMjpegStream && mediaUrl.contains("horizon-live-stream")) {
                    isPersistentStreamLoadedOnCast = true
                    mjpegStreamLoadedAtMs = System.currentTimeMillis()
                }
                val summaryLabel = snapshot.activeEvent?.let { ev ->
                    ev.displayName.ifEmpty { ev.type }
                } ?: strings().tvScreenDesc
                _state.value = _state.value.copy(
                    lastBroadcastSummary = String.format(strings().castBroadcastGoogleFmt, summaryLabel)
                )
            } else {
                Log.w(
                    "TvCastManager",
                    "RemoteMediaClient.load failed (${result.status.statusCode}): ${result.status.statusMessage}"
                )
                if (usePersistentMjpegStream && mediaUrl.contains("horizon-live-stream")) {
                    // Fallback gracefully if a specific Cast receiver rejects multipart/x-mixed-replace
                    usePersistentMjpegStream = false
                    isPersistentStreamLoadedOnCast = false
                    loadMediaOnRemoteMediaClient(
                        mediaUrl = fallbackStaticUrl,
                        fallbackStaticUrl = fallbackStaticUrl,
                        targetMode = targetMode,
                        visualKey = visualKey,
                        snapshot = snapshot,
                        remainingRetries = remainingRetries
                    )
                } else if (remainingRetries > 0) {
                    mainHandler.postDelayed(
                        {
                            loadMediaOnRemoteMediaClient(
                                mediaUrl,
                                fallbackStaticUrl,
                                targetMode,
                                visualKey,
                                snapshot,
                                remainingRetries - 1
                            )
                        },
                        700L
                    )
                }
            }
        }
    }

    fun release() {
        stopDiscovery()
        castRenderJob?.cancel()
        prewarmJob?.cancel()
        photoSyncJob?.cancel()
        localKeepaliveJob?.cancel()
        closePersistentLocalSocket()
        runCatching { localTvSendDispatcher.close() }
        httpServer.stop()
        mainHandler.post {
            runCatching {
                castContext?.sessionManager?.removeSessionManagerListener(
                    sessionListener,
                    CastSession::class.java
                )
            }
        }
    }

    companion object {
        fun desiredCastMediaMode(@Suppress("UNUSED_PARAMETER") isCameraLiveStreaming: Boolean): CastMediaMode {
            // TV always shows welcome screen when idle and direct Green/Orange/Red result screens on check-in.
            return CastMediaMode.STATIC_WELCOME_SNAPSHOT
        }

        fun buildSnapshotVisualKey(snapshot: TvDisplaySnapshot): String {
            val ev = snapshot.activeEvent
            return listOf(
                snapshot.languageCode,
                snapshot.schoolName,
                snapshot.tvWelcomeTitle,
                snapshot.tvWelcomeSubtitle,
                snapshot.tvFooterMessage,
                snapshot.tvShowClass.toString(),
                snapshot.tvShowRemainingCount.toString(),
                snapshot.fullDate,
                snapshot.currentTime,
                snapshot.presentCount.toString(),
                snapshot.remainingCount.toString(),
                snapshot.latestStudentUid.orEmpty(),
                snapshot.latestStudentName.orEmpty(),
                snapshot.latestStudentClass.orEmpty(),
                snapshot.latestStudentGender.orEmpty(),
                snapshot.latestStudentPhotoUri.orEmpty(),
                snapshot.todayMealDayIndex.toString(),
                snapshot.todayMealMainDish,
                snapshot.todayMealSideDish,
                snapshot.todayMealDessert,
                snapshot.todayMealStyleKey,
                snapshot.todayMealMainPhotoUri.orEmpty(),
                snapshot.todayMealSidePhotoUri.orEmpty(),
                snapshot.todayMealDessertPhotoUri.orEmpty(),
                ev?.type.orEmpty(),
                ev?.studentUid.orEmpty(),
                ev?.displayName.orEmpty(),
                ev?.className.orEmpty(),
                ev?.timeFormatted.orEmpty(),
                ev?.profilePhotoUri.orEmpty(),
                ev?.timestampMillis?.toString().orEmpty()
            ).joinToString("|")
        }

        /**
         * Resolves the active Wi-Fi / LAN IPv4 address reachable by Google Cast & Android TV devices,
         * avoiding cellular (rmnet) or VPN (tun) interfaces.
         */
        fun resolveWifiLanIpv4Address(context: Context): String? {
            runCatching {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                if (cm != null) {
                    @Suppress("DEPRECATION")
                    val networks = cm.allNetworks
                    val wifiIp = networks.firstNotNullOfOrNull { network ->
                        val caps = cm.getNetworkCapabilities(network) ?: return@firstNotNullOfOrNull null
                        val isLan = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                        if (!isLan) return@firstNotNullOfOrNull null
                        val linkProps = cm.getLinkProperties(network) ?: return@firstNotNullOfOrNull null
                        linkProps.linkAddresses
                            .mapNotNull { it.address as? Inet4Address }
                            .firstOrNull { !it.isLoopbackAddress && it.isSiteLocalAddress }
                            ?.hostAddress
                    }
                    if (!wifiIp.isNullOrBlank()) return wifiIp
                }
            }

            return runCatching {
                val candidates = mutableListOf<Pair<Int, String>>()
                val interfaces = NetworkInterface.getNetworkInterfaces()
                while (interfaces.hasMoreElements()) {
                    val iface = interfaces.nextElement()
                    if (!iface.isUp || iface.isLoopback) continue
                    val name = iface.name.lowercase()
                    val priority = when {
                        name.startsWith("wlan") || name.startsWith("eth") -> 0
                        name.startsWith("ap") || name.startsWith("softap") -> 1
                        name.startsWith("rmnet") || name.startsWith("tun") || name.startsWith("ppp") -> 9
                        else -> 3
                    }
                    val addresses = iface.inetAddresses
                    while (addresses.hasMoreElements()) {
                        val addr = addresses.nextElement()
                        if (!addr.isLoopbackAddress && addr is Inet4Address && addr.isSiteLocalAddress) {
                            addr.hostAddress?.let { candidates.add(priority to it) }
                        }
                    }
                }
                candidates.minByOrNull { it.first }?.second
            }.getOrNull()
        }
    }
}

/**
 * Lightweight local Android TV Receiver server (NSD + TCP socket on port 8942)
 * allowing an Android TV running École Horizon to receive check-in events completely offline.
 */
class HorizonTvReceiverServer(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true }

    private val _incomingEvents = MutableSharedFlow<TvCastEvent>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val incomingEvents: SharedFlow<TvCastEvent> = _incomingEvents.asSharedFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private var serverJob: Job? = null
    private var serverSocket: ServerSocket? = null
    private var registrationListener: NsdManager.RegistrationListener? = null

    private val nsdManager: NsdManager? by lazy {
        context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    }

    fun start() {
        if (serverJob?.isActive == true) return
        serverJob = scope.launch {
            runCatching {
                val ss = ServerSocket(LOCAL_TV_PORT)
                serverSocket = ss
                _isListening.value = true
                registerNsdService(ss.localPort)

                while (isActive && !ss.isClosed) {
                    val client = ss.accept()
                    launch {
                        runCatching {
                            client.use { sock ->
                                sock.tcpNoDelay = true
                                runCatching { sock.trafficClass = 0x10 }
                                sock.soTimeout = 30_000
                                val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                                while (isActive && !sock.isClosed) {
                                    val line = reader.readLine() ?: break
                                    if (line.isBlank()) continue
                                    val event = runCatching { json.decodeFromString<TvCastEvent>(line) }.getOrNull()
                                        ?: continue
                                    when (event.type) {
                                        "PING" -> { /* keepalive heartbeat */ }
                                        "PHOTO_SYNC" -> {
                                            val bytes = StudentPhotoMemoryCache.decodePhotoFromBase64(event.photoBase64)
                                            if (bytes != null) {
                                                StudentPhotoMemoryCache.putFromSyncedBytes(
                                                    context = context,
                                                    studentUid = event.studentUid,
                                                    photoUri = event.profilePhotoUri,
                                                    bytes = bytes
                                                )
                                            }
                                        }
                                        else -> _incomingEvents.tryEmit(event)
                                    }
                                }
                            }
                        }
                    }
                }
            }.onFailure {
                _isListening.value = false
            }
        }
    }

    private fun registerNsdService(port: Int) {
        val manager = nsdManager ?: return
        val info = NsdServiceInfo().apply {
            serviceName = LOCAL_TV_SERVICE_NAME
            serviceType = LOCAL_TV_SERVICE_TYPE
            setPort(port)
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(nsdServiceInfo: NsdServiceInfo) {}
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
            override fun onServiceUnregistered(arg0: NsdServiceInfo) {}
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
        }
        registrationListener = listener
        runCatching {
            manager.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    fun stop() {
        _isListening.value = false
        runCatching { serverSocket?.close() }
        serverSocket = null
        serverJob?.cancel()
        serverJob = null
        registrationListener?.let { listener ->
            runCatching { nsdManager?.unregisterService(listener) }
        }
        registrationListener = null
    }
}
