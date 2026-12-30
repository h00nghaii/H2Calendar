package net.h00nghaii.h2calendar.lunar

import java.util.Locale
import kotlin.math.min

object MemorialCalculator {
    fun occurrence(
        memorial: MemorialDay,
        lunarYear: Int,
        today: SolarDate,
        timeZone: Double = VietnameseLunarCalendar.VIETNAM_TIME_ZONE
    ): MemorialOccurrence {
        var monthDays = VietnameseLunarCalendar.daysInLunarMonth(memorial.safeLunarMonth, lunarYear, false, timeZone)
        if (monthDays <= 0) monthDays = 29
        val effectiveDay = min(memorial.safeLunarDay, monthDays)
        val adjusted = memorial.safeLunarDay > monthDays
        val solar = VietnameseLunarCalendar.lunarToSolar(effectiveDay, memorial.safeLunarMonth, lunarYear, false, timeZone)
        val daysRemaining = VietnameseLunarCalendar.julianDayNumber(solar.day, solar.month, solar.year) -
            VietnameseLunarCalendar.julianDayNumber(today.day, today.month, today.year)
        return MemorialOccurrence(
            memorial = memorial,
            lunarYear = lunarYear,
            effectiveLunarDay = effectiveDay,
            isAdjustedForShortMonth = adjusted,
            solarDate = solar,
            daysRemaining = daysRemaining
        )
    }

    fun solarOccurrence(
        event: MemorialDay,
        solarYear: Int,
        solarMonth: Int,
        today: SolarDate,
        timeZone: Double = VietnameseLunarCalendar.VIETNAM_TIME_ZONE
    ): MemorialOccurrence {
        val monthDays = CalendarGridBuilder.daysInSolarMonth(solarYear, solarMonth)
        val effectiveDay = min(event.safeLunarDay, monthDays)
        val adjusted = event.safeLunarDay > monthDays
        val solar = SolarDate(effectiveDay, solarMonth, solarYear)
        val lunar = VietnameseLunarCalendar.solarToLunar(solar.day, solar.month, solar.year, timeZone)
        val daysRemaining = VietnameseLunarCalendar.julianDayNumber(solar.day, solar.month, solar.year) -
            VietnameseLunarCalendar.julianDayNumber(today.day, today.month, today.year)
        return MemorialOccurrence(
            memorial = event,
            lunarYear = lunar.year,
            effectiveLunarDay = lunar.day,
            isAdjustedForShortMonth = adjusted,
            solarDate = solar,
            daysRemaining = daysRemaining
        )
    }

    fun nextOccurrence(
        memorial: MemorialDay,
        from: SolarDate,
        timeZone: Double = VietnameseLunarCalendar.VIETNAM_TIME_ZONE
    ): MemorialOccurrence {
        val fromJdn = VietnameseLunarCalendar.julianDayNumber(from.day, from.month, from.year)
        return when (memorial.recurrence) {
            EventRecurrence.WEEKLY -> {
                val weekdays = memorial.safeWeekdays
                for (offset in 0 until 8) {
                    val candidate = VietnameseLunarCalendar.dateFromJulianDay(fromJdn + offset)
                    if (candidate.weekdayMondayFirst in weekdays) {
                        val lunar = VietnameseLunarCalendar.solarToLunar(candidate.day, candidate.month, candidate.year, timeZone)
                        return MemorialOccurrence(memorial, lunar.year, lunar.day, false, candidate, offset)
                    }
                }
                val lunar = VietnameseLunarCalendar.solarToLunar(from.day, from.month, from.year, timeZone)
                MemorialOccurrence(memorial, lunar.year, lunar.day, false, from, 0)
            }
            EventRecurrence.ONCE -> {
                if (memorial.isSolar) {
                    solarOccurrence(memorial, memorial.safeYear ?: from.year, memorial.safeLunarMonth, from, timeZone)
                } else {
                    val fromLunar = VietnameseLunarCalendar.solarToLunar(from.day, from.month, from.year, timeZone)
                    occurrence(memorial, memorial.safeYear ?: fromLunar.year, from, timeZone)
                }
            }
            EventRecurrence.MONTHLY -> {
                if (memorial.isSolar) {
                    val thisMonth = solarOccurrence(memorial, from.year, from.month, from, timeZone)
                    if (thisMonth.daysRemaining >= 0) {
                        thisMonth
                    } else {
                        val nextYear = if (from.month == 12) from.year + 1 else from.year
                        val nextMonth = if (from.month == 12) 1 else from.month + 1
                        solarOccurrence(memorial, nextYear, nextMonth, from, timeZone)
                    }
                } else {
                    for (offset in 0 until 63) {
                        val candidate = VietnameseLunarCalendar.dateFromJulianDay(fromJdn + offset)
                        val lunar = VietnameseLunarCalendar.solarToLunar(candidate.day, candidate.month, candidate.year, timeZone)
                        if (!lunar.isLeap && lunar.day == min(memorial.safeLunarDay, lunar.monthLength)) {
                            return MemorialOccurrence(
                                memorial = memorial,
                                lunarYear = lunar.year,
                                effectiveLunarDay = lunar.day,
                                isAdjustedForShortMonth = memorial.safeLunarDay > lunar.monthLength,
                                solarDate = candidate,
                                daysRemaining = offset
                            )
                        }
                    }
                    val lunar = VietnameseLunarCalendar.solarToLunar(from.day, from.month, from.year, timeZone)
                    MemorialOccurrence(memorial, lunar.year, lunar.day, false, from, 0)
                }
            }
            EventRecurrence.YEARLY -> {
                if (memorial.isSolar) {
                    val thisYear = solarOccurrence(memorial, from.year, memorial.safeLunarMonth, from, timeZone)
                    if (thisYear.daysRemaining >= 0) thisYear else solarOccurrence(memorial, from.year + 1, memorial.safeLunarMonth, from, timeZone)
                } else {
                    val fromLunar = VietnameseLunarCalendar.solarToLunar(from.day, from.month, from.year, timeZone)
                    val thisYear = occurrence(memorial, fromLunar.year, from, timeZone)
                    if (thisYear.daysRemaining >= 0) thisYear else occurrence(memorial, fromLunar.year + 1, from, timeZone)
                }
            }
        }
    }

