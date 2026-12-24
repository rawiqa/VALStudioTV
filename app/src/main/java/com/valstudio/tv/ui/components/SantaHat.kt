package com.valstudio.tv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import java.util.Calendar

/** Шапка Санты видна с 1 декабря до 8 января включительно, 9 января убирается сама. */
fun isSantaSeason(): Boolean {
    val c = Calendar.getInstance()
    val month = c.get(Calendar.MONTH)
    val day = c.get(Calendar.DAY_OF_MONTH)
    return month == Calendar.DECEMBER || (month == Calendar.JANUARY && day <= 8)
}

/**
 * Красно-белая шапка Санты с пушистым помпоном: объёмный красный колпак с бликом, тенью и складкой,
 * меховая опушка из пушистых «кудряшек», помпон с мягким градиентом. Рисуется один раз и кэшируется.
 */
@Composable
fun SantaHat(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.rotate(10f)) {
        val w = size.width
        val h = size.height
        fun px(v: Float) = v * w
        fun py(v: Float) = v * h

        // мягкая тень под шапкой
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.40f), Color.Transparent),
                center = Offset(px(0.46f), py(0.94f)),
                radius = px(0.46f)
            ),
            topLeft = Offset(px(0.0f), py(0.88f)),
            size = Size(px(0.92f), py(0.12f))
        )

        // колпак
        val body = Path().apply {
            moveTo(px(0.12f), py(0.74f))
            cubicTo(px(0.08f), py(0.40f), px(0.28f), py(0.08f), px(0.60f), py(0.10f))
            cubicTo(px(0.76f), py(0.11f), px(0.84f), py(0.22f), px(0.84f), py(0.36f))
            cubicTo(px(0.84f), py(0.50f), px(0.82f), py(0.62f), px(0.80f), py(0.74f))
            close()
        }
        drawPath(
            path = body,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF6B5E), Color(0xFFE11D2A), Color(0xFF9F1239)),
                start = Offset(px(0.10f), py(0.10f)),
                end = Offset(px(0.85f), py(0.75f))
            )
        )
        // блик на колпаке
        val shine = Path().apply {
            moveTo(px(0.16f), py(0.70f))
            cubicTo(px(0.13f), py(0.42f), px(0.30f), py(0.16f), px(0.56f), py(0.15f))
            cubicTo(px(0.40f), py(0.22f), px(0.28f), py(0.40f), px(0.26f), py(0.70f))
            close()
        }
        drawPath(shine, Color.White.copy(alpha = 0.24f))
        // тень с правой стороны для объёма
        val shade = Path().apply {
            moveTo(px(0.70f), py(0.74f))
            cubicTo(px(0.74f), py(0.55f), px(0.78f), py(0.40f), px(0.76f), py(0.24f))
            cubicTo(px(0.82f), py(0.30f), px(0.84f), py(0.40f), px(0.84f), py(0.50f))
            lineTo(px(0.80f), py(0.74f))
            close()
        }
        drawPath(shade, Color.Black.copy(alpha = 0.22f))
        // складка
        val fold = Path().apply {
            moveTo(px(0.34f), py(0.72f))
            cubicTo(px(0.36f), py(0.55f), px(0.46f), py(0.36f), px(0.60f), py(0.22f))
        }
        drawPath(
            path = fold,
            color = Color(0xFF7F1020).copy(alpha = 0.35f),
            style = Stroke(width = py(0.014f), cap = StrokeCap.Round)
        )

        // меховая опушка
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, Color(0xFFF1F5F9), Color(0xFFCBD5E1)),
                startY = py(0.64f),
                endY = py(0.94f)
            ),
            topLeft = Offset(px(0.04f), py(0.66f)),
            size = Size(px(0.84f), py(0.28f)),
            cornerRadius = CornerRadius(py(0.14f))
        )
        // пушистые «кудряшки» по верхнему и нижнему краю опушки
        for (k in 0..9) {
            val cx = px(0.08f + k * 0.08f)
            drawCircle(Color.White, px(0.050f), Offset(cx, py(0.675f)))
            drawCircle(Color(0xFFF1F5F9), px(0.050f), Offset(cx + px(0.02f), py(0.925f)))
        }
        // штрихи меха
        for (k in 0..6) {
            val sx = px(0.12f + k * 0.11f)
            drawLine(
                color = Color(0xFFCBD5E1).copy(alpha = 0.75f),
                start = Offset(sx, py(0.76f)),
                end = Offset(sx + px(0.025f), py(0.86f)),
                strokeWidth = py(0.012f),
                cap = StrokeCap.Round
            )
        }

        // помпон
        val pc = Offset(px(0.84f), py(0.35f))
        for (k in 0 until 9) {
            val ang = Math.PI * 2.0 * k / 9
            drawCircle(
                Color.White,
                px(0.052f),
                Offset(pc.x + (Math.cos(ang) * px(0.085f)).toFloat(), pc.y + (Math.sin(ang) * px(0.085f)).toFloat())
            )
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFF8FAFC), Color(0xFFCBD5E1)),
                center = Offset(pc.x - px(0.03f), pc.y - px(0.03f)),
                radius = px(0.13f)
            ),
            radius = px(0.10f),
            center = pc
        )
        drawCircle(Color.White.copy(alpha = 0.9f), px(0.026f), Offset(pc.x - px(0.035f), pc.y - px(0.04f)))
    }
}
