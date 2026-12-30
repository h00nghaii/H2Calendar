package net.h00nghaii.h2calendar.lunar

data class NotificationPreferences(
    val notifyMemorials: Boolean = true,
    val memorialDayBefore: Boolean = true,
    val memorialOnDay: Boolean = true,
    val notifyMung1Ram: Boolean = false,
    val mung1RamDayBefore: Boolean = false,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 30
) {
    val formattedTime: String
        get() = String.format("%02d:%02d", reminderHour.coerceIn(0, 23), reminderMinute.coerceIn(0, 59))

    val isAnyEnabled: Boolean
        get() = (notifyMemorials && (memorialDayBefore || memorialOnDay)) || notifyMung1Ram
}
