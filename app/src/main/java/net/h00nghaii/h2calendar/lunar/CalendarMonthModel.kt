package net.h00nghaii.h2calendar.lunar

data class CalendarMonthModel(
    val year: Int,
    val month: Int,
    val days: List<CalendarDayItem>,
    val lunarSummary: String
) {
    val id: String
        get() = "$year-$month"
}
