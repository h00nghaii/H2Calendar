package net.h00nghaii.h2calendar.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import net.h00nghaii.h2calendar.lunar.CalendarDayItem
import net.h00nghaii.h2calendar.lunar.CalendarGridBuilder
import net.h00nghaii.h2calendar.lunar.CalendarMonthModel
import net.h00nghaii.h2calendar.lunar.LunarDate
import net.h00nghaii.h2calendar.lunar.MemorialCalculator
import net.h00nghaii.h2calendar.lunar.MemorialDay
import net.h00nghaii.h2calendar.lunar.NotificationPreferences
import net.h00nghaii.h2calendar.lunar.ScheduledLunarReminder
import net.h00nghaii.h2calendar.lunar.SolarDate
import net.h00nghaii.h2calendar.lunar.VietnameseLunarCalendar
import net.h00nghaii.h2calendar.notifications.NotificationScheduler
import net.h00nghaii.h2calendar.ui.theme.ThemeMode
import net.h00nghaii.h2calendar.widget.LunarWidgetUpdater

enum class AppTab(val label: String) {
    MONTH("Lịch Tháng"),
    YEAR("Cả Năm"),
    MEMORIALS("Sự Kiện"),
    CONVERTER("Đổi Ngày")
}

class AppState(val context: Context) {
    private val monthCache = HashMap<String, CalendarMonthModel>()
    val yearCache = HashMap<String, List<CalendarMonthModel>>()

    var selectedTab by mutableStateOf(AppTab.MONTH)
    var today by mutableStateOf(SolarDate.today())
        private set
    var displayedYear by mutableIntStateOf(today.year)
        private set
    var displayedMonth by mutableIntStateOf(today.month)
        private set
    var selectedDay by mutableStateOf(CalendarDayItem.make(today, isInDisplayedMonth = true, today = today))
    var memorials by mutableStateOf(LunarStorage.loadMemorials(context))
    var notificationPreferences by mutableStateOf(LunarStorage.loadNotificationPreferences(context))
    var themeMode by mutableStateOf(LunarStorage.loadThemeMode(context))
    var scheduledReminders by mutableStateOf<List<ScheduledLunarReminder>>(emptyList())
    var toastMessage by mutableStateOf<String?>(null)

    fun showToast(msg: String) {
        toastMessage = msg
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun updateThemeMode(mode: ThemeMode) {
        themeMode = mode
        LunarStorage.saveThemeMode(context, mode)
    }

    fun cycleThemeMode() {
        val nextMode = when (themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
        updateThemeMode(nextMode)
        showToast("Đã chọn: ${nextMode.label}")
    }

    init {
        rescheduleNotifications()
    }

    val todayLunar: LunarDate
        get() = VietnameseLunarCalendar.solarToLunar(today.day, today.month, today.year)

    fun displayedMonthModel(): CalendarMonthModel {
        val key = "$displayedYear-$displayedMonth-${today.formattedDDMMYYYY}"
        return monthCache.getOrPut(key) {
            CalendarGridBuilder.buildMonth(displayedYear, displayedMonth, today)
        }
    }

    fun selectDay(item: CalendarDayItem) {
        selectedDay = CalendarDayItem.make(item.solar, isInDisplayedMonth = true, today = today)
        if (!item.isInDisplayedMonth) {
            displayedYear = item.solar.year
            displayedMonth = item.solar.month
        }
    }

    fun nextMonth() {
        if (displayedMonth != 12) {
            displayedMonth += 1
        } else {
            displayedMonth = 1
            displayedYear = (displayedYear + 1).coerceAtMost(2100)
        }
    }

    fun previousMonth() {
        if (displayedMonth != 1) {
            displayedMonth -= 1
        } else {
            displayedMonth = 12
            displayedYear = (displayedYear - 1).coerceAtLeast(1900)
        }
    }

    fun goToToday() {
        val currentToday = SolarDate.today()
        if (currentToday != today) {
            today = currentToday
            monthCache.clear()
            yearCache.clear()
        }
        displayedYear = currentToday.year
        displayedMonth = currentToday.month
        selectedDay = CalendarDayItem.make(currentToday, isInDisplayedMonth = true, today = currentToday)
    }

    fun jumpToMonth(year: Int, month: Int, focusSolar: SolarDate? = null) {
        displayedYear = year.coerceIn(1900, 2100)
        displayedMonth = month.coerceIn(1, 12)
        val target = focusSolar ?: if (displayedYear == today.year && displayedMonth == today.month) {
            today
        } else {
            SolarDate(1, displayedMonth, displayedYear)
        }
        selectedDay = CalendarDayItem.make(target, isInDisplayedMonth = true, today = today)
        selectedTab = AppTab.MONTH
    }

    fun setDisplayedYearClamped(year: Int) {
        displayedYear = year.coerceIn(1900, 2100)
    }

    fun setDisplayedMonthClamped(month: Int) {
        displayedMonth = month.coerceIn(1, 12)
    }

    fun memorialsMatching(solar: SolarDate, lunar: LunarDate): List<MemorialDay> {
        return memorials.filter { MemorialCalculator.matches(it, solar, lunar) }
    }

    fun saveMemorials() {
        LunarStorage.saveMemorials(context, memorials)
        LunarWidgetUpdater.refreshAll(context)
        rescheduleNotifications()
    }

    fun updateNotificationPreferences(updated: NotificationPreferences) {
        notificationPreferences = updated
        LunarStorage.saveNotificationPreferences(context, updated)
        rescheduleNotifications()
    }

    fun rescheduleNotifications() {
        scheduledReminders = NotificationScheduler.rescheduleAll(
            context = context,
            memorials = memorials,
            preferences = notificationPreferences,
            today = today
        )
    }

    fun sendTestNotification() {
        NotificationScheduler.sendTestNotification(context, today, todayLunar)
        toastMessage = "Thông báo thử sẽ hiện sau 2 giây!"
    }

    fun relativeDaysLabel(solar: SolarDate): String {
        val diff = VietnameseLunarCalendar.julianDayNumber(solar.day, solar.month, solar.year) -
            VietnameseLunarCalendar.julianDayNumber(today.day, today.month, today.year)
        return when {
            diff == 0 -> "Hôm nay"
            diff == 1 -> "Ngày mai"
            diff == -1 -> "Hôm qua"
            diff > 1 -> "Còn $diff ngày"
            else -> "${-diff} ngày trước"
        }
    }

    fun refreshOnResume() {
        val currentToday = SolarDate.today()
        if (currentToday != today) {
            val wasFollowingToday = selectedDay.solar == today
            today = currentToday
            monthCache.clear()
            yearCache.clear()
            if (wasFollowingToday) {
                displayedYear = currentToday.year
                displayedMonth = currentToday.month
                selectedDay = CalendarDayItem.make(currentToday, isInDisplayedMonth = true, today = currentToday)
            }
        }
        memorials = LunarStorage.loadMemorials(context)
        LunarWidgetUpdater.refreshAll(context)
        rescheduleNotifications()
    }
}
