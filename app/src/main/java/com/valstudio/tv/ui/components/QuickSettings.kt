package com.valstudio.tv.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.valstudio.tv.data.system.TvInputEntry

/** Кнопка-шестерёнка под значком Wi-Fi: такая же стеклянная плашка. */
@Composable
fun SettingsPill(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .tvFocusable(RoundedCornerShape(percent = 50), onClick)
            .glass3D(elevation = 20.dp)
            .padding(horizontal = 24.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = "Настройки",
            tint = Color(0xFFF8FAFC),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun GlassTile(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    big: Boolean = true,
    requester: FocusRequester? = null,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(26.dp)
    val base = if (requester != null) modifier.focusRequester(requester) else modifier
    Column(
        modifier = base
            .clip(shape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .then(if (focused) Modifier.border(2.5.dp, Color.White, shape) else Modifier)
            .glass3D(cornerRadius = 26.dp, elevation = 0.dp, tint = 0.2f)
            .background(if (focused) Color.White.copy(alpha = 0.16f) else Color.Transparent)
            .padding(horizontal = 18.dp, vertical = if (big) 26.dp else 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (big) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Color.White.copy(alpha = 0.75f), fontSize = 15.sp, textAlign = TextAlign.Center)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                    if (subtitle != null) {
                        Text(subtitle, color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** Стеклянное окно с четырьмя плитками: настройки лаунчера, настройки ТВ, входы, ТВ-каналы. */
@Composable
fun QuickSettingsDialog(
    onLauncherSettings: () -> Unit,
    onTvSettings: () -> Unit,
    onInputs: () -> Unit,
    onLiveTv: () -> Unit,
    onDismiss: () -> Unit
) {
    val first = remember { FocusRequester() }
    val openedAt = remember { System.currentTimeMillis() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
    fun guarded(action: () -> Unit): () -> Unit = { if (System.currentTimeMillis() - openedAt > 400L) action() }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .width(760.dp)
                .glass3D(cornerRadius = 34.dp, elevation = 0.dp, tint = 0.9f)
                .padding(26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassTile(
                    title = "Главный экран", subtitle = "Настройки лаунчера", icon = Icons.Rounded.Tune,
                    modifier = Modifier.weight(1f), requester = first, onClick = guarded(onLauncherSettings)
                )
                GlassTile(
                    title = "Настройки ТВ", subtitle = "Системные параметры", icon = Icons.Rounded.Settings,
                    modifier = Modifier.weight(1f), onClick = guarded(onTvSettings)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassTile(
                    title = "Входы ТВ", icon = Icons.Rounded.SettingsInputHdmi, big = false,
                    modifier = Modifier.weight(1f), onClick = guarded(onInputs)
                )
                GlassTile(
                    title = "ТВ-каналы", icon = Icons.Rounded.LiveTv, big = false,
                    modifier = Modifier.weight(1f), onClick = guarded(onLiveTv)
                )
            }
            Text(
                text = "OK — открыть  ·  Назад — закрыть",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

/** Одна плашка входа: фиксированной высоты, чтобы все пять входов выглядели одинаково и влезали в окно. */
@Composable
private fun InputRow(
    title: String,
    icon: ImageVector,
    requester: FocusRequester?,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(22.dp)
    val base = if (requester != null) Modifier.focusRequester(requester) else Modifier
    Row(
        modifier = base
            .fillMaxWidth()
            .height(58.dp)
            .clip(shape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .then(if (focused) Modifier.border(2.5.dp, Color.White, shape) else Modifier)
            .glass3D(cornerRadius = 22.dp, elevation = 0.dp, tint = 0.2f)
            .background(if (focused) Color.White.copy(alpha = 0.16f) else Color.Transparent)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        Spacer(Modifier.width(16.dp))
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/** Список входов (антенна, AV, HDMI) прямо в стеклянном окне. Плашки одинаковые; если входов много, список листается. */
@Composable
fun InputsDialog(
    inputs: List<TvInputEntry>,
    onPick: (TvInputEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val first = remember { FocusRequester() }
    val openedAt = remember { System.currentTimeMillis() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .width(520.dp)
                .heightIn(max = 480.dp)
                .glass3D(cornerRadius = 30.dp, elevation = 0.dp, tint = 0.9f)
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            Text("Входы ТВ", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                inputs.forEachIndexed { i, input ->
                    InputRow(
                        title = input.label,
                        icon = if (input.passthrough) Icons.Rounded.SettingsInputHdmi else Icons.Rounded.LiveTv,
                        requester = if (i == 0) first else null,
                        onClick = { if (System.currentTimeMillis() - openedAt > 400L) onPick(input) }
                    )
                }
            }
        }
    }
}
