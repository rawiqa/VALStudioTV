package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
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
        .clip(shape)
        .onFocusChanged { focused = it.isFocused }
        .clickable(onClick = onClick)
        .then(if (focused) Modifier.border(2.dp, Color.White, shape) else Modifier)
}
