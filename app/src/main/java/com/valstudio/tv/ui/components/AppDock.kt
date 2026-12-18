package com.valstudio.tv.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.valstudio.tv.data.model.AppInfo

private val TileShape = RoundedCornerShape(22.dp)
private val IconShape = RoundedCornerShape(16.dp)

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
            .glass(RoundedCornerShape(34.dp), dockOpacity.coerceIn(0.15f, 0.9f))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockApps.forEach { app ->
            DockAppItem(app = app, iconSize = iconSizeDp.dp, onClick = { onLaunchApp(app) })
        }

        DockUtilityItem(
            label = "Приложения",
            icon = Icons.Rounded.Apps,
            colors = listOf(Color(0xFF4FACFE), Color(0xFF7B61FF)),
            iconSize = iconSizeDp.dp,
            onClick = onOpenAllApps
        )
        DockUtilityItem(
            label = "Настройки",
            icon = Icons.Rounded.Settings,
            colors = listOf(Color(0xFFFFB347), Color(0xFFFF5E8A)),
            iconSize = iconSizeDp.dp,
            onClick = onOpenLauncherSettings
        )
        DockUtilityItem(
            label = "Настройки ТВ",
            icon = Icons.Rounded.Tv,
            colors = listOf(Color(0xFF34D399), Color(0xFF0EA5E9)),
            iconSize = iconSizeDp.dp,
            onClick = onOpenTvSettings
        )
    }
}

@Composable
private fun DockTile(
    label: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.14f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "tileScale"
    )
    val fill by animateFloatAsState(if (focused) 0.26f else 0f, label = "tileFill")
    val labelAlpha by animateFloatAsState(if (focused) 1f else 0.0f, label = "tileLabel")

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(TileShape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .background(Color.White.copy(alpha = fill))
            .border(
                width = if (focused) 2.dp else 0.dp,
                brush = Brush.verticalGradient(listOf(Color.White, Color.White.copy(alpha = 0.45f))),
                shape = TileShape
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alpha(labelAlpha)
        )
    }
}

@Composable
private fun DockAppItem(app: AppInfo, iconSize: Dp, onClick: () -> Unit) {
    val bitmap = remember(app.packageName) {
        app.icon?.let { runCatching { it.toBitmap(128, 128).asImageBitmap() }.getOrNull() }
    }
    DockTile(label = app.label, onClick = onClick) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                modifier = Modifier.size(iconSize).clip(IconShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(IconShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)))),
                contentAlignment = Alignment.Center
            ) {
                Text(text = app.label.take(1).uppercase(), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DockUtilityItem(
    label: String,
    icon: ImageVector,
    colors: List<Color>,
    iconSize: Dp,
    onClick: () -> Unit
) {
    DockTile(label = label, onClick = onClick) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(IconShape)
                .background(Brush.linearGradient(colors)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(iconSize * 0.5f)
            )
        }
    }
}
