package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.cast.StudentPhotoMemoryCache
import com.example.data.local.entity.StudentEntity

/**
 * Renders the student's explicit profile photo from preloaded RAM cache immediately on frame 0
 * when available (eliminating progressive decoding or crossfade flicker), falling back seamlessly
 * to Coil AsyncImage or the privacy-preserving illustrated vector avatar.
 */
@Composable
fun StudentAvatar(
    student: StudentEntity?,
    size: Dp = 44.dp,
    borderColor: Color = Color.White,
    borderWidth: Dp = 2.dp,
    modifier: Modifier = Modifier,
    overridePhotoUri: String? = student?.profilePhotoUri,
    studentUid: String? = student?.studentUid,
    instantRender: Boolean = false
) {
    val baseColor = student?.let { Color(it.avatarColorHex) } ?: Color(0xFFF97316)
    val isGirl = student?.gender == "F"
    val context = LocalContext.current
    val preloadedImageBitmap = StudentPhotoMemoryCache.getImageBitmap(
        studentUid = studentUid,
        photoUri = overridePhotoUri
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(borderWidth, borderColor, CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(baseColor.copy(alpha = 0.22f), baseColor.copy(alpha = 0.45f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (preloadedImageBitmap != null) {
            Image(
                bitmap = preloadedImageBitmap,
                contentDescription = student?.fullName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF8FAFC), baseColor.copy(alpha = 0.30f))
                    )
                )

                if (isGirl) {
                    drawOval(
                        color = Color(0xFF3E2723),
                        topLeft = Offset(w * 0.20f, h * 0.14f),
                        size = Size(w * 0.60f, h * 0.56f)
                    )
                }

                drawArc(
                    color = baseColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.12f, h * 0.64f),
                    size = Size(w * 0.76f, h * 0.66f)
                )
                drawArc(
                    color = Color.White,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = true,
                    topLeft = Offset(w * 0.34f, h * 0.63f),
                    size = Size(w * 0.32f, h * 0.20f)
                )

                drawCircle(
                    color = Color(0xFFF3C6A5),
                    radius = w * 0.21f,
                    center = Offset(w * 0.5f, h * 0.43f)
                )

                drawArc(
                    color = Color(0xFF3B231E),
                    startAngle = 185f,
                    sweepAngle = 170f,
                    useCenter = true,
                    topLeft = Offset(w * 0.27f, h * 0.17f),
                    size = Size(w * 0.46f, h * 0.28f)
                )

                drawCircle(
                    color = Color(0xFF1E293B),
                    radius = w * 0.028f,
                    center = Offset(w * 0.41f, h * 0.43f)
                )
                drawCircle(
                    color = Color(0xFF1E293B),
                    radius = w * 0.028f,
                    center = Offset(w * 0.59f, h * 0.43f)
                )

                drawCircle(
                    color = Color(0xFFF472B6).copy(alpha = 0.28f),
                    radius = w * 0.04f,
                    center = Offset(w * 0.36f, h * 0.49f)
                )
                drawCircle(
                    color = Color(0xFFF472B6).copy(alpha = 0.28f),
                    radius = w * 0.04f,
                    center = Offset(w * 0.64f, h * 0.49f)
                )

                drawArc(
                    color = Color(0xFF9A3412),
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.42f, h * 0.45f),
                    size = Size(w * 0.16f, h * 0.11f),
                    style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
                )
            }

            if (!overridePhotoUri.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(overridePhotoUri)
                        .crossfade(!instantRender)
                        .build(),
                    contentDescription = student?.fullName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
    }
}
