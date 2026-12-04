package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.AcceptedGreenDark
import com.example.ui.theme.AcceptedGreenLight
import com.example.ui.theme.AcceptedGreenMid
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.ErrorRedLight
import com.example.ui.theme.ErrorRedMid
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryViolet
import com.example.ui.theme.WarningOrangeDark
import com.example.ui.theme.WarningOrangeLight
import com.example.ui.theme.WarningOrangeMid

@Composable
fun LightScreenBackdrop(modifier: Modifier = Modifier) {
    val bg = MaterialTheme.colorScheme.background
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = bg)

        val w = size.width
        val h = size.height

        // Subtle lavender wave bottom-right matching prototype
        val wave1 = Path().apply {
            moveTo(w * 0.35f, h)
            cubicTo(w * 0.55f, h * 0.85f, w * 0.80f, h * 0.92f, w, h * 0.72f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = wave1,
            brush = Brush.linearGradient(
                colors = listOf(PrimaryViolet.copy(alpha = 0.25f), PrimaryBlue.copy(alpha = 0.18f)),
                start = Offset(w * 0.4f, h),
                end = Offset(w, h * 0.7f)
            )
        )

        val wave2 = Path().apply {
            moveTo(w * 0.55f, h)
            cubicTo(w * 0.72f, h * 0.88f, w * 0.88f, h * 0.94f, w, h * 0.82f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = wave2,
            color = PrimaryViolet.copy(alpha = 0.30f)
        )

        // Subtle top-right lavender glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(PrimaryViolet.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(w * 0.92f, h * 0.08f),
                radius = w * 0.35f
            ),
            radius = w * 0.35f,
            center = Offset(w * 0.92f, h * 0.08f)
        )
    }
}

enum class ResultTone { ACCEPTED, ALREADY_CHECKED_IN, UNKNOWN }

@Composable
fun ResultSunbeamBackdrop(
    tone: ResultTone,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val (c1, c2, c3) = when (tone) {
            ResultTone.ACCEPTED -> Triple(AcceptedGreenDark, AcceptedGreenMid, AcceptedGreenLight)
            ResultTone.ALREADY_CHECKED_IN -> Triple(WarningOrangeDark, WarningOrangeMid, WarningOrangeLight)
            ResultTone.UNKNOWN -> Triple(ErrorRedDark, ErrorRedMid, ErrorRedLight)
        }

        // Rich outer gradient
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(c1, c2, c3),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Soft glowing bright center card-less aura matching prototype
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color.White.copy(alpha = 0.70f),
                    Color.White.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(w * 0.52f, h * 0.50f),
                radius = maxOf(w, h) * 0.58f
            ),
            center = Offset(w * 0.52f, h * 0.50f),
            radius = maxOf(w, h) * 0.58f
        )

        // Diagonal glossy rays
        for (i in 0..3) {
            val ray = Path().apply {
                moveTo(w * (0.08f + i * 0.22f), 0f)
                lineTo(w * (0.16f + i * 0.22f), 0f)
                lineTo(w * (0.04f + i * 0.22f), h)
                lineTo(w * (-0.04f + i * 0.22f), h)
                close()
            }
            drawPath(ray, color = Color.White.copy(alpha = 0.12f))
        }

        // Floating diamond sparkles
        val sparklePositions = listOf(
            Offset(w * 0.14f, h * 0.22f) to 16f,
            Offset(w * 0.30f, h * 0.16f) to 12f,
            Offset(w * 0.68f, h * 0.18f) to 18f,
            Offset(w * 0.84f, h * 0.28f) to 13f
        )
        sparklePositions.forEach { (pos, sz) ->
            rotate(45f, pivot = pos) {
                drawRoundRect(
                    color = c1.copy(alpha = 0.35f),
                    topLeft = Offset(pos.x - sz / 2f, pos.y - sz / 2f),
                    size = Size(sz, sz),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
        }

        // Faint school building silhouette in bottom-right corner
        val bLeft = w * 0.76f
        val bTop = h * 0.68f
        drawRect(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = Offset(bLeft, bTop),
            size = Size(w * 0.22f, h * 0.32f)
        )
        val roof = Path().apply {
            moveTo(bLeft - w * 0.015f, bTop)
            lineTo(bLeft + w * 0.11f, bTop - h * 0.10f)
            lineTo(bLeft + w * 0.235f, bTop)
            close()
        }
        drawPath(roof, color = Color.White.copy(alpha = 0.18f))
    }
}

@Composable
fun TvCampusBackdrop(modifier: Modifier = Modifier) {
    val preloadedBackdrop = com.example.cast.StudentPhotoMemoryCache.getCampusBackdropImageBitmap()
    Box(modifier = modifier.fillMaxSize()) {
        if (preloadedBackdrop != null) {
            Image(
                bitmap = preloadedBackdrop,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_ecole_accueil_1796324527153),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF9A3412).copy(alpha = 0.42f),
                            Color(0xFF9A3412).copy(alpha = 0.16f),
                            Color(0xFF9A3412).copy(alpha = 0.34f)
                        )
                    )
                )
        )
    }
}
