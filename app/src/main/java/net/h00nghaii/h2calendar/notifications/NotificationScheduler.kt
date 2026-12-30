package net.h00nghaii.h2calendar.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import net.h00nghaii.h2calendar.lunar.LunarDate
import net.h00nghaii.h2calendar.lunar.MemorialDay
import net.h00nghaii.h2calendar.lunar.NotificationPlanner
import net.h00nghaii.h2calendar.lunar.NotificationPreferences
import net.h00nghaii.h2calendar.lunar.ScheduledLunarReminder
import net.h00nghaii.h2calendar.lunar.SolarDate
import net.h00nghaii.h2calendar.ui.LunarStorage
import java.util.Calendar
import java.util.TimeZone

object NotificationScheduler {
    const val CHANNEL_ID = "h2calendar_lunar_reminders"
    private const val PREF_SCHEDULED_IDS = "h2calendar_scheduled_alarm_codes"
    private const val LEGACY_PREF_SCHEDULED_IDS = "hupvoi_scheduled_alarm_codes"
    private const val KEY_CODES = "codes"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Nhắc lịch Âm & Ngày Giỗ",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo offline cho Ngày Giỗ, Mùng 1 và Rằm âm lịch"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun rescheduleAll(
        context: Context,
        memorials: List<MemorialDay> = LunarStorage.loadMemorials(context),
        preferences: NotificationPreferences = LunarStorage.loadNotificationPreferences(context),
        today: SolarDate = SolarDate.today()
    ): List<ScheduledLunarReminder> {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelExistingAlarms(context, alarmManager)

        if (!preferences.isAnyEnabled) return emptyList()

        val timeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        val now = Calendar.getInstance(timeZone)
        val planned = NotificationPlanner.planReminders(
            memorials = memorials,
            preferences = preferences,
            from = today,
            nowHour = now.get(Calendar.HOUR_OF_DAY),
            nowMinute = now.get(Calendar.MINUTE),
            maxCount = 48
        )

        val scheduledCodes = LinkedHashSet<String>()
        planned.forEachIndexed { index, reminder ->
            val fireCal = Calendar.getInstance(timeZone).apply {
                set(Calendar.YEAR, reminder.fireSolarDate.year)
                set(Calendar.MONTH, reminder.fireSolarDate.month - 1)
                set(Calendar.DAY_OF_MONTH, reminder.fireSolarDate.day)
                set(Calendar.HOUR_OF_DAY, reminder.hour)
                set(Calendar.MINUTE, reminder.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (fireCal.timeInMillis > System.currentTimeMillis()) {
                val requestCode = 40000 + index
                scheduledCodes.add(requestCode.toString())
                val intent = Intent(context, LunarReminderReceiver::class.java).apply {
                    putExtra(LunarReminderReceiver.EXTRA_TITLE, reminder.title)
                    putExtra(LunarReminderReceiver.EXTRA_BODY, reminder.body)
                    putExtra(LunarReminderReceiver.EXTRA_DEEP_LINK, reminder.deepLink)
                    putExtra(LunarReminderReceiver.EXTRA_NOTIF_ID, requestCode)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleSafely(alarmManager, fireCal.timeInMillis, pi)
            }
        }

        context.getSharedPreferences(PREF_SCHEDULED_IDS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_CODES, scheduledCodes)
            .apply()

        return planned
    }

    fun sendTestNotification(context: Context, today: SolarDate, todayLunar: LunarDate) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, LunarReminderReceiver::class.java).apply {
            putExtra(LunarReminderReceiver.EXTRA_TITLE, "🌙 H2Calendar")
            putExtra(
                LunarReminderReceiver.EXTRA_BODY,
                "Thông báo hoạt động tốt! Hôm nay là ${todayLunar.dayDisplayName} ${todayLunar.monthDisplayName} (${today.formattedDDMMYYYY})."
            )
            putExtra(LunarReminderReceiver.EXTRA_DEEP_LINK, "h2calendar://today")
            putExtra(LunarReminderReceiver.EXTRA_NOTIF_ID, 99901)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            99901,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleSafely(alarmManager, System.currentTimeMillis() + 2000L, pi)
    }

    private fun cancelExistingAlarms(context: Context, alarmManager: AlarmManager) {
        listOf(PREF_SCHEDULED_IDS, LEGACY_PREF_SCHEDULED_IDS).forEach { prefName ->
            val prefs = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
            val codes = prefs.getStringSet(KEY_CODES, emptySet()).orEmpty()
            for (codeStr in codes) {
                val code = codeStr.toIntOrNull() ?: continue
                val pi = PendingIntent.getBroadcast(
                    context,
                    code,
                    Intent(context, LunarReminderReceiver::class.java),
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pi != null) {
                    alarmManager.cancel(pi)
                    pi.cancel()
                }
            }
            prefs.edit().remove(KEY_CODES).apply()
        }
    }

    private fun scheduleSafely(alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
        try {
            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }
}
