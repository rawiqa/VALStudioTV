package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Стеклянная плашка: тёмная подложка для читаемости, светлый градиент и блик по краю. */
fun Modifier.glass(shape: Shape, strength: Float = 0.42f): Modifier = this
    .clip(shape)
    .background(Color(0xFF0B1226).copy(alpha = (strength * 0.6f).coerceIn(0.1f, 0.6f)))
    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.07f))))
    .border(
        1.dp,
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.10f))),
        shape
    )
