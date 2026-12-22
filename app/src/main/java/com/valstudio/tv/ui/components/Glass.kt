package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Степень затемнения плашек (0 — полностью прозрачные, 1 — сплошной чёрный). */
val LocalPanelAlpha = compositionLocalOf { 0.45f }

/** Чёрная матовая плашка с настраиваемой прозрачностью и тонкой светлой кромкой. */
fun Modifier.glass(shape: Shape): Modifier = composed {
    val alpha = LocalPanelAlpha.current.coerceIn(0f, 1f)
    this
        .clip(shape)
        .background(Color(0xFF050608).copy(alpha = alpha))
        .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
}

/** Делает виджет доступным для навигации пультом: рамка и лёгкое увеличение в фокусе, OK вызывает onClick. */
fun Modifier.tvFocusable(shape: Shape, onClick: () -> Unit): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.65f),
        label = "widgetFocusScale"
    )
    this
        .scale(scale)
        .onFocusChanged { focused = it.isFocused }
        .clickable(onClick = onClick)
        .then(if (focused) Modifier.border(2.dp, Color.White, shape) else Modifier)
}

/**
 * Объёмная стеклянная «колба» для нижней панели: тень снизу, тонированное тело,
 * верхний блик, нижний отсвет, яркая кромка и тёмный внутренний контур для толщины стекла.
 * Затемнение тела по-прежнему управляется общей настройкой прозрачности.
 */
fun Modifier.glassCapsule(): Modifier = glass3D()

/** Объёмное стекло: cornerRadius = null — полная капсула, иначе скруглённый прямоугольник. */
fun Modifier.glass3D(cornerRadius: Dp? = null, elevation: Dp = 30.dp, tint: Float? = null): Modifier = composed {
    val alpha = (tint ?: LocalPanelAlpha.current).coerceIn(0f, 1f)
    val shape = if (cornerRadius == null) RoundedCornerShape(percent = 50) else RoundedCornerShape(cornerRadius)
    this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black,
            spotColor = Color.Black
        )
        .clip(shape)
        .background(Color(0xFF050608).copy(alpha = alpha))
        .drawBehind {
            val w = size.width
            val h = size.height
            val r = if (cornerRadius == null) h / 2f else minOf(cornerRadius.toPx(), h / 2f)
            val px = 1.dp.toPx()

            // объём тела: светлее сверху, холодный отсвет снизу
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent,
                        Color(0xFF7DB4FF).copy(alpha = 0.14f)
                    )
                )
            )
            // верхний блик
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0f)),
                    startY = h * 0.05f,
                    endY = h * 0.52f
                ),
                topLeft = Offset(r * 0.6f, h * 0.05f),
                size = Size(w - r * 1.2f, h * 0.47f),
                cornerRadius = CornerRadius(r * 0.75f)
            )
            // нижний отсвет
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.16f)),
                    startY = h * 0.62f,
                    endY = h * 0.96f
                ),
                topLeft = Offset(r * 0.75f, h * 0.62f),
                size = Size(w - r * 1.5f, h * 0.34f),
                cornerRadius = CornerRadius(r * 0.6f)
            )
            // тёмный внутренний контур — толщина стекла
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.35f),
                topLeft = Offset(2.5f * px, 2.5f * px),
                size = Size(w - 5f * px, h - 5f * px),
                cornerRadius = CornerRadius(r - 2.5f * px),
                style = Stroke(width = 2.5f * px)
            )
            // яркая внешняя кромка
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.90f),
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.50f)
                    )
                ),
                cornerRadius = CornerRadius(r),
                style = Stroke(width = 1.5f * px)
            )
        }
}

/**
 * Квадратная стеклянная плашка под иконку приложения: тёмное прозрачное тело, диагональный блик
 * из левого верхнего угла, тёмный внутренний контур и яркая скошенная кромка (сверху ярче, снизу темнее).
 */
fun Modifier.glassTile(cornerRadius: Dp = 15.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = 6.dp,
            shape = shape,
            clip = false,
            ambientColor = Color.Black,
            spotColor = Color.Black
        )
        .clip(shape)
        .background(Color(0xFF07090D).copy(alpha = 0.62f))
        .drawBehind {
            val w = size.width
            val h = size.height
            val r = minOf(cornerRadius.toPx(), minOf(w, h) / 2f)
            val px = 1.dp.toPx()

            // диагональный блик от левого верхнего угла
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.08f),
                        Color.Transparent,
                        Color(0xFF7DB4FF).copy(alpha = 0.16f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            // верхний мягкий блик
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0f)),
                    startY = h * 0.04f,
                    endY = h * 0.45f
                ),
                topLeft = Offset(r * 0.5f, h * 0.04f),
                size = Size(w - r, h * 0.41f),
                cornerRadius = CornerRadius(r * 0.7f)
            )
            // тёмный внутренний контур — толщина стекла
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.40f),
                topLeft = Offset(2.5f * px, 2.5f * px),
                size = Size(w - 5f * px, h - 5f * px),
                cornerRadius = CornerRadius(r - 2.5f * px),
                style = Stroke(width = 2.5f * px)
            )
            // яркая скошенная кромка
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.30f),
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.60f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                cornerRadius = CornerRadius(r),
                style = Stroke(width = 1.6f * px)
            )
        }
}
