package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.valstudio.tv.data.model.AppInfo

/** Меню по удержанию OK на приложении в нижней панели. */
@Composable
fun AppActionsDialog(
    app: AppInfo,
    accentColor: Color,
    onMove: () -> Unit,
    onRemoveFromDock: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val shape = RoundedCornerShape(26.dp)
        // Удержание OK, которым открыли меню, ещё может быть нажато: его повторы и отпускание
        // не должны выбирать пункт. Поэтому глушим повторы и первые 0,5 с после открытия.
        val openedAt = remember { System.currentTimeMillis() }
        fun guarded(action: () -> Unit): () -> Unit = {
            if (System.currentTimeMillis() - openedAt > 500L) action()
        }
        Column(
            modifier = Modifier
                .onPreviewKeyEvent { e ->
                    val center = e.key == Key.DirectionCenter || e.key == Key.Enter || e.key == Key.NumPadEnter
                    center && e.type == KeyEventType.KeyDown && e.nativeKeyEvent.repeatCount > 0
                }
                .width(400.dp)
                .clip(shape)
                .background(Color(0xF2080B12))
                .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // иконка в квадрате 1:1
                AppIcon(app = app, size = 48.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = app.label,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            ActionRow("Переместить в панели", "◀ ▶", accentColor, autoFocus = true, onClick = guarded(onMove))
            ActionRow("Исключить из панели", "", accentColor, onClick = guarded(onRemoveFromDock))
            ActionRow("Удалить с устройства", "", accentColor, danger = true, onClick = guarded(onUninstall))
            ActionRow("Отмена", "", accentColor, onClick = guarded(onDismiss))
        }
    }
}

@Composable
private fun ActionRow(
    title: String,
    hint: String,
    accentColor: Color,
    autoFocus: Boolean = false,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val requester = remember { FocusRequester() }
    if (autoFocus) {
        LaunchedEffect(Unit) { runCatching { requester.requestFocus() } }
    }
    val shape = RoundedCornerShape(14.dp)
    val tint = if (danger) Color(0xFFFF6B6B) else accentColor
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .focusRequester(requester)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) tint else Color.White.copy(alpha = 0.10f),
                shape = shape
            )
            .background(if (focused) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f))
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (danger) Color(0xFFFF8A8A) else Color.White,
            fontSize = 16.sp
        )
        if (hint.isNotEmpty()) {
            Text(text = hint, color = tint, fontSize = 15.sp)
        }
    }
}
