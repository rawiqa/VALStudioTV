package com.valstudio.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

private val CELL = 22.dp
private val TodayGreen = Color(0xFF22C55E)
private val WeekendRed = Color(0xFFEF4444)
private val WeekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private fun currentDay(): Triple<Int, Int, Int> {
    val c = Calendar.getInstance()
    return Triple(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
}

/** Календарь текущего месяца на чёрной матовой плашке. Клетки квадратные 1:1, сегодняшний день — зелёный. */
@Composable
fun CalendarWidget(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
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
            .tvFocusable(RoundedCornerShape(22.dp), onClick)
            .glass3D(cornerRadius = 22.dp, elevation = 20.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Row {
            WeekDays.forEachIndexed { i, label ->
                Box(modifier = Modifier.size(CELL), contentAlignment = Alignment.Center) {
                    Text(text = label, color = if (i >= 5) WeekendRed.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                }
            }
        }
        for (r in 0 until rows) {
            Row {
                for (c in 0 until 7) {
                    val d = r * 7 + c - offset + 1
                    val isToday = d == day
                    val isHoliday = d in 1..daysInMonth && RuHolidays.isHoliday(month, d)
                    val todayColor = if (isHoliday) HolidayPink else TodayGreen
                    Box(
                        modifier = Modifier
                            .size(CELL)
                            .then(
                                if (isToday) Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(todayColor.copy(alpha = 0.22f))
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (d in 1..daysInMonth) {
                            Text(
                                text = d.toString(),
                                color = if (isToday) todayColor else if (isHoliday) HolidayPink else if (c >= 5) WeekendRed else Color.White,
                                fontSize = 11.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

private val WeekDaysShort = listOf("П", "В", "С", "Ч", "П", "С", "В")

/** Окно с календарём на весь год (12 месяцев). Стрелки влево/вправо листают годы, Назад закрывает. */
@Composable
fun YearCalendarDialog(onDismiss: () -> Unit) {
    val now = remember { currentDay() }
    var year by remember { mutableStateOf(now.first) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val cell = ((screenWidth * 0.94f - 48f - 40f - 96f) / 42f).coerceIn(14f, 26f).dp

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val shape = RoundedCornerShape(28.dp)
        Column(
            modifier = Modifier.navThrottle()
                .fillMaxWidth(0.94f)
                .glass3D(cornerRadius = 28.dp, elevation = 0.dp, tint = 0.9f)
                .focusRequester(focusRequester)
                .onKeyEvent { e ->
                    if (e.type == KeyEventType.KeyDown) {
                        when (e.key) {
                            Key.DirectionLeft -> { year -= 1; true }
                            Key.DirectionRight -> { year += 1; true }
                            else -> false
                        }
                    } else false
                }
                .focusable()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "$year год", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "◀ ▶ — другой год · Назад — закрыть",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            for (row in 0 until 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    for (col in 0 until 6) {
                        val m = row * 6 + col
                        MonthGrid(
                            year = year,
                            month = m,
                            todayDay = if (year == now.first && m == now.second) now.third else null,
                            cell = cell
                        )
                    }
                }
                if (row == 0) Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun MonthGrid(year: Int, month: Int, todayDay: Int?, cell: Dp) {
    val cal = remember(year, month) { Calendar.getInstance().apply { clear(); set(year, month, 1) } }
    val offset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val name = remember(year, month) {
        SimpleDateFormat("LLLL", Locale.forLanguageTag("ru")).format(cal.time).replaceFirstChar { it.uppercase() }
    }
    val rows = (offset + daysInMonth + 6) / 7
    val daySp = (cell.value * 0.56f).sp

    Column(
        modifier = Modifier.width(cell * 7 + 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = name,
            color = if (todayDay != null) TodayGreen else Color.White,
            fontSize = (cell.value * 0.72f).sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row {
            WeekDaysShort.forEachIndexed { i, label ->
                Box(modifier = Modifier.size(cell), contentAlignment = Alignment.Center) {
                    Text(text = label, color = if (i >= 5) WeekendRed.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.55f), fontSize = daySp)
                }
            }
        }
        for (r in 0 until rows) {
            Row {
                for (c in 0 until 7) {
                    val d = r * 7 + c - offset + 1
                    val isToday = todayDay != null && d == todayDay
                    val isHoliday = d in 1..daysInMonth && RuHolidays.isHoliday(month, d)
                    val todayColor = if (isHoliday) HolidayPink else TodayGreen
                    Box(
                        modifier = Modifier
                            .size(cell)
                            .then(
                                if (isToday) Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(todayColor.copy(alpha = 0.22f))
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (d in 1..daysInMonth) {
                            Text(
                                text = d.toString(),
                                color = if (isToday) todayColor else if (isHoliday) HolidayPink else if (c >= 5) WeekendRed else Color.White,
                                fontSize = daySp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}
