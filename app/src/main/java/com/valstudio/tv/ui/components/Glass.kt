package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
