package com.valstudio.tv.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.valstudio.tv.data.model.AppInfo

@Composable
fun AppDock(
    dockApps: List<AppInfo>,
    iconSizeDp: Float,
    dockOpacity: Float,
    accentColor: Color,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onOpenTvSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFF0B111E).copy(alpha = dockOpacity.coerceIn(0.15f, 0.9f)))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockApps.forEach { app ->
            DockAppItem(
                app = app,
                iconSize = iconSizeDp.dp,
                accentColor = accentColor,
                onClick = { onLaunchApp(app) }
            )
        }

        DockUtilityItem(
            label = "Приложения",
            icon = Icons.Rounded.Apps,
            iconSize = iconSizeDp.dp,
            accentColor = accentColor,
            onClick = onOpenAllApps
        )

        DockUtilityItem(
            label = "Настройки",
            icon = Icons.Rounded.Settings,
            iconSize = iconSizeDp.dp,
            accentColor = accentColor,
            onClick = onOpenLauncherSettings
        )

        DockUtilityItem(
            label = "Настройки ТВ",
            icon = Icons.Rounded.Tv,
            iconSize = iconSizeDp.dp,
            accentColor = accentColor,
            onClick = onOpenTvSettings
        )
    }
}

@Composable
private fun DockAppItem(
    app: AppInfo,
    iconSize: Dp,
    accentColor: Color,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (focused) 1.1f else 1f, label = "dockScale")
    val bitmap = remember(app.packageName) {
        app.icon?.let { runCatching { it.toBitmap(128, 128).asImageBitmap() }.getOrNull() }
    }

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .border(
                width = if (focused) 2.5.dp else 1.dp,
                color = if (focused) accentColor else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(18.dp)
            )
            .background(if (focused) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1E293B)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = app.label.take(1).uppercase(), color = Color.White, fontSize = 22.sp)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            color = if (focused) Color.White else Color(0xFFCBD5E1),
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DockUtilityItem(
    label: String,
    icon: ImageVector,
    iconSize: Dp,
    accentColor: Color,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (focused) 1.1f else 1f, label = "utilScale")

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .border(
                width = if (focused) 2.5.dp else 1.dp,
                color = if (focused) accentColor else Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(18.dp)
            )
            .background(if (focused) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.07f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF162033)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (focused) accentColor else Color(0xFFE2E8F0),
                modifier = Modifier.size(iconSize * 0.48f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = if (focused) Color.White else Color(0xFFCBD5E1),
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
