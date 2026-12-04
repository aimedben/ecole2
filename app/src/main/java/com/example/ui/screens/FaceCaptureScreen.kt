package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.i18n.LocalHorizonStrings
import com.example.ui.i18n.localizedMessage
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.CyanFrame
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.SidebarNavyBottom
import com.example.ui.theme.SidebarNavyTop
import com.example.ui.theme.WarningOrangeMid
import com.example.vision.FaceQualityStatus
import com.example.vision.FaceRecognitionEngine
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun FaceCaptureDialogScreen(
    studentName: String,
    studentClass: String,
    useFrontCamera: Boolean,
    faceEngine: FaceRecognitionEngine,
    onEmbeddingCaptured: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val strings = LocalHorizonStrings.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var qualityStatus by remember { mutableStateOf(FaceQualityStatus.NO_FACE) }
    var stableReadyFrames by remember { mutableIntStateOf(0) }
    var captureCompleted by remember { mutableStateOf(false) }
    var manualCaptureRequested by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(Unit) {
        onDispose { executor.shutdown() }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("face_capture_screen"),
        color = SidebarNavyTop
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(SidebarNavyTop, SidebarNavyBottom)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(PrimaryViolet.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FaceRetouchingNatural,
                                contentDescription = null,
                                tint = CyanFrame
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = String.format(strings.faceEnrollmentTitleFmt, studentName),
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = String.format(
                                    strings.faceModelLabelFmt,
                                    studentClass,
                                    FaceRecognitionEngine.MODEL_VERSION
                                ),
                                color = Color.White.copy(alpha = 0.72f),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = strings.closeCaptureDesc,
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Camera Positioning Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF161311)),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission && cameraError == null) {
                        val previewView = remember {
                            PreviewView(context).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                        }
                        val processing = remember { AtomicBoolean(false) }

                        LaunchedEffect(useFrontCamera) {
                            val future = ProcessCameraProvider.getInstance(context)
                            future.addListener({
                                try {
                                    val provider = future.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val analysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()
                                    analysis.setAnalyzer(executor) { imageProxy ->
                                        if (captureCompleted || !processing.compareAndSet(false, true)) {
                                            imageProxy.close()
                                            return@setAnalyzer
                                        }
                                        val rotation = imageProxy.imageInfo.rotationDegrees
                                        val bitmap = runCatching {
                                            val raw = imageProxy.toBitmap()
                                            val rot = faceEngine.rotateBitmap(raw, rotation)
                                            if (rot !== raw) raw.recycle()
                                            rot
                                        }.getOrNull()
                                        imageProxy.close()

                                        if (bitmap == null) {
                                            processing.set(false)
                                            return@setAnalyzer
                                        }

                                        val inputImage = InputImage.fromBitmap(bitmap, 0)
                                        faceEngine.faceDetector.process(inputImage)
                                            .addOnSuccessListener { faces ->
                                                val assessment = faceEngine.assessFaceQuality(
                                                    faces,
                                                    bitmap.width,
                                                    bitmap.height
                                                )
                                                qualityStatus = assessment.status

                                                if (assessment.status.isAcceptable && assessment.face != null) {
                                                    stableReadyFrames += 1
                                                    if ((stableReadyFrames >= 4 || manualCaptureRequested) && !captureCompleted) {
                                                        captureCompleted = true
                                                        val encrypted = faceEngine.extractEncryptedEmbedding(
                                                            bitmap,
                                                            assessment.face
                                                        )
                                                        onEmbeddingCaptured(encrypted)
                                                    }
                                                } else {
                                                    stableReadyFrames = 0
                                                    manualCaptureRequested = false
                                                }
                                            }
                                            .addOnCompleteListener {
                                                // Immediately discard frame bitmap — never saved to disk!
                                                bitmap.recycle()
                                                processing.set(false)
                                            }
                                    }

                                    val selector = if (useFrontCamera &&
                                        provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                                    ) {
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                    } else if (provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                                        CameraSelector.DEFAULT_BACK_CAMERA
                                    } else null

                                    if (selector == null) {
                                        cameraError = strings.noCameraAvailable
                                        return@addListener
                                    }

                                    provider.unbindAll()
                                    provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                                } catch (e: Exception) {
                                    Log.e("FaceCapture", "Camera init error", e)
                                    cameraError = strings.cannotOpenCamera
                                }
                            }, ContextCompat.getMainExecutor(context))
                        }

                        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = CyanFrame,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = cameraError ?: strings.cameraPermissionRequiredEnroll,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            if (!hasCameraPermission) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet)
                                ) {
                                    Text(strings.authorizeCameraButton)
                                }
                            }
                        }
                    }

                    // Positioning oval guide overlay
                    val frameColor = when {
                        captureCompleted || qualityStatus.isAcceptable -> AcceptedGreenMid
                        qualityStatus == FaceQualityStatus.NO_FACE -> CyanFrame
                        else -> WarningOrangeMid
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val ovalW = minOf(size.width, size.height) * 0.56f
                        val ovalH = ovalW * 1.24f
                        val left = (size.width - ovalW) / 2f
                        val top = (size.height - ovalH) / 2f
                        drawRoundRect(
                            color = frameColor,
                            topLeft = Offset(left, top),
                            size = Size(ovalW, ovalH),
                            cornerRadius = CornerRadius(ovalW / 2f, ovalW / 2f),
                            style = Stroke(width = 5.dp.toPx())
                        )
                    }

                    // Visual Confirmation overlay upon capture
                    androidx.compose.animation.AnimatedVisibility(
                        visible = captureCompleted,
                        enter = fadeIn() + scaleIn(initialScale = 0.8f)
                    ) {
                        LaunchedEffect(Unit) {
                            delay(1100L)
                            onDismiss()
                        }
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = AcceptedGreenDark.copy(alpha = 0.94f),
                            shadowElevation = 12.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = AcceptedGreenDark,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = strings.faceCapturedSuccessTitle,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.faceCapturedSuccessSub,
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quality Status & Privacy Footer
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (qualityStatus.isAcceptable) {
                            AcceptedGreenMid.copy(alpha = 0.22f)
                        } else {
                            Color.White.copy(alpha = 0.12f)
                        },
                        modifier = Modifier.border(
                            1.dp,
                            if (qualityStatus.isAcceptable) AcceptedGreenMid else Color.White.copy(alpha = 0.2f),
                            RoundedCornerShape(50)
                        )
                    ) {
                        Text(
                            text = qualityStatus.localizedMessage(strings),
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        if (maxWidth < 460.dp) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = AcceptedGreenMid,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.noPhotoSavedLocalAes,
                                        color = Color.White.copy(alpha = 0.78f),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Button(
                                    onClick = { manualCaptureRequested = true },
                                    enabled = qualityStatus.isAcceptable && !captureCompleted,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(strings.captureNowButton, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = AcceptedGreenMid,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.noPhotoSavedLocalAes,
                                        color = Color.White.copy(alpha = 0.78f),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Button(
                                    onClick = { manualCaptureRequested = true },
                                    enabled = qualityStatus.isAcceptable && !captureCompleted,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryViolet),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(strings.captureNowButton)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
