package com.valstudio.tv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Calendar

private data class Left(val days: Long, val hours: Long, val minutes: Long, val seconds: Long)

private fun untilNewYear(now: Calendar): Left {
    val target = Calendar.getInstance().apply {
        timeInMillis = now.timeInMillis
        set(Calendar.YEAR, now.get(Calendar.YEAR) + 1)
        set(Calendar.MONTH, Calendar.JANUARY)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val total = ((target.timeInMillis - now.timeInMillis) / 1000L).coerceAtLeast(0L)
    return Left(total / 86400L, (total % 86400L) / 3600L, (total % 3600L) / 60L, total % 60L)
}

private fun daysWord(n: Long): String {
    val m100 = n % 100
    val m10 = n % 10
    return when {
        m100 in 11..14 -> "дней"
        m10 == 1L -> "день"
        m10 in 2..4 -> "дня"
        else -> "дней"
    }
}

private fun two(n: Long) = n.toString().padStart(2, '0')

/** Плашка «До Нового года осталось» с живым обратным отсчётом и ёлочкой. */
@Composable
fun NewYearCountdown(modifier: Modifier = Modifier) {
    val now by produceState(initialValue = Calendar.getInstance()) {
        while (true) {
            val ms = System.currentTimeMillis()
            value = Calendar.getInstance().apply { timeInMillis = ms }
            delay(1000L - ms % 1000L)
        }
    }
    val greeting = now.get(Calendar.MONTH) == Calendar.JANUARY && now.get(Calendar.DAY_OF_MONTH) <= 10
    val holiday = RuHolidays.nameOf(now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH))
    val left = untilNewYear(now)

    Row(
        modifier = modifier
            .glass3D(elevation = 20.dp)
            .padding(horizontal = 26.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChristmasTree(modifier = Modifier.size(width = 34.dp, height = 42.dp))
        if (holiday != null) {
            Text(
                text = "Сегодня праздник",
                color = Color(0xFFE2E8F0),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = holiday,
                color = HolidayPink,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
        } else if (greeting) {
            Text(
                text = "С Новым годом!",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
        } else {
            Text(
                text = "До Нового года осталось",
                color = Color(0xFFE2E8F0),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${left.days} ${daysWord(left.days)}  ${two(left.hours)}:${two(left.minutes)}:${two(left.seconds)}",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
private fun ChristmasTree(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // ствол
        drawRect(Color(0xFF7A4B26), topLeft = Offset(w * 0.44f, h * 0.86f), size = androidx.compose.ui.geometry.Size(w * 0.12f, h * 0.14f))
        // три яруса хвои
        fun tier(top: Float, bottom: Float, halfW: Float) {
            val p = Path().apply {
                moveTo(w * 0.5f, h * top)
                lineTo(w * (0.5f + halfW), h * bottom)
                lineTo(w * (0.5f - halfW), h * bottom)
                close()
            }
            drawPath(p, Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D)), startY = h * top, endY = h * bottom))
        }
        tier(0.14f, 0.50f, 0.28f)
        tier(0.34f, 0.72f, 0.38f)
        tier(0.54f, 0.90f, 0.48f)
        // гирлянда
        fun ball(x: Float, y: Float, c: Color, r: Float = 0.055f) {
            drawCircle(c, radius = w * r, center = Offset(w * x, h * y))
            drawCircle(Color.White.copy(alpha = 0.7f), radius = w * r * 0.32f, center = Offset(w * (x - r * 0.35f), h * y - w * r * 0.35f))
        }
        ball(0.42f, 0.40f, Color(0xFFEF4444))
        ball(0.58f, 0.58f, Color(0xFFFACC15))
        ball(0.34f, 0.66f, Color(0xFF38BDF8))
        ball(0.52f, 0.80f, Color(0xFFEF4444))
        ball(0.70f, 0.82f, Color(0xFFFACC15))
        ball(0.26f, 0.84f, Color(0xFFA78BFA))
        // звезда
        star(this, Offset(w * 0.5f, h * 0.09f), w * 0.13f, Color(0xFFFDE047))
    }
}

private fun star(scope: DrawScope, c: Offset, r: Float, color: Color) {
    val p = Path()
    for (i in 0 until 10) {
        val ang = Math.PI / 5.0 * i - Math.PI / 2.0
        val rad = if (i % 2 == 0) r else r * 0.45f
        val x = c.x + (Math.cos(ang) * rad).toFloat()
        val y = c.y + (Math.sin(ang) * rad).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    scope.drawPath(p, color)
}
