package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Диалог в стиле объёмного стекла: замена системному AlertDialog. */
@Composable
fun GlassAlert(
    title: String,
    text: String,
    confirmText: String?,
    onConfirm: () -> Unit,
    dismissText: String?,
    onDismiss: () -> Unit,
    progress: Float? = null
) {
    val confirmFocus = remember { FocusRequester() }
    val openedAt = remember { System.currentTimeMillis() }
    LaunchedEffect(confirmText) {
        if (confirmText != null) runCatching { confirmFocus.requestFocus() }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier.navThrottle()
                .width(580.dp)
                .glass3D(cornerRadius = 30.dp, elevation = 0.dp, tint = 0.9f)
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(text = text, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, lineHeight = 22.sp)
            if (progress != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .background(Color(0xFF22C55E))
                    )
                }
            }
            if (confirmText != null || dismissText != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (confirmText != null) {
                        UpdateButton(
                            text = confirmText,
                            primary = true,
                            requester = confirmFocus,
                            modifier = Modifier.weight(1f),
                            onClick = { if (System.currentTimeMillis() - openedAt > 400L) onConfirm() }
                        )
                    }
                    if (dismissText != null) {
                        UpdateButton(
                            text = dismissText,
                            primary = false,
                            modifier = Modifier.weight(1f),
                            onClick = { if (System.currentTimeMillis() - openedAt > 400L) onDismiss() }
                        )
                    }
                }
            }
        }
    }
}
