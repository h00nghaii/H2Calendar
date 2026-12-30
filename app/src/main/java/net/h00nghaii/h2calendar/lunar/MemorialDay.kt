package net.h00nghaii.h2calendar.lunar

import java.util.UUID

data class MemorialDay(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val lunarDay: Int,
    val lunarMonth: Int,
    val note: String = "",
    val calendarType: EventCalendarType = EventCalendarType.LUNAR,
    val category: EventCategory = EventCategory.MEMORIAL,
    val recurrence: EventRecurrence = EventRecurrence.YEARLY,
    val year: Int? = null,
    val weekdays: List<Int> = emptyList()
) {
    val effectiveCalendarType: EventCalendarType
        get() = if (recurrence == EventRecurrence.WEEKLY) EventCalendarType.SOLAR else calendarType

    val isLunar: Boolean
        get() = effectiveCalendarType == EventCalendarType.LUNAR

    val isSolar: Boolean
        get() = effectiveCalendarType == EventCalendarType.SOLAR

    val safeLunarDay: Int
        get() = lunarDay.coerceIn(1, if (effectiveCalendarType == EventCalendarType.SOLAR) 31 else 30)

    val safeLunarMonth: Int
        get() = lunarMonth.coerceIn(1, 12)

    val safeYear: Int?
        get() = if (recurrence == EventRecurrence.ONCE) year else null

    val safeWeekdays: List<Int>
        get() {
            if (recurrence != EventRecurrence.WEEKLY) return emptyList()
            val cleaned = weekdays.filter { it in 1..7 }.distinct().sorted()
            return cleaned.ifEmpty { listOf(1) }
        }

    val emoji: String
        get() = category.emoji

    val weekdaysShortLabel: String
        get() {
            val days = safeWeekdays
            return when {
                days == listOf(1, 2, 3, 4, 5, 6, 7) -> "Hằng ngày"
                days == listOf(1, 2, 3, 4, 5) -> "T2–T6"
                days == listOf(6, 7) -> "Cuối tuần"
                else -> days.joinToString(", ") { shortWeekdayName(it) }
            }
        }

    val badgeTopText: String
        get() = when (recurrence) {
            EventRecurrence.WEEKLY -> {
                val days = safeWeekdays
                when (days.size) {
                    7 -> "Ngày"
                    1 -> shortWeekdayName(days[0])
                    2 -> "${shortWeekdayName(days[0])},${shortWeekdayName(days[1])}"
                    else -> "${days.size} thứ"
                }
            }
            EventRecurrence.MONTHLY -> "Ng.$safeLunarDay"
            EventRecurrence.YEARLY, EventRecurrence.ONCE -> "$safeLunarDay/$safeLunarMonth"
        }

    val badgeBottomText: String
        get() = when (recurrence) {
            EventRecurrence.WEEKLY -> "TUẦN"
            EventRecurrence.MONTHLY -> "THG ${effectiveCalendarType.shortTag}"
            EventRecurrence.YEARLY -> effectiveCalendarType.shortTag
            EventRecurrence.ONCE -> safeYear?.toString() ?: effectiveCalendarType.shortTag
        }

    val shortLunarLabel: String
        get() = when (recurrence) {
            EventRecurrence.WEEKLY -> "Mỗi $weekdaysShortLabel"
            EventRecurrence.MONTHLY -> "Ngày $safeLunarDay hằng tháng ${effectiveCalendarType.shortTag}"
            EventRecurrence.YEARLY -> "$safeLunarDay/$safeLunarMonth ${effectiveCalendarType.shortTag}"
            EventRecurrence.ONCE -> {
                val y = safeYear
                if (y == null) {
                    "$safeLunarDay/$safeLunarMonth ${effectiveCalendarType.shortTag}"
                } else {
                    "$safeLunarDay/$safeLunarMonth/$y ${effectiveCalendarType.shortTag}"
                }
            }
        }

    val fullLunarLabel: String
        get() = when (recurrence) {
            EventRecurrence.WEEKLY -> "Lặp hằng tuần: $weekdaysShortLabel"
            EventRecurrence.MONTHLY -> {
                if (!isLunar) {
                    "Ngày $safeLunarDay hằng tháng (Dương lịch)"
                } else {
                    val dayStr = lunarDayLabel(safeLunarDay)
                    "$dayStr hằng tháng (Âm lịch)"
                }
            }
            EventRecurrence.YEARLY -> {
                if (!isLunar) {
                    String.format("Ngày %02d/%02d hằng năm (Dương lịch)", safeLunarDay, safeLunarMonth)
                } else {
                    "${lunarDayLabel(safeLunarDay)} ${lunarMonthName(safeLunarMonth)}"
                }
            }
            EventRecurrence.ONCE -> {
                if (!isLunar) {
                    val y = safeYear
                    if (y != null) {
                        String.format("%02d/%02d/%04d (Dương lịch · 1 lần)", safeLunarDay, safeLunarMonth, y)
                    } else {
                        String.format("%02d/%02d (Dương lịch · 1 lần)", safeLunarDay, safeLunarMonth)
                    }
                } else {
                    val dayStr = lunarDayLabel(safeLunarDay)
                    val monthStr = lunarMonthName(safeLunarMonth)
                    val y = safeYear
                    if (y == null) {
                        "$dayStr $monthStr ÂL (1 lần)"
                    } else {
                        "$dayStr $monthStr, năm $y ÂL (1 lần)"
                    }
                }
            }
        }

    private fun lunarDayLabel(day: Int): String = when {
        day <= 10 -> "Mùng $day"
        day == 15 -> "Rằm (15)"
        else -> "Ngày $day"
    }

    companion object {
        private fun lunarMonthName(month: Int): String = when (month) {
            1 -> "Tháng Giêng"
            12 -> "Tháng Chạp"
            else -> "Tháng $month"
        }

        fun shortWeekdayName(weekday: Int): String = when (weekday) {
            1 -> "T2"
            2 -> "T3"
            3 -> "T4"
            4 -> "T5"
            5 -> "T6"
            6 -> "T7"
            else -> "CN"
        }
    }
}
