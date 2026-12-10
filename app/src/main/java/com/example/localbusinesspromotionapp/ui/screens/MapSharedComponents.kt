package com.example.localbusinesspromotionapp.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Store
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.localbusinesspromotionapp.ui.theme.NavyGradientStart
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange

// ─────────────────────────────────────────────────────────────────────
// Shared map utilities — used by both ExploreMapScreen & DirectionsScreen
// ─────────────────────────────────────────────────────────────────────

/**
 * Creates a navy rounded-square pin bitmap for use as a MapLibre marker image.
 * The shape has a downward-pointing triangle at the bottom (classic map pin style).
 */
internal fun createNavyMarkerBitmap(context: Context, sizePx: Int): Bitmap {
    val totalHeight = sizePx + sizePx / 4
    val bitmap = Bitmap.createBitmap(sizePx, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val navyArgb = Color(0xFF12122B).toArgb()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navyArgb }

    // Rounded square body
    val radius = sizePx * 0.28f
    canvas.drawRoundRect(RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat()), radius, radius, paint)

    // Bottom pointer triangle
    val path = android.graphics.Path().apply {
        val cx = sizePx / 2f
        moveTo(cx - sizePx * 0.22f, sizePx.toFloat())
        lineTo(cx + sizePx * 0.22f, sizePx.toFloat())
        lineTo(cx, totalHeight.toFloat())
        close()
    }
    canvas.drawPath(path, paint)

    return bitmap
}

/**
 * Creates a clean blue-and-white user location dot bitmap to render directly on the map style.
 */
internal fun createUserDotBitmap(context: Context, sizePx: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    val bluePaint  = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.parseColor("#1976D2") }

    val cx = sizePx / 2f
    val cy = sizePx / 2f

    // Outer white halo border
    canvas.drawCircle(cx, cy, sizePx / 2f, whitePaint)
    // Inner blue location dot
    canvas.drawCircle(cx, cy, sizePx * 0.38f, bluePaint)

    return bitmap
}

/** Map business category string to a matching Material icon */
internal fun categoryIcon(category: String): ImageVector = when (category.lowercase()) {
    "food"     -> Icons.Default.Restaurant
    "cafes"    -> Icons.Default.LocalCafe
    "services" -> Icons.Default.ContentCut
    "shops"    -> Icons.Default.ShoppingBag
    "health"   -> Icons.Default.FitnessCenter
    else       -> Icons.Default.Store
}

/**
 * Pulsing user-location dot.
 * Renders a solid navy inner dot with an animated pulsing orange ring —
 * matches the Live Location treatment used elsewhere in the app.
 */
@Composable
internal fun PulsingUserDot(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "userDotPulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.55f, targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Pulsing outer ring
        Box(
            modifier = Modifier
                .size(22.dp)
                .scale(scale)
                .drawBehind { drawCircle(color = PrimaryOrange.copy(alpha = alpha)) }
        )
        // White border
        Box(
            modifier = Modifier
                .size(15.dp)
                .clip(CircleShape)
                .drawBehind {
                    drawCircle(
                        color = Color.White,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                    )
                }
        )
        // Solid navy inner dot
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(NavyGradientStart)
        )
    }
}
