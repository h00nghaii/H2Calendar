package net.h00nghaii.h2calendar.lunar

data class MemorialOccurrence(
    val memorial: MemorialDay,
    val lunarYear: Int,
    val effectiveLunarDay: Int,
    val isAdjustedForShortMonth: Boolean,
    val solarDate: SolarDate,
    val daysRemaining: Int
) {
    val id: String
        get() = "${memorial.id}-${solarDate.year}-${solarDate.month}-${solarDate.day}"
}
