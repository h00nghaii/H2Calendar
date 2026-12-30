package net.h00nghaii.h2calendar.ui

import android.content.Context
import net.h00nghaii.h2calendar.lunar.MemorialDay
import net.h00nghaii.h2calendar.lunar.MemorialTransferCodec
import net.h00nghaii.h2calendar.lunar.NotificationPreferences
import net.h00nghaii.h2calendar.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

object LunarStorage {
    private const val PREF_NAME = "h2calendar_prefs"
    private const val LEGACY_PREF_NAME = "hupvoi_amlich_prefs"
    private const val KEY_MEMORIALS = "memorials_json"
    private const val KEY_NOTIFICATION_PREFS = "notification_prefs_json"
    private const val KEY_THEME_MODE = "theme_mode"

    fun loadMemorials(context: Context): List<MemorialDay> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_MEMORIALS, null)
            ?: context.getSharedPreferences(LEGACY_PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_MEMORIALS, null)
            ?: return emptyList()

        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    MemorialTransferCodec.fromJsonObject(array.getJSONObject(i))?.let { add(it) }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveMemorials(context: Context, memorials: List<MemorialDay>) {
        val array = JSONArray()
        memorials.forEach { array.put(MemorialTransferCodec.toJsonObject(it)) }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MEMORIALS, array.toString())
            .apply()
    }

    fun loadNotificationPreferences(context: Context): NotificationPreferences {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NOTIFICATION_PREFS, null)
            ?: context.getSharedPreferences(LEGACY_PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_NOTIFICATION_PREFS, null)
            ?: return NotificationPreferences()

        return try {
            val obj = JSONObject(raw)
            NotificationPreferences(
                notifyMemorials = obj.optBoolean("notifyMemorials", true),
                memorialDayBefore = obj.optBoolean("memorialDayBefore", true),
                memorialOnDay = obj.optBoolean("memorialOnDay", true),
                notifyMung1Ram = obj.optBoolean("notifyMung1Ram", false),
                mung1RamDayBefore = obj.optBoolean("mung1RamDayBefore", false),
                reminderHour = obj.optInt("reminderHour", 7),
                reminderMinute = obj.optInt("reminderMinute", 30)
            )
        } catch (_: Exception) {
            NotificationPreferences()
        }
    }

    fun saveNotificationPreferences(context: Context, prefs: NotificationPreferences) {
        val obj = JSONObject().apply {
            put("notifyMemorials", prefs.notifyMemorials)
            put("memorialDayBefore", prefs.memorialDayBefore)
            put("memorialOnDay", prefs.memorialOnDay)
            put("notifyMung1Ram", prefs.notifyMung1Ram)
            put("mung1RamDayBefore", prefs.mung1RamDayBefore)
            put("reminderHour", prefs.reminderHour)
            put("reminderMinute", prefs.reminderMinute)
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NOTIFICATION_PREFS, obj.toString())
            .apply()
    }

    fun loadThemeMode(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_THEME_MODE, null)
            ?: context.getSharedPreferences(LEGACY_PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_THEME_MODE, null)
            ?: return ThemeMode.SYSTEM

        return try {
            ThemeMode.valueOf(raw)
        } catch (_: Exception) {
            ThemeMode.SYSTEM
        }
    }

    fun saveThemeMode(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, mode.name)
            .apply()
    }
}
