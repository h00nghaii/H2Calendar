package net.h00nghaii.h2calendar.lunar

enum class EventCalendarType(
    val raw: String,
    val displayName: String,
    val shortTag: String
) {
    LUNAR("lunar", "Âm lịch", "ÂL"),
    SOLAR("solar", "Dương lịch", "DL");

    companion object {
        fun fromRaw(raw: String?): EventCalendarType {
            return entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: LUNAR
        }
    }
}
