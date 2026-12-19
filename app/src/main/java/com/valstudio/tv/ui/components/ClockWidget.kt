package com.valstudio.tv.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.valstudio.tv.data.model.ClockFont
import com.valstudio.tv.data.model.ClockPosition
import com.valstudio.tv.data.model.LauncherSettings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockWidget(
    settings: LauncherSettings,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(settings.showSeconds) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val delayMs = if (settings.showSeconds) 1000L else {
                val remainder = nowMillis % 60_000L
                (60_000L - remainder).coerceAtLeast(500L)
            }
            delay(delayMs)
        }
    }

    val ruLocale = remember { Locale("ru", "RU") }
    val timePattern = remember(settings.is24HourFormat, settings.showSeconds) {
        when {
            settings.is24HourFormat && settings.showSeconds -> "HH:mm:ss"
            settings.is24HourFormat -> "HH:mm"
            settings.showSeconds -> "hh:mm:ss a"
            else -> "hh:mm a"
        }
    }
    val timeFormat = remember(timePattern, ruLocale) { SimpleDateFormat(timePattern, ruLocale) }
    val dateFormat = remember(ruLocale) { SimpleDateFormat("EEEE, d MMMM", ruLocale) }

    val now = Date(nowMillis)
    val timeText = timeFormat.format(now)
    val dateText = dateFormat.format(now).replaceFirstChar { it.titlecase(ruLocale) }

    val fontFamily = when (settings.clockFont) {
        ClockFont.OUTFIT -> FontFamily.SansSerif
        ClockFont.SANS -> FontFamily.Default
        ClockFont.SERIF -> FontFamily.Serif
        ClockFont.MONO -> FontFamily.Monospace
    }

    val horizontalAlignment = when (settings.clockPosition) {
        ClockPosition.LEFT -> Alignment.Start
        ClockPosition.RIGHT -> Alignment.End
        ClockPosition.CENTER, ClockPosition.TOP_CENTER -> Alignment.CenterHorizontally
    }

    val baseColor = Color(settings.clockColorHex).copy(alpha = settings.clockOpacity.coerceIn(0.25f, 1f))

    Column(
        modifier = modifier
            .glass3D(cornerRadius = 44.dp, elevation = 28.dp)
            .padding(horizontal = 48.dp, vertical = 20.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        Text(
            text = timeText,
            style = TextStyle(
                color = baseColor,
                fontSize = settings.clockSizeSp.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Light,
                fontFeatureSettings = "tnum",
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.55f),
                    offset = Offset(0f, 6f),
                    blurRadius = 24f
                )
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = dateText,
            style = TextStyle(
                color = baseColor.copy(alpha = (settings.clockOpacity * 0.82f).coerceIn(0.25f, 0.9f)),
                fontSize = (settings.clockSizeSp * 0.24f).coerceIn(16f, 28f).sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.5f),
                    offset = Offset(0f, 2f),
                    blurRadius = 12f
                )
            )
        )
    }
}
