package com.valstudio.tv.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.valstudio.tv.data.model.AppInfo
import kotlin.math.max
import kotlin.math.roundToInt

/** Иконка приложения строго в квадрате 1:1: пропорции исходной картинки сохраняются, без растяжения. */
@Composable
fun AppIcon(app: AppInfo, size: Dp, modifier: Modifier = Modifier) {
    val bitmap = remember(app.packageName) {
        app.icon?.let { runCatching { it.toFittedBitmap(192) }.getOrNull() }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.22f))
            .background(Color(0xFF1B2333)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = app.label.take(1).uppercase(),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun Drawable.toFittedBitmap(maxSide: Int): ImageBitmap {
    val w = intrinsicWidth.takeIf { it > 0 } ?: maxSide
    val h = intrinsicHeight.takeIf { it > 0 } ?: maxSide
    val scale = maxSide.toFloat() / max(w, h)
    return toBitmap(max(1, (w * scale).roundToInt()), max(1, (h * scale).roundToInt())).asImageBitmap()
}