    fun upcomingOccurrences(
        memorial: MemorialDay,
        from: SolarDate,
        horizonDays: Int = 90,
        timeZone: Double = VietnameseLunarCalendar.VIETNAM_TIME_ZONE
    ): List<MemorialOccurrence> {
        val fromJdn = VietnameseLunarCalendar.julianDayNumber(from.day, from.month, from.year)
        return when (memorial.recurrence) {
            EventRecurrence.WEEKLY -> {
                val limit = min(horizonDays, 28)
                val weekdays = memorial.safeWeekdays
                val result = mutableListOf<MemorialOccurrence>()
                for (offset in 0..limit) {
                    val candidate = VietnameseLunarCalendar.dateFromJulianDay(fromJdn + offset)
                    if (candidate.weekdayMondayFirst in weekdays) {
                        val lunar = VietnameseLunarCalendar.solarToLunar(candidate.day, candidate.month, candidate.year, timeZone)
                        result.add(MemorialOccurrence(memorial, lunar.year, lunar.day, false, candidate, offset))
                    }
                }
                result
            }
            EventRecurrence.ONCE -> {
                val next = nextOccurrence(memorial, from, timeZone)
                if (next.daysRemaining >= 0) listOf(next) else emptyList()
            }
            EventRecurrence.MONTHLY -> {
                val result = mutableListOf<MemorialOccurrence>()
                var cursor = from
                repeat(3) {
                    val next = nextOccurrence(memorial, cursor, timeZone)
                    if (next.daysRemaining >= 0) {
                        val nextJdn = VietnameseLunarCalendar.julianDayNumber(next.solarDate.day, next.solarDate.month, next.solarDate.year)
                        result.add(next.copy(daysRemaining = nextJdn - fromJdn))
                        cursor = VietnameseLunarCalendar.dateFromJulianDay(nextJdn + 1)
                    }
                }
                result
            }
            EventRecurrence.YEARLY -> {
                val first = nextOccurrence(memorial, from, timeZone)
                val second = if (memorial.isSolar) {
                    solarOccurrence(memorial, first.solarDate.year + 1, memorial.safeLunarMonth, from, timeZone)
                } else {
                    occurrence(memorial, first.lunarYear + 1, from, timeZone)
                }
                listOf(first, second)
            }
        }
    }

    fun matches(memorial: MemorialDay, solar: SolarDate, lunar: LunarDate): Boolean {
        return when (memorial.recurrence) {
            EventRecurrence.WEEKLY -> memorial.safeWeekdays.contains(solar.weekdayMondayFirst)
            EventRecurrence.ONCE -> {
                if (memorial.isSolar) {
                    val targetYear = memorial.safeYear ?: solar.year
                    solar.year == targetYear &&
                        solar.month == memorial.safeLunarMonth &&
                        solar.day == min(memorial.safeLunarDay, CalendarGridBuilder.daysInSolarMonth(solar.year, solar.month))
                } else {
                    !lunar.isLeap &&
                        lunar.month == memorial.safeLunarMonth &&
                        (memorial.safeYear == null || lunar.year == memorial.safeYear) &&
                        lunar.day == min(memorial.safeLunarDay, lunar.monthLength)
                }
            }
            EventRecurrence.MONTHLY -> {
                if (memorial.isSolar) {
                    solar.day == min(memorial.safeLunarDay, CalendarGridBuilder.daysInSolarMonth(solar.year, solar.month))
                } else {
                    !lunar.isLeap && lunar.day == min(memorial.safeLunarDay, lunar.monthLength)
                }
            }
            EventRecurrence.YEARLY -> {
                if (memorial.isSolar) {
                    solar.month == memorial.safeLunarMonth &&
                        solar.day == min(memorial.safeLunarDay, CalendarGridBuilder.daysInSolarMonth(solar.year, solar.month))
                } else {
                    !lunar.isLeap &&
                        memorial.safeLunarMonth == lunar.month &&
                        (memorial.safeLunarDay == lunar.day ||
                            (memorial.safeLunarDay == 30 && lunar.monthLength == 29 && lunar.day == 29))
                }
            }
        }
    }

