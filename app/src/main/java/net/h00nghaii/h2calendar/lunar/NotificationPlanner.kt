package net.h00nghaii.h2calendar.lunar

object NotificationPlanner {
    private fun isFutureFireDate(from: SolarDate, pastTimeToday: Boolean, fireDate: SolarDate): Boolean {
        return fireDate > from || (fireDate == from && !pastTimeToday)
    }

    fun planReminders(
        memorials: List<MemorialDay>,
        preferences: NotificationPreferences,
        from: SolarDate,
        nowHour: Int,
        nowMinute: Int,
        maxCount: Int,
        timeZone: Double = VietnameseLunarCalendar.VIETNAM_TIME_ZONE
    ): List<ScheduledLunarReminder> {
        if (!preferences.isAnyEnabled || maxCount <= 0) return emptyList()

        val fromJdn = VietnameseLunarCalendar.julianDayNumber(from.day, from.month, from.year)
        val pastTimeToday = nowHour > preferences.reminderHour ||
            (nowHour == preferences.reminderHour && nowMinute >= preferences.reminderMinute)

        val result = mutableListOf<ScheduledLunarReminder>()

        if (preferences.notifyMemorials && (preferences.memorialDayBefore || preferences.memorialOnDay)) {
            for (memorial in memorials) {
                val occurrences = MemorialCalculator.upcomingOccurrences(memorial, from, 90, timeZone)
                for (occ in occurrences) {
                    val occSolar = occ.solarDate
                    val occJdn = VietnameseLunarCalendar.julianDayNumber(occSolar.day, occSolar.month, occSolar.year)
                    val noteSuffix = if (memorial.note.isEmpty()) "" else " · ${memorial.note}"
                    val dateKey = "${occSolar.year}-${occSolar.month}-${occSolar.day}"
                    val emoji = memorial.emoji

                    if (preferences.memorialDayBefore && memorial.recurrence != EventRecurrence.WEEKLY) {
                        val dayBefore = VietnameseLunarCalendar.dateFromJulianDay(occJdn - 1)
                        if (isFutureFireDate(from, pastTimeToday, dayBefore)) {
                            result.add(
                                ScheduledLunarReminder(
                                    id = "event-${memorial.id}-before-$dateKey",
                                    fireSolarDate = dayBefore,
                                    hour = preferences.reminderHour,
                                    minute = preferences.reminderMinute,
                                    title = "$emoji Ngày mai: ${memorial.title}",
                                    body = "${memorial.fullLunarLabel} (rơi vào ${occSolar.vietnameseWeekdayName}, ${occSolar.formattedDDMMYYYY})$noteSuffix",
                                    deepLink = "h2calendar://memorials"
                                )
                            )
                        }
                    }

                    if (preferences.memorialOnDay && isFutureFireDate(from, pastTimeToday, occSolar)) {
                        result.add(
                            ScheduledLunarReminder(
                                id = "event-${memorial.id}-day-$dateKey",
                                fireSolarDate = occSolar,
                                hour = preferences.reminderHour,
                                minute = preferences.reminderMinute,
                                title = "$emoji Hôm nay: ${memorial.title}",
                                body = "${memorial.fullLunarLabel} · ${occSolar.vietnameseWeekdayName}, ${occSolar.formattedDDMMYYYY}$noteSuffix",
                                deepLink = "h2calendar://memorials"
                            )
                        )
                    }
                }
            }
        }

        if (preferences.notifyMung1Ram) {
            for (offset in 0 until 181) {
                val targetJdn = fromJdn + offset
                val solar = VietnameseLunarCalendar.dateFromJulianDay(targetJdn)
                val lunar = VietnameseLunarCalendar.solarToLunar(solar.day, solar.month, solar.year, timeZone)
                if (lunar.day == 1 || lunar.day == 15) {
                    val isMung1 = lunar.day == 1
                    val emoji = if (isMung1) "🌙" else "🌕"
                    val label = if (isMung1) "Mùng 1 ${lunar.monthDisplayName}" else "Rằm ${lunar.monthDisplayName}"
                    val canChi = CanChiCalculator.dayCanChi(solar.day, solar.month, solar.year)
                    val tag = if (isMung1) "m1" else "ram"

                    if (preferences.mung1RamDayBefore) {
                        val dayBefore = VietnameseLunarCalendar.dateFromJulianDay(targetJdn - 1)
                        if (isFutureFireDate(from, pastTimeToday, dayBefore)) {
                            result.add(
                                ScheduledLunarReminder(
                                    id = "$tag-before-${solar.year}-${solar.month}-${solar.day}",
                                    fireSolarDate = dayBefore,
                                    hour = preferences.reminderHour,
                                    minute = preferences.reminderMinute,
                                    title = "$emoji Ngày mai là $label",
                                    body = "${solar.vietnameseWeekdayName}, ${solar.formattedDDMMYYYY} · Ngày $canChi",
                                    deepLink = "h2calendar://today"
                                )
                            )
                        }
                    }

                    if (isFutureFireDate(from, pastTimeToday, solar)) {
                        result.add(
                            ScheduledLunarReminder(
                                id = "$tag-day-${solar.year}-${solar.month}-${solar.day}",
                                fireSolarDate = solar,
                                hour = preferences.reminderHour,
                                minute = preferences.reminderMinute,
                                title = "$emoji Hôm nay là $label",
                                body = "${solar.vietnameseWeekdayName}, ${solar.formattedDDMMYYYY} · Ngày $canChi",
                                deepLink = "h2calendar://today"
                            )
                        )
                    }
                }
            }
        }

        return result
            .distinctBy { it.id }
            .sortedWith(
                compareBy<ScheduledLunarReminder> { it.fireSolarDate }
                    .thenBy { it.hour }
                    .thenBy { it.minute }
                    .thenBy { it.id }
            )
            .take(maxCount)
    }
}
