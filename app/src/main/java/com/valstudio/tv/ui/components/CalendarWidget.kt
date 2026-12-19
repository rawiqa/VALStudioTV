package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val CELL = 26.dp
private val TodayGreen = Color(0xFF22C55E)
private val WeekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private fun currentDay(): Triple<Int, Int, Int> {
    val c = Calendar.getInstance()
    return Triple(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
}

/** Календарь текущего месяца на чёрной матовой плашке. Клетки квадратные 1:1, сегодняшний день — зелёный. */
@Composable
fun CalendarWidget(modifier: Modifier = Modifier) {
    val today by produceState(initialValue = currentDay()) {
        while (true) {
            delay(60_000L)
            value = currentDay()
        }
    }
    val (year, month, day) = today
    val cal = remember(year, month) { Calendar.getInstance().apply { clear(); set(year, month, 1) } }
    val offset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // понедельник — первый
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val title = remember(year, month) {
        SimpleDateFormat("LLLL yyyy", Locale.forLanguageTag("ru")).format(cal.time)
            .replaceFirstChar { it.uppercase() }
    }
    val rows = (offset + daysInMonth + 6) / 7

    Column(
        modifier = modifier
            .glass(RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))
        Row {
            WeekDays.forEach { label ->
                Box(modifier = Modifier.size(CELL), contentAlignment = Alignment.Center) {
                    Text(text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
            }
        }
        for (r in 0 until rows) {
            Row {
                for (c in 0 until 7) {
                    val d = r * 7 + c - offset + 1
                    val isToday = d == day
                    Box(
                        modifier = Modifier
                            .size(CELL)
                            .then(
                                if (isToday) Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TodayGreen.copy(alpha = 0.22f))
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (d in 1..daysInMonth) {
                            Text(
                                text = d.toString(),
                                color = if (isToday) TodayGreen else Color.White,
                                fontSize = 12.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}