    fun matches(memorial: MemorialDay, lunar: LunarDate): Boolean {
        if (!memorial.isLunar) return false
        val solar = VietnameseLunarCalendar.lunarToSolar(lunar.day, lunar.month, lunar.year, lunar.isLeap)
        return matches(memorial, solar, lunar)
    }

    fun sortedUpcoming(
        memorials: List<MemorialDay>,
        from: SolarDate,
        timeZone: Double = VietnameseLunarCalendar.VIETNAM_TIME_ZONE
    ): List<MemorialOccurrence> {
        return memorials
            .map { nextOccurrence(it, from, timeZone) }
            .sortedWith { a, b ->
                val aUpcoming = a.daysRemaining >= 0
                val bUpcoming = b.daysRemaining >= 0
                if (aUpcoming != bUpcoming) {
                    return@sortedWith if (aUpcoming) -1 else 1
                }
                val cmp = if (aUpcoming) {
                    a.daysRemaining.compareTo(b.daysRemaining)
                } else {
                    b.daysRemaining.compareTo(a.daysRemaining)
                }
                if (cmp != 0) cmp
                else a.memorial.title.lowercase(Locale.ROOT).compareTo(b.memorial.title.lowercase(Locale.ROOT))
            }
    }

    fun occurrences(
        memorials: List<MemorialDay>,
        lunarYear: Int,
        today: SolarDate,
        timeZone: Double = VietnameseLunarCalendar.VIETNAM_TIME_ZONE
    ): List<MemorialOccurrence> {
        return memorials
            .filter { it.isLunar && it.recurrence == EventRecurrence.YEARLY }
            .map { occurrence(it, lunarYear, today, timeZone) }
            .sortedWith(
                compareBy<MemorialOccurrence> { it.solarDate }
                    .thenBy { it.memorial.title.lowercase(Locale.ROOT) }
            )
    }

    fun inMonth(
        memorials: List<MemorialDay>,
        monthModel: CalendarMonthModel,
        today: SolarDate
    ): List<MemorialOccurrence> {
        if (memorials.isEmpty()) return emptyList()
        val todayJdn = VietnameseLunarCalendar.julianDayNumber(today.day, today.month, today.year)
        val result = mutableListOf<MemorialOccurrence>()
        val seenWeeklyIds = HashSet<String>()

        for (dayItem in monthModel.days) {
            if (!dayItem.isInDisplayedMonth) continue
            for (memorial in memorials) {
                if (!matches(memorial, dayItem.solar, dayItem.lunar)) continue
                val daysRemaining = VietnameseLunarCalendar.julianDayNumber(dayItem.solar.day, dayItem.solar.month, dayItem.solar.year) - todayJdn
                if (memorial.recurrence == EventRecurrence.WEEKLY) {
                    val hasUpcomingInMonth = monthModel.days.any {
                        it.isInDisplayedMonth && it.solar >= today && matches(memorial, it.solar, it.lunar)
                    }
                    if (daysRemaining < 0 && hasUpcomingInMonth) continue
                    if (!seenWeeklyIds.add(memorial.id)) continue
                }
                val isAdjusted = if (!memorial.isSolar) {
                    memorial.safeLunarDay > dayItem.lunar.monthLength
                } else {
                    memorial.safeLunarDay > CalendarGridBuilder.daysInSolarMonth(dayItem.solar.year, dayItem.solar.month)
                }
                result.add(
                    MemorialOccurrence(
                        memorial = memorial,
                        lunarYear = dayItem.lunar.year,
                        effectiveLunarDay = dayItem.lunar.day,
                        isAdjustedForShortMonth = isAdjusted,
                        solarDate = dayItem.solar,
                        daysRemaining = daysRemaining
                    )
                )
            }
        }
        return result.sortedWith(
            compareBy<MemorialOccurrence> { it.solarDate }
                .thenBy { it.memorial.title.lowercase(Locale.ROOT) }
        )
    }
}
