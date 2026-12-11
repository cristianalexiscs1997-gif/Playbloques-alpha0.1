package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.engine.RuntimeParticle
import com.example.model.ShapeType
import com.example.model.SpriteType
import com.example.model.WORLD_HEIGHT
import com.example.model.WORLD_WIDTH
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

fun parseColorHex(hex: String, fallback: Color = Color(0xFFFF5A36)): Color {
    return try {
        val cleaned = hex.removePrefix("#")
        val parsed = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000L or parsed)
            8 -> Color(parsed)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

fun DrawScope.drawSceneGrid(backgroundColorHex: String) {
    val bgColor = parseColorHex(backgroundColorHex, Color(0xFF13152A))
    drawRect(color = bgColor)

    val gridColor = Color.White.copy(alpha = 0.06f)
    val cols = 10
    val rows = 6
    val stepX = size.width / cols
    val stepY = size.height / rows

    for (c in 1 until cols) {
        val x = c * stepX
        drawLine(gridColor, start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = 1.2f)
    }
    for (r in 1 until rows) {
        val y = r * stepY
        drawLine(gridColor, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1.2f)
    }
}

fun DrawScope.drawParticles(particles: List<RuntimeParticle>) {
    if (particles.isEmpty()) return
    val scaleX = size.width / WORLD_WIDTH
    val scaleY = size.height / WORLD_HEIGHT
    val avgScale = (scaleX + scaleY) * 0.5f

    particles.forEach { p ->
        val alpha = (p.life / p.maxLife.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val color = parseColorHex(p.colorHex).copy(alpha = alpha)
        drawCircle(
            color = color,
            radius = (p.radius * avgScale * (0.4f + 0.6f * alpha)).coerceAtLeast(1.5f),
            center = Offset(p.x * scaleX, p.y * scaleY)
        )
    }
}

fun DrawScope.drawGameShape(
    shape: ShapeType,
    sprite: SpriteType = SpriteType.NONE,
    colorHex: String,
    worldX: Float,
    worldY: Float,
    worldW: Float,
    worldH: Float,
    isSelected: Boolean = false,
    customImage: ImageBitmap? = null,
    rotationDeg: Float = 0f,
    flipX: Boolean = false,
    opacity: Float = 1f,
    isHitFlash: Boolean = false,
    health: Int = 0,
    maxHealth: Int = 0,
    isCameraTarget: Boolean = false,
    isSolid: Boolean = true,
    showEditorGizmos: Boolean = false
) {
    val scaleX = size.width / WORLD_WIDTH
    val scaleY = size.height / WORLD_HEIGHT

    val left = worldX * scaleX
    val top = worldY * scaleY
    val w = (worldW * scaleX).coerceAtLeast(4f)
    val h = (worldH * scaleY).coerceAtLeast(4f)
    val cx = left + w / 2f
    val cy = top + h / 2f
    val pivot = Offset(cx, cy)

    val safeAlpha = opacity.coerceIn(0.1f, 1f)
    val baseFill = parseColorHex(colorHex)
    val fill = if (isHitFlash) Color.White else baseFill.copy(alpha = baseFill.alpha * safeAlpha)
    val highlight = Color.White.copy(alpha = 0.24f * safeAlpha)

    withTransform({
        if (rotationDeg != 0f) {
            rotate(degrees = rotationDeg, pivot = pivot)
        }
        if (flipX) {
            scale(scaleX = -1f, scaleY = 1f, pivot = pivot)
        }
    }) {
        if (customImage != null) {
            drawImage(
                image = customImage,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
                alpha = safeAlpha,
                filterQuality = FilterQuality.None
            )
            if (isHitFlash) {
                drawRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(left, top),
                    size = Size(w, h)
                )
            }
        } else if (sprite != SpriteType.NONE) {
            drawSpriteGraphic(
                sprite = sprite,
                colorHex = if (isHitFlash) "#FFFFFF" else colorHex,
                left = left,
                top = top,
                w = w,
                h = h
            )
            if (safeAlpha < 0.99f) {
                drawRect(
                    color = Color(0xFF13152A).copy(alpha = (1f - safeAlpha) * 0.55f),
                    topLeft = Offset(left, top),
                    size = Size(w, h)
                )
            }
        } else when (shape) {
            ShapeType.SQUARE -> {
                val radius = min(w, h) * 0.18f
                drawRoundRect(
                    color = fill,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(radius, radius)
                )
                drawRoundRect(
                    color = highlight,
                    topLeft = Offset(left + w * 0.1f, top + h * 0.08f),
                    size = Size(w * 0.8f, h * 0.16f),
                    cornerRadius = CornerRadius(radius * 0.6f, radius * 0.6f)
                )
            }
            ShapeType.PLATFORM -> {
                val radius = min(w, h) * 0.35f
                drawRoundRect(
                    color = fill,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(radius, radius)
                )
                drawRoundRect(
                    color = highlight,
                    topLeft = Offset(left + 4f, top + 2f),
                    size = Size((w - 8f).coerceAtLeast(2f), (h * 0.25f).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(radius, radius)
                )
            }
            ShapeType.CIRCLE -> {
                val r = min(w, h) / 2f
                drawCircle(color = fill, radius = r, center = pivot)
                drawCircle(
                    color = highlight,
                    radius = r * 0.28f,
                    center = Offset(cx - r * 0.28f, cy - r * 0.28f)
                )
            }
            ShapeType.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(left + w / 2f, top)
                    lineTo(left + w, top + h)
                    lineTo(left, top + h)
                    close()
                }
                drawPath(path = path, color = fill)
                val innerPath = Path().apply {
                    moveTo(left + w / 2f, top + h * 0.22f)
                    lineTo(left + w * 0.72f, top + h * 0.85f)
                    lineTo(left + w * 0.28f, top + h * 0.85f)
                    close()
                }
                drawPath(path = innerPath, color = highlight)
            }
            ShapeType.STAR -> {
                val outerR = min(w, h) / 2f
                val innerR = outerR * 0.45f
                val path = Path()
                for (i in 0 until 10) {
                    val angle = -PI / 2.0 + i * (PI / 5.0)
                    val r = if (i % 2 == 0) outerR else innerR
                    val px = cx + (r * cos(angle)).toFloat()
                    val py = cy + (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path = path, color = fill)
                drawCircle(color = highlight, radius = innerR * 0.45f, center = pivot)
            }
        }
    }

    // Floating Health Bar (Unity World-Space HP Slider)
    if (maxHealth > 0) {
        val barW = w.coerceAtLeast(28f)
        val barH = 5f
        val barLeft = cx - barW / 2f
        val barTop = (top - 10f).coerceAtLeast(2f)
        val hpRatio = (health.toFloat() / maxHealth.toFloat()).coerceIn(0f, 1f)
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.65f),
            topLeft = Offset(barLeft, barTop),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(3f, 3f)
        )
        val hpColor = when {
            hpRatio > 0.55f -> Color(0xFF10B981)
            hpRatio > 0.25f -> Color(0xFFF59E0B)
            else -> Color(0xFFF43F5E)
        }
        drawRoundRect(
            color = hpColor,
            topLeft = Offset(barLeft, barTop),
            size = Size((barW * hpRatio).coerceAtLeast(if (health > 0) 3f else 0f), barH),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }

    // Unity Scene Gizmos (Collider2D wireframe & Camera indicator)
    if (showEditorGizmos) {
        val gizmoColor = if (isSolid) Color(0xFF10B981).copy(alpha = 0.65f) else Color(0xFFF59E0B).copy(alpha = 0.65f)
        drawRect(
            color = gizmoColor,
            topLeft = Offset(left, top),
            size = Size(w, h),
            style = Stroke(
                width = 1.6f,
                pathEffect = if (isSolid) null else PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            )
        )
        if (isCameraTarget) {
            drawCircle(
                color = Color(0xFF06B6D4),
                radius = 6f,
                center = Offset(left + w - 6f, top + 6f)
            )
            drawCircle(
                color = Color.White,
                radius = 6f,
                center = Offset(left + w - 6f, top + 6f),
                style = Stroke(width = 1.5f)
            )
        }
    }

    if (isSelected) {
        val pad = 4f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left - pad, top - pad),
            size = Size(w + pad * 2, h + pad * 2),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 3f)
        )
        val handleR = 5f
        val corners = listOf(
            Offset(left - pad, top - pad),
            Offset(left + w + pad, top - pad),
            Offset(left - pad, top + h + pad),
            Offset(left + w + pad, top + h + pad)
        )
        corners.forEach { corner ->
            drawCircle(color = Color(0xFFFF5A36), radius = handleR, center = corner)
            drawCircle(color = Color.White, radius = handleR, center = corner, style = Stroke(width = 1.5f))
        }
    }
}
