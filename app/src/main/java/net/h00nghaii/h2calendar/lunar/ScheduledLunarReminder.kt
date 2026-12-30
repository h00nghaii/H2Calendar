package net.h00nghaii.h2calendar.lunar

data class ScheduledLunarReminder(
    val id: String,
    val fireSolarDate: SolarDate,
    val hour: Int,
    val minute: Int,
    val title: String,
    val body: String,
    val deepLink: String
)
