package net.h00nghaii.h2calendar.lunar

data class CalendarDayItem(
    val solar: SolarDate,
    val lunar: LunarDate,
    val isInDisplayedMonth: Boolean,
    val isToday: Boolean,
    val weekday: Int,
    val holidays: List<Holiday>,
    val canChi: CanChiInfo
) {
    val id: String
        get() = "${solar.year}-${solar.month}-${solar.day}"

    val lunarCellLabel: String
        get() = if (lunar.day != 1) {
            lunar.day.toString()
        } else {
            "${lunar.day}/${lunar.month}${if (lunar.isLeap) "N" else ""}"
        }

    val isFirstLunarDay: Boolean
        get() = lunar.day == 1

    val isFullMoon: Boolean
        get() = lunar.day == 15

    val isSunday: Boolean
        get() = weekday == 7

    companion object {
        fun make(
            solar: SolarDate,
            isInDisplayedMonth: Boolean,
            today: SolarDate
        ): CalendarDayItem {
            val lunar = VietnameseLunarCalendar.solarToLunar(solar.day, solar.month, solar.year)
            return CalendarDayItem(
                solar = solar,
                lunar = lunar,
                isInDisplayedMonth = isInDisplayedMonth,
                isToday = solar == today,
                weekday = solar.weekdayMondayFirst,
                holidays = VietnameseHolidays.holidays(solar, lunar),
                canChi = CanChiCalculator.info(solar, lunar)
            )
        }
    }
}
