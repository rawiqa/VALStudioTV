package com.valstudio.tv.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.valstudio.tv.data.model.AppInfo
import com.valstudio.tv.data.model.LauncherSettings
import com.valstudio.tv.ui.components.SeasonalWallpaper
import com.valstudio.tv.ui.components.glass
import androidx.compose.ui.graphics.Brush

@Composable
fun AppDrawerScreen(
    settings: LauncherSettings,
    apps: List<AppInfo>,
    dockPackages: List<String>,
    accentColor: Color,
    onLaunchApp: (AppInfo) -> Unit,
    onToggleDock: (AppInfo) -> Unit,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
    SeasonalWallpaper(settings)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.45f))))
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 28.dp)
            .glass(RoundedCornerShape(32.dp), 0.5f)
            .padding(horizontal = 36.dp, vertical = 26.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                var backFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .onFocusChanged { backFocused = it.isFocused }
                        .clickable(onClick = onBack)
                        .border(
                            width = if (backFocused) 2.dp else 1.dp,
                            color = if (backFocused) accentColor else Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Назад",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Назад", color = Color.White, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.width(24.dp))
                Text(
                    text = "Все приложения (${apps.size})",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "OK — запуск · Кнопка избранного — добавить в панель",
                color = Color(0xFF94A3B8),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                val inDock = dockPackages.contains(app.packageName)
                AppGridCard(
                    app = app,
                    inDock = inDock,
                    accentColor = accentColor,
                    onLaunch = { onLaunchApp(app) },
                    onToggleDock = { onToggleDock(app) }
                )
            }
        }
    }
    }
}

@Composable
private fun AppGridCard(
    app: AppInfo,
    inDock: Boolean,
    accentColor: Color,
    onLaunch: () -> Unit,
    onToggleDock: () -> Unit
) {
    var launchFocused by remember { mutableStateOf(false) }
    var favFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (launchFocused) 1.06f else 1f, animationSpec = spring(dampingRatio = 0.65f), label = "cardScale")
    val bitmap = remember(app.packageName) {
        app.icon?.let { runCatching { it.toBitmap(128, 128).asImageBitmap() }.getOrNull() }
    }

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = if (launchFocused) 0.22f else 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(20.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .onFocusChanged { launchFocused = it.isFocused }
                .clickable(onClick = onLaunch)
                .border(
                    width = if (launchFocused) 2.5.dp else 0.dp,
                    color = if (launchFocused) accentColor else Color.Transparent,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = app.label,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = app.label.take(1).uppercase(), color = Color.White, fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .onFocusChanged { favFocused = it.isFocused }
                .clickable(onClick = onToggleDock)
                .border(
                    width = if (favFocused) 2.dp else 1.dp,
                    color = if (favFocused) accentColor else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp)
                )
                .background(if (inDock) accentColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f))
                .padding(vertical = 6.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (inDock) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = null,
                tint = if (inDock) accentColor else Color(0xFF94A3B8),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (inDock) "В панели" else "В панель",
                color = if (inDock) accentColor else Color(0xFFCBD5E1),
                fontSize = 12.sp
            )
        }
    }
}
