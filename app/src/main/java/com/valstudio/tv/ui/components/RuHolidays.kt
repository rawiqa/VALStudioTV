package com.valstudio.tv.ui.components

import androidx.compose.ui.graphics.Color
import java.util.Calendar

/** Цвет праздничных дней в календаре и на плашке. */
val HolidayPink = Color(0xFFF472B6)

/** Официальные праздничные дни России (фиксированные даты). Месяц — как в Calendar.MONTH, с нуля. */
object RuHolidays {
    private val list: Map<Pair<Int, Int>, String> = buildMap {
        put(Calendar.JANUARY to 1, "Новый год")
        for (d in 2..6) put(Calendar.JANUARY to d, "Новогодние каникулы")
        put(Calendar.JANUARY to 7, "Рождество Христово")
        put(Calendar.JANUARY to 8, "Новогодние каникулы")
        put(Calendar.FEBRUARY to 23, "День защитника Отечества")
        put(Calendar.MARCH to 8, "Международный женский день")
        put(Calendar.MAY to 1, "Праздник Весны и Труда")
        put(Calendar.MAY to 9, "День Победы")
        put(Calendar.JUNE to 12, "День России")
        put(Calendar.NOVEMBER to 4, "День народного единства")
    }

    fun nameOf(month: Int, day: Int): String? = list[month to day]

    fun isHoliday(month: Int, day: Int): Boolean = list.containsKey(month to day)
}
