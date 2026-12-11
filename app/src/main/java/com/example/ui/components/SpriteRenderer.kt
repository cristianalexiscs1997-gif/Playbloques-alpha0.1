package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.SpriteType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

fun DrawScope.drawSpriteGraphic(
    sprite: SpriteType,
    colorHex: String,
    left: Float,
    top: Float,
    w: Float,
    h: Float
) {
    val tint = parseColorHex(colorHex)
    when (sprite) {
        SpriteType.NONE -> Unit

        SpriteType.HERO_BOT -> {
            // Antenna
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(left + w * 0.5f, top),
                end = Offset(left + w * 0.5f, top + h * 0.16f),
                strokeWidth = (w * 0.07f).coerceAtLeast(2f)
            )
            drawCircle(
                color = Color(0xFF22D3EE),
                radius = min(w, h) * 0.08f,
                center = Offset(left + w * 0.5f, top + h * 0.06f)
            )
            // Body
            val bodyTop = top + h * 0.14f
            val bodyH = h * 0.72f
            drawRoundRect(
                color = tint,
                topLeft = Offset(left + w * 0.08f, bodyTop),
                size = Size(w * 0.84f, bodyH),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
            )
            // Visor
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(left + w * 0.18f, bodyTop + bodyH * 0.18f),
                size = Size(w * 0.64f, bodyH * 0.36f),
                cornerRadius = CornerRadius(w * 0.1f, w * 0.1f)
            )
            // Glowing eyes
            val eyeR = min(w, h) * 0.07f
            drawCircle(Color(0xFF22D3EE), eyeR, Offset(left + w * 0.36f, bodyTop + bodyH * 0.36f))
            drawCircle(Color(0xFF22D3EE), eyeR, Offset(left + w * 0.64f, bodyTop + bodyH * 0.36f))
            // Boots
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(left + w * 0.18f, top + h * 0.84f),
                size = Size(w * 0.24f, h * 0.16f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(left + w * 0.58f, top + h * 0.84f),
                size = Size(w * 0.24f, h * 0.16f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        SpriteType.SLIME -> {
            // Rounded jelly dome
            drawRoundRect(
                color = tint,
                topLeft = Offset(left, top + h * 0.12f),
                size = Size(w, h * 0.88f),
                cornerRadius = CornerRadius(w * 0.45f, h * 0.55f)
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(left, top + h * 0.55f),
                size = Size(w, h * 0.45f),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
            )
            // Shine
            drawCircle(
                color = Color.White.copy(alpha = 0.32f),
                radius = min(w, h) * 0.12f,
                center = Offset(left + w * 0.26f, top + h * 0.32f)
            )
            // Cute eyes
            drawCircle(Color.White, min(w, h) * 0.13f, Offset(left + w * 0.34f, top + h * 0.56f))
            drawCircle(Color.White, min(w, h) * 0.13f, Offset(left + w * 0.66f, top + h * 0.56f))
            drawCircle(Color(0xFF0F172A), min(w, h) * 0.065f, Offset(left + w * 0.36f, top + h * 0.56f))
            drawCircle(Color(0xFF0F172A), min(w, h) * 0.065f, Offset(left + w * 0.64f, top + h * 0.56f))
        }

        SpriteType.ROCKET -> {
            // Flame
            val flame = Path().apply {
                moveTo(left + w * 0.36f, top + h * 0.78f)
                lineTo(left + w * 0.5f, top + h)
                lineTo(left + w * 0.64f, top + h * 0.78f)
                close()
            }
            drawPath(flame, Color(0xFFF59E0B))
            // Side fins
            val leftFin = Path().apply {
                moveTo(left + w * 0.24f, top + h * 0.52f)
                lineTo(left + w * 0.04f, top + h * 0.82f)
                lineTo(left + w * 0.26f, top + h * 0.78f)
                close()
            }
            val rightFin = Path().apply {
                moveTo(left + w * 0.76f, top + h * 0.52f)
                lineTo(left + w * 0.96f, top + h * 0.82f)
                lineTo(left + w * 0.74f, top + h * 0.78f)
                close()
            }
            drawPath(leftFin, Color(0xFFF43F5E))
            drawPath(rightFin, Color(0xFFF43F5E))
            // Hull
            val hull = Path().apply {
                moveTo(left + w * 0.5f, top)
                lineTo(left + w * 0.78f, top + h * 0.42f)
                lineTo(left + w * 0.74f, top + h * 0.8f)
                lineTo(left + w * 0.26f, top + h * 0.8f)
                lineTo(left + w * 0.22f, top + h * 0.42f)
                close()
            }
            drawPath(hull, tint)
            // Cockpit window
            drawCircle(Color(0xFF0F172A), min(w, h) * 0.16f, Offset(left + w * 0.5f, top + h * 0.44f))
            drawCircle(Color(0xFF38BDF8), min(w, h) * 0.11f, Offset(left + w * 0.5f, top + h * 0.44f))
        }

        SpriteType.KNIGHT -> {
            // Helmet/Body
            drawRoundRect(
                color = tint,
                topLeft = Offset(left + w * 0.1f, top + h * 0.08f),
                size = Size(w * 0.8f, h * 0.86f),
                cornerRadius = CornerRadius(w * 0.25f, w * 0.25f)
            )
            // Headband / Crown strip
            drawRoundRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(left + w * 0.08f, top + h * 0.24f),
                size = Size(w * 0.84f, h * 0.14f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Face visor
            drawRoundRect(
                color = Color(0xFFFDE68A),
                topLeft = Offset(left + w * 0.2f, top + h * 0.4f),
                size = Size(w * 0.6f, h * 0.28f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(Color(0xFF1E293B), min(w, h) * 0.06f, Offset(left + w * 0.38f, top + h * 0.54f))
            drawCircle(Color(0xFF1E293B), min(w, h) * 0.06f, Offset(left + w * 0.62f, top + h * 0.54f))
        }

        SpriteType.COIN -> {
            val cx = left + w / 2f
            val cy = top + h / 2f
            val r = min(w, h) / 2f
            drawCircle(Color(0xFFD97706), r, Offset(cx, cy))
            drawCircle(tint, r * 0.84f, Offset(cx, cy))
            drawCircle(Color(0xFFFEF3C7).copy(alpha = 0.7f), r * 0.64f, Offset(cx, cy), style = Stroke(width = (r * 0.12f).coerceAtLeast(1.5f)))
            drawRoundRect(
                color = Color(0xFFFEF3C7),
                topLeft = Offset(cx - r * 0.12f, cy - r * 0.34f),
                size = Size(r * 0.24f, r * 0.68f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        SpriteType.GEM -> {
            val outer = Path().apply {
                moveTo(left + w * 0.25f, top + h * 0.08f)
                lineTo(left + w * 0.75f, top + h * 0.08f)
                lineTo(left + w, top + h * 0.38f)
                lineTo(left + w * 0.5f, top + h * 0.96f)
                lineTo(left, top + h * 0.38f)
                close()
            }
            drawPath(outer, tint)
            val facet = Path().apply {
                moveTo(left + w * 0.34f, top + h * 0.14f)
                lineTo(left + w * 0.66f, top + h * 0.14f)
                lineTo(left + w * 0.78f, top + h * 0.38f)
                lineTo(left + w * 0.5f, top + h * 0.82f)
                lineTo(left + w * 0.22f, top + h * 0.38f)
                close()
            }
            drawPath(facet, Color.White.copy(alpha = 0.28f))
            drawLine(
                color = Color.White.copy(alpha = 0.5f),
                start = Offset(left, top + h * 0.38f),
                end = Offset(left + w, top + h * 0.38f),
                strokeWidth = 1.5f
            )
        }

        SpriteType.HEART -> {
            val path = Path().apply {
                moveTo(left + w * 0.5f, top + h * 0.92f)
                cubicTo(
                    left - w * 0.05f, top + h * 0.55f,
                    left + w * 0.05f, top + h * 0.05f,
                    left + w * 0.5f, top + h * 0.30f
                )
                cubicTo(
                    left + w * 0.95f, top + h * 0.05f,
                    left + w * 1.05f, top + h * 0.55f,
                    left + w * 0.5f, top + h * 0.92f
                )
                close()
            }
            drawPath(path, tint)
            drawCircle(
                color = Color.White.copy(alpha = 0.38f),
                radius = min(w, h) * 0.11f,
                center = Offset(left + w * 0.30f, top + h * 0.34f)
            )
        }

        SpriteType.POTION -> {
            // Cork
            drawRoundRect(
                color = Color(0xFFD97706),
                topLeft = Offset(left + w * 0.38f, top),
                size = Size(w * 0.24f, h * 0.16f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Neck
            drawRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(left + w * 0.35f, top + h * 0.14f),
                size = Size(w * 0.30f, h * 0.18f)
            )
            // Bulb
            val cx = left + w * 0.5f
            val cy = top + h * 0.64f
            val r = min(w * 0.42f, h * 0.36f)
            drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.45f), r, Offset(cx, cy))
            drawCircle(tint, r * 0.82f, Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = 0.45f), r * 0.2f, Offset(cx - r * 0.32f, cy - r * 0.25f))
        }

        SpriteType.GRASS_BLOCK -> {
            // Soil base
            drawRoundRect(
                color = Color(0xFF78350F),
                topLeft = Offset(left, top + h * 0.2f),
                size = Size(w, h * 0.8f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Grass top strip
            val grassH = (h * 0.36f).coerceAtLeast(6f)
            drawRoundRect(
                color = tint,
                topLeft = Offset(left, top),
                size = Size(w, grassH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(left + 3f, top + 2f),
                size = Size((w - 6f).coerceAtLeast(2f), grassH * 0.35f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        SpriteType.BRICK_WALL -> {
            drawRoundRect(
                color = tint,
                topLeft = Offset(left, top),
                size = Size(w, h),
                cornerRadius = CornerRadius(5f, 5f)
            )
            val mortar = Color.Black.copy(alpha = 0.28f)
            val rowH = h / 2f
            drawLine(mortar, Offset(left, top + rowH), Offset(left + w, top + rowH), strokeWidth = 2f)
            val colStep = (w / 4f).coerceAtLeast(14f)
            var xCursor = left + colStep
            while (xCursor < left + w - 4f) {
                drawLine(mortar, Offset(xCursor, top), Offset(xCursor, top + rowH), strokeWidth = 2f)
                xCursor += colStep
            }
            var xCursor2 = left + colStep * 0.5f
            while (xCursor2 < left + w - 4f) {
                drawLine(mortar, Offset(xCursor2, top + rowH), Offset(xCursor2, top + h), strokeWidth = 2f)
                xCursor2 += colStep
            }
        }

        SpriteType.CRATE -> {
            drawRoundRect(
                color = tint,
                topLeft = Offset(left, top),
                size = Size(w, h),
                cornerRadius = CornerRadius(6f, 6f)
            )
            val woodDark = Color(0xFF78350F).copy(alpha = 0.65f)
            drawRoundRect(
                color = woodDark,
                topLeft = Offset(left, top),
                size = Size(w, h),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = (min(w, h) * 0.1f).coerceAtLeast(2f))
            )
            drawLine(woodDark, Offset(left + 4f, top + 4f), Offset(left + w - 4f, top + h - 4f), strokeWidth = 3f)
            drawLine(woodDark, Offset(left + w - 4f, top + 4f), Offset(left + 4f, top + h - 4f), strokeWidth = 3f)
        }

        SpriteType.CLOUD -> {
            val baseColor = tint
            drawRoundRect(
                color = baseColor,
                topLeft = Offset(left + w * 0.08f, top + h * 0.42f),
                size = Size(w * 0.84f, h * 0.56f),
                cornerRadius = CornerRadius(h * 0.28f, h * 0.28f)
            )
            drawCircle(baseColor, min(w, h) * 0.34f, Offset(left + w * 0.36f, top + h * 0.45f))
            drawCircle(baseColor, min(w, h) * 0.40f, Offset(left + w * 0.58f, top + h * 0.40f))
        }

        SpriteType.SPIKES -> {
            val count = 3
            val spikeW = w / count
            for (k in 0 until count) {
                val sx = left + k * spikeW
                val spike = Path().apply {
                    moveTo(sx + spikeW * 0.5f, top)
                    lineTo(sx + spikeW, top + h)
                    lineTo(sx, top + h)
                    close()
                }
                drawPath(spike, Color(0xFFE2E8F0))
                val tip = Path().apply {
                    moveTo(sx + spikeW * 0.5f, top)
                    lineTo(sx + spikeW * 0.72f, top + h * 0.45f)
                    lineTo(sx + spikeW * 0.28f, top + h * 0.45f)
                    close()
                }
                drawPath(tip, tint)
            }
        }

        SpriteType.SAW -> {
            val cx = left + w / 2f
            val cy = top + h / 2f
            val r = min(w, h) / 2f
            val teeth = Path()
            val numPoints = 16
            for (i in 0 until numPoints) {
                val angle = i * (2.0 * PI / numPoints)
                val rad = if (i % 2 == 0) r else r * 0.72f
                val px = cx + (rad * cos(angle)).toFloat()
                val py = cy + (rad * sin(angle)).toFloat()
                if (i == 0) teeth.moveTo(px, py) else teeth.lineTo(px, py)
            }
            teeth.close()
            drawPath(teeth, Color(0xFFCBD5E1))
            drawCircle(tint, r * 0.38f, Offset(cx, cy))
            drawCircle(Color(0xFF0F172A), r * 0.16f, Offset(cx, cy))
        }

        SpriteType.FLAG -> {
            // Pole
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(left + w * 0.16f, top + h * 0.08f),
                size = Size((w * 0.11f).coerceAtLeast(3f), h * 0.92f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Finial
            drawCircle(Color(0xFFFBBF24), min(w, h) * 0.09f, Offset(left + w * 0.21f, top + h * 0.08f))
            // Pennant
            val flagPath = Path().apply {
                moveTo(left + w * 0.26f, top + h * 0.12f)
                lineTo(left + w * 0.96f, top + h * 0.32f)
                lineTo(left + w * 0.26f, top + h * 0.56f)
                close()
            }
            drawPath(flagPath, tint)
            // Accent stripe
            val innerFlag = Path().apply {
                moveTo(left + w * 0.34f, top + h * 0.22f)
                lineTo(left + w * 0.72f, top + h * 0.32f)
                lineTo(left + w * 0.34f, top + h * 0.44f)
                close()
            }
            drawPath(innerFlag, Color.White.copy(alpha = 0.7f))
        }

        SpriteType.PORTAL -> {
            val cx = left + w / 2f
            val cy = top + h / 2f
            val r = min(w, h) / 2f
            drawCircle(tint.copy(alpha = 0.35f), r, Offset(cx, cy))
            drawCircle(tint, r * 0.78f, Offset(cx, cy), style = Stroke(width = (r * 0.18f).coerceAtLeast(2f)))
            drawCircle(Color(0xFF22D3EE), r * 0.52f, Offset(cx, cy), style = Stroke(width = (r * 0.15f).coerceAtLeast(2f)))
            drawCircle(Color.White.copy(alpha = 0.85f), r * 0.26f, Offset(cx, cy))
        }
    }
}
