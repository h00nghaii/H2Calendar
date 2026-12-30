package net.h00nghaii.h2calendar.lunar

enum class EventCategory(
    val raw: String,
    val displayName: String,
    val emoji: String
) {
    MEMORIAL("memorial", "Ngày giỗ", "🔥"),
    BIRTHDAY("birthday", "Sinh nhật", "🎂"),
    EVENT("event", "Sự kiện", "📌");

    companion object {
        fun fromRaw(raw: String?): EventCategory {
            return entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: MEMORIAL
        }
    }
}
