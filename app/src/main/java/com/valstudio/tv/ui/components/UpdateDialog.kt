package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.valstudio.tv.data.update.UpdateInfo
import com.valstudio.tv.data.update.formatReleaseNotes
import kotlinx.coroutines.launch

/** Окно «Доступно обновление» с описанием того, что нового в версии. */
@Composable
fun UpdateDialog(
    info: UpdateInfo,
    currentVersion: String,
    onUpdate: () -> Unit,
    onLater: () -> Unit
) {
    val notes = remember(info) { formatReleaseNotes(info.notes) }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val updateFocus = remember { FocusRequester() }
    val openedAt = remember { System.currentTimeMillis() }
    LaunchedEffect(Unit) { runCatching { updateFocus.requestFocus() } }

    Dialog(
        onDismissRequest = onLater,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalPanelAlpha provides 0.88f) {
            Column(
                modifier = Modifier.navThrottle()
                    .width(580.dp)
                    .glass3D(cornerRadius = 30.dp, elevation = 0.dp)
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Доступно обновление",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$currentVersion  →  ${info.versionName}",
                    color = Color(0xFF22C55E),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(text = "Что нового", color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                        .onKeyEvent { e ->
                            if (e.type == KeyEventType.KeyDown) {
                                when (e.key) {
                                    Key.DirectionDown -> if (scroll.canScrollForward) {
                                        scope.launch { scroll.animateScrollBy(90f) }
                                        true
                                    } else false
                                    Key.DirectionUp -> if (scroll.canScrollBackward) {
                                        scope.launch { scroll.animateScrollBy(-90f) }
                                        true
                                    } else false
                                    else -> false
                                }
                            } else false
                        }
                        .focusable()
                        .verticalScroll(scroll)
                ) {
                    Text(
                        text = notes,
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    UpdateButton(
                        text = "Обновить",
                        primary = true,
                        requester = updateFocus,
                        modifier = Modifier.weight(1f),
                        onClick = { if (System.currentTimeMillis() - openedAt > 600L) onUpdate() }
                    )
                    UpdateButton(
                        text = "Позже",
                        primary = false,
                        modifier = Modifier.weight(1f),
                        onClick = { if (System.currentTimeMillis() - openedAt > 600L) onLater() }
                    )
                }
                Text(
                    text = "После загрузки Android попросит подтвердить установку.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
internal fun UpdateButton(
    text: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    requester: FocusRequester? = null,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val own = remember { FocusRequester() }
    Box(
        modifier = modifier
            .clip(shape)
            .focusRequester(requester ?: own)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .background(
                when {
                    primary && focused -> Color(0xFF22C55E)
                    primary -> Color(0xFF16A34A).copy(alpha = 0.75f)
                    focused -> Color.White.copy(alpha = 0.22f)
                    else -> Color.White.copy(alpha = 0.08f)
                }
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.16f),
                shape = shape
            )
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}
