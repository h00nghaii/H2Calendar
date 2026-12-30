package net.h00nghaii.h2calendar.lunar

import kotlin.math.ceil

object CalendarGridBuilder {
    fun daysInSolarMonth(year: Int, month: Int): Int {
        val start = VietnameseLunarCalendar.julianDayNumber(1, month, year)
        val nextMonth = if (month == 12) 1 else month + 1
        val nextYear = if (month == 12) year + 1 else year
        return VietnameseLunarCalendar.julianDayNumber(1, nextMonth, nextYear) - start
    }

    fun buildMonth(year: Int, month: Int, today: SolarDate): CalendarMonthModel {
        val firstSolar = SolarDate(1, month, year)
        val startJdn = VietnameseLunarCalendar.julianDayNumber(1, month, year)
        val daysInMonth = daysInSolarMonth(year, month)
        val leadingEmpty = firstSolar.weekdayMondayFirst - 1
        val totalCells = ceil((leadingEmpty + daysInMonth) / 7.0).toInt() * 7

        val days = ArrayList<CalendarDayItem>(totalCells)
        for (i in 0 until totalCells) {
            val solar = VietnameseLunarCalendar.dateFromJulianDay(startJdn - leadingEmpty + i)
            val inMonth = solar.month == month && solar.year == year
            days.add(CalendarDayItem.make(solar, inMonth, today))
        }

        val firstLunar = VietnameseLunarCalendar.solarToLunar(1, month, year)
        val lastLunar = VietnameseLunarCalendar.solarToLunar(daysInMonth, month, year)
        return CalendarMonthModel(
            year = year,
            month = month,
            days = days,
            lunarSummary = makeLunarRangeSummary(firstLunar, lastLunar)
        )
    }

    fun buildYear(year: Int, today: SolarDate): List<CalendarMonthModel> {
        return (1..12).map { month -> buildMonth(year, month, today) }
    }

    fun yearCanChiSummary(year: Int): String {
        val midLunar = VietnameseLunarCalendar.solarToLunar(15, 6, year)
        val (_, emoji) = CanChiCalculator.zodiac(midLunar.year)
        return "Năm ${CanChiCalculator.yearCanChi(midLunar.year)} $emoji"
    }

    private fun makeLunarRangeSummary(first: LunarDate, last: LunarDate): String {
        val firstYearName = CanChiCalculator.yearCanChi(first.year)
        val lastYearName = CanChiCalculator.yearCanChi(last.year)
        return when {
            first.month == last.month && first.isLeap == last.isLeap && first.year == last.year ->
                "${first.monthDisplayName} · $firstYearName"
            first.year == last.year ->
                "${first.monthDisplayName} – ${last.monthDisplayName} · $firstYearName"
            else ->
                "${first.monthDisplayName} ($firstYearName) – ${last.monthDisplayName} ($lastYearName)"
        }
    }
}
