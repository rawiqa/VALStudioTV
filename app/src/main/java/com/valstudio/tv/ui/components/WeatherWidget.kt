package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.valstudio.tv.data.model.WeatherState
import kotlin.math.roundToInt

@Composable
fun WeatherWidget(
    weather: WeatherState,
    modifier: Modifier = Modifier
) {
    val icon = when (weather.weatherCode) {
        0, 1 -> Icons.Rounded.WbSunny
        in 51..67, in 80..82 -> Icons.Rounded.WaterDrop
        in 71..77, 85, 86 -> Icons.Rounded.AcUnit
        in 95..99 -> Icons.Rounded.Thunderstorm
        else -> Icons.Rounded.Cloud
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x660F172A))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = weather.description,
            tint = Color(0xFFF8FAFC),
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            val tempDisplay = weather.temperatureC?.let { "${it.roundToInt()}°C" } ?: "—°C"
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = tempDisplay,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = weather.cityName,
                    color = Color(0xFFE2E8F0),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            val subtitle = if (weather.isOfflineFallback) {
                "${weather.description} · сохранённые данные"
            } else {
                weather.description
            }
            Text(
                text = subtitle,
                color = Color(0xFFCBD5E1),
                fontSize = 13.sp
            )
        }
    }
}
