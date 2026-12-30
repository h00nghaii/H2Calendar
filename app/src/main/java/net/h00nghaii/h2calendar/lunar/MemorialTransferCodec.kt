package net.h00nghaii.h2calendar.lunar

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

object MemorialTransferCodec {
    const val DEFAULT_FILE_NAME = "H2Calendar-SuKien.json"

    fun toJsonObject(m: MemorialDay): JSONObject {
        val obj = JSONObject()
        obj.put("id", m.id)
        obj.put("title", m.title.trim())
        obj.put("lunarDay", m.safeLunarDay)
        obj.put("lunarMonth", m.safeLunarMonth)
        obj.put("note", m.note.trim())
        obj.put("calendarType", m.effectiveCalendarType.raw)
        obj.put("category", m.category.raw)
        obj.put("recurrence", m.recurrence.raw)
        m.safeYear?.let { obj.put("year", it) }
        if (m.safeWeekdays.isNotEmpty()) {
            obj.put("weekdays", JSONArray(m.safeWeekdays))
        }
        return obj
    }

    fun fromJsonObject(item: JSONObject): MemorialDay? {
        val title = item.optString("title", "").trim()
        if (title.isEmpty()) return null

        val id = item.optString("id", "").trim().ifEmpty { UUID.randomUUID().toString() }
        val calendarType = EventCalendarType.Companion.fromRaw(item.optString("calendarType", "lunar"))
        val category = EventCategory.Companion.fromRaw(item.optString("category", "memorial"))
        val recurrence = EventRecurrence.Companion.fromRaw(item.optString("recurrence", "yearly"))
        val maxDay = if (calendarType == EventCalendarType.SOLAR) 31 else 30
        val lunarDay = item.optInt("lunarDay", 1).coerceIn(1, maxDay)
        val lunarMonth = item.optInt("lunarMonth", 1).coerceIn(1, 12)
        val note = item.optString("note", "").trim()
        val year = if (item.has("year") && !item.isNull("year")) item.optInt("year") else null

        val weekdays = mutableListOf<Int>()
        val weekdaysArray = item.optJSONArray("weekdays")
        if (weekdaysArray != null) {
            for (i in 0 until weekdaysArray.length()) {
                val wd = weekdaysArray.optInt(i, -1)
                if (wd in 1..7) weekdays.add(wd)
            }
        }

        return MemorialDay(
            id = id,
            title = title,
            lunarDay = lunarDay,
            lunarMonth = lunarMonth,
            note = note,
            calendarType = calendarType,
            category = category,
            recurrence = recurrence,
            year = year,
            weekdays = weekdays
        )
    }

    fun exportJsonString(
        memorials: List<MemorialDay>,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val df = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        }
        val array = JSONArray()
        memorials.forEach { array.put(toJsonObject(it)) }

        val root = JSONObject()
        root.put("app", "H2Calendar")
        root.put("version", 2)
        root.put("exportedAt", df.format(Date(nowMillis)))
        root.put("memorials", array)
        return root.toString(2)
    }

    fun decodeMemorials(jsonString: String): List<MemorialDay> {
        val trimmed = jsonString.trim()
        if (trimmed.isEmpty()) throw IllegalArgumentException("Nội dung trống")

        val array = when {
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                if (!root.has("memorials")) throw IllegalArgumentException("Thiếu trường memorials")
                root.getJSONArray("memorials")
            }
            trimmed.startsWith("[") -> JSONArray(trimmed)
            else -> throw IllegalArgumentException("Định dạng JSON không hợp lệ")
        }

        val result = mutableListOf<MemorialDay>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            fromJsonObject(obj)?.let { result.add(it) }
        }
        return result
    }

    fun merge(existing: List<MemorialDay>, imported: List<MemorialDay>): MemorialMergeResult {
        val merged = existing.toMutableList()
        var added = 0
        var updated = 0
        var skipped = 0

        for (item in imported) {
            val cleanTitle = item.title.trim()
            if (cleanTitle.isEmpty()) continue

            val normalized = item.copy(
                title = cleanTitle,
                lunarDay = item.safeLunarDay,
                lunarMonth = item.safeLunarMonth,
                note = item.note.trim(),
                calendarType = item.effectiveCalendarType,
                year = item.safeYear,
                weekdays = item.safeWeekdays
            )

            val matchIndex = merged.indexOfFirst {
                it.id.equals(normalized.id, ignoreCase = true) ||
                    normalizedKey(it) == normalizedKey(normalized)
            }

            if (matchIndex >= 0) {
                val current = merged[matchIndex]
                if (current.note.isBlank() && normalized.note.isNotBlank()) {
                    merged[matchIndex] = current.copy(note = normalized.note)
                    updated++
                } else {
                    skipped++
                }
            } else {
                merged.add(normalized)
                added++
            }
        }
        return MemorialMergeResult(merged, added, updated, skipped)
    }

    private fun normalizedKey(m: MemorialDay): String {
        val title = m.title.trim().lowercase(Locale.ROOT)
        val yearStr = m.safeYear?.toString() ?: ""
        val wdStr = m.safeWeekdays.joinToString(",")
        return "$title|${m.effectiveCalendarType.raw}|${m.category.raw}|${m.recurrence.raw}|${m.safeLunarDay}|${m.safeLunarMonth}|$yearStr|$wdStr"
    }
}
