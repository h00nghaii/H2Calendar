package net.h00nghaii.h2calendar.lunar

enum class EventRecurrence(
    val raw: String,
    val displayName: String
) {
    ONCE("once", "1 lần"),
    WEEKLY("weekly", "Theo thứ"),
    MONTHLY("monthly", "Hằng tháng"),
    YEARLY("yearly", "Hằng năm");

    companion object {
        fun availableOptions(calendarType: EventCalendarType): List<EventRecurrence> {
            return when (calendarType) {
                EventCalendarType.SOLAR -> listOf(ONCE, WEEKLY, MONTHLY, YEARLY)
                EventCalendarType.LUNAR -> listOf(ONCE, MONTHLY, YEARLY)
            }
        }

        fun fromRaw(raw: String?): EventRecurrence {
            return entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: YEARLY
        }
    }
}
