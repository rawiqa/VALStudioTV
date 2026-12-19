package com.valstudio.tv.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.valstudio.tv.data.model.AppInfo
import kotlinx.coroutines.delay

private val TileShape = RoundedCornerShape(22.dp)
private val IconShape = RoundedCornerShape(16.dp)

@Composable
fun AppDock(
    dockApps: List<AppInfo>,
    iconSizeDp: Float,
    dockOpacity: Float,
    accentColor: Color,
    movingPackage: String?,
    firstTileFocus: FocusRequester,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onMoveStep: (Int) -> Unit,
    onMoveDone: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onOpenTvSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .widthIn(max = 780.dp)
            .glassCapsule()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockApps.forEachIndexed { index, app ->
            androidx.compose.runtime.key(app.packageName) {
                DockTile(
                    label = app.label,
                    accentColor = accentColor,
                    moving = movingPackage == app.packageName,
                    index = index,
                    externalRequester = if (index == 0) firstTileFocus else null,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onLongPressApp(app) },
                    onMoveStep = onMoveStep,
                    onMoveDone = onMoveDone
                ) {
                    AppIcon(app = app, size = iconSizeDp.dp)
                }
            }
        }

        DockUtilityItem(
            label = "Приложения",
            icon = Icons.Rounded.Apps,
            colors = listOf(Color(0xFF5AB8FF), Color(0xFF6A4DFF)),
            iconSize = iconSizeDp.dp,
            accentColor = accentColor,
            onClick = onOpenAllApps
        )
        DockUtilityItem(
            label = "Настройки",
            icon = Icons.Rounded.Settings,
            colors = listOf(Color(0xFFFFC14D), Color(0xFFFF4F7B)),
            iconSize = iconSizeDp.dp,
            accentColor = accentColor,
            onClick = onOpenLauncherSettings
        )
        DockUtilityItem(
            label = "Настройки ТВ",
            icon = Icons.Rounded.Tv,
            colors = listOf(Color(0xFF3DE0A8), Color(0xFF0A8DEB)),
            iconSize = iconSizeDp.dp,
            accentColor = accentColor,
            onClick = onOpenTvSettings
        )
    }
}

/**
 * Плитка панели. Удержание OK (D-pad center) вызывает onLongClick; в режиме перемещения
 * стрелки влево/вправо двигают приложение, OK завершает.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockTile(
    label: String,
    accentColor: Color,
    moving: Boolean = false,
    index: Int = 0,
    externalRequester: FocusRequester? = null,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onMoveStep: (Int) -> Unit = {},
    onMoveDone: () -> Unit = {},
    content: @Composable () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    var longFired by remember { mutableStateOf(false) }
    var downInMove by remember { mutableStateOf(false) }
    val ownRequester = remember { FocusRequester() }
    val focusRequester = externalRequester ?: ownRequester
    LaunchedEffect(moving) {
        if (moving) runCatching { focusRequester.requestFocus() }
    }

    // при перемещении прокручиваем панель за приложением, чтобы оно всегда оставалось на экране
    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(moving, index) {
        if (moving) {
            delay(60)
            runCatching { bringIntoView.bringIntoView() }
        }
    }

    val highlighted = focused || moving
    val scale by animateFloatAsState(
        targetValue = if (highlighted) 1.14f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "tileScale"
    )
    val fill by animateFloatAsState(if (highlighted) 0.26f else 0f, label = "tileFill")
    val labelAlpha by animateFloatAsState(if (highlighted) 1f else 0f, label = "tileLabel")

    Column(
        modifier = Modifier
            .bringIntoViewRequester(bringIntoView)
            .scale(scale)
            .clip(TileShape)
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { e ->
                val k = e.key
                val isCenter = k == Key.DirectionCenter || k == Key.Enter || k == Key.NumPadEnter
                if (moving) {
                    when {
                        e.type == KeyEventType.KeyDown && k == Key.DirectionLeft -> { onMoveStep(-1); true }
                        e.type == KeyEventType.KeyDown && k == Key.DirectionRight -> { onMoveStep(1); true }
                        e.type == KeyEventType.KeyDown && isCenter -> { downInMove = true; true }
                        e.type == KeyEventType.KeyUp && isCenter -> {
                            if (downInMove) { downInMove = false; onMoveDone() }
                            true
                        }
                        else -> false
                    }
                } else if (isCenter && onLongClick != null) {
                    if (e.type == KeyEventType.KeyDown) {
                        val repeat = e.nativeKeyEvent.repeatCount
                        if (repeat == 0) longFired = false
                        if (repeat > 0 && !longFired) {
                            longFired = true
                            onLongClick()
                        }
                    } else if (e.type == KeyEventType.KeyUp) {
                        if (!longFired) onClick()
                        longFired = false
                    }
                    true
                } else false
            }
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .background(Color.White.copy(alpha = fill))
            .then(
                if (highlighted) Modifier.border(
                    if (moving) 3.dp else 2.dp,
                    if (moving) Brush.verticalGradient(listOf(accentColor, accentColor))
                    else Brush.verticalGradient(listOf(Color.White, Color.White.copy(alpha = 0.45f))),
                    TileShape
                ) else Modifier
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (moving) "◀  ▶" else label,
            color = if (moving) accentColor else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alpha(labelAlpha)
        )
    }
}

@Composable
private fun DockUtilityItem(
    label: String,
    icon: ImageVector,
    colors: List<Color>,
    iconSize: Dp,
    accentColor: Color,
    onClick: () -> Unit
) {
    DockTile(label = label, accentColor = accentColor, onClick = onClick) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(IconShape)
                .background(Brush.linearGradient(colors)),
            contentAlignment = Alignment.Center
        ) {
            // глянцевый блик сверху
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0f), Color.Black.copy(alpha = 0.12f))
                        )
                    )
            )
            // мягкая тень глифа
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black.copy(alpha = 0.28f),
                modifier = Modifier.size(iconSize * 0.6f).offset(y = 2.dp)
            )
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(iconSize * 0.6f)
            )
        }
    }
}
