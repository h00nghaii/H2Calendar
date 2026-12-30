package net.h00nghaii.h2calendar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import net.h00nghaii.h2calendar.MainActivity
import net.h00nghaii.h2calendar.R
import net.h00nghaii.h2calendar.lunar.CanChiCalculator
import net.h00nghaii.h2calendar.lunar.Holiday
import net.h00nghaii.h2calendar.lunar.MemorialCalculator
import net.h00nghaii.h2calendar.lunar.SolarDate
import net.h00nghaii.h2calendar.lunar.VietnameseHolidays
import net.h00nghaii.h2calendar.lunar.VietnameseLunarCalendar
import net.h00nghaii.h2calendar.ui.LunarStorage

open class TodayLunarWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "miui.appwidget.action.APPWIDGET_UPDATE" ||
            intent.action == Intent.ACTION_DATE_CHANGED ||
            intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            LunarWidgetUpdater.refreshAll(context)
        }
    }

    companion object {
        data class RowData(
            val title: String,
            val sub: String,
            val badge: String,
            val urgent: Boolean,
            val isMemorial: Boolean
        )

        private fun upcomingMilestones(today: SolarDate): List<RowData> {
            val todayJdn = VietnameseLunarCalendar.julianDayNumber(today.day, today.month, today.year)
            val result = mutableListOf<RowData>()
            for (offset in 0 until 46) {
                val solar = VietnameseLunarCalendar.dateFromJulianDay(todayJdn + offset)
                val lunar = VietnameseLunarCalendar.solarToLunar(solar.day, solar.month, solar.year)
                val holiday = VietnameseHolidays.holidays(solar, lunar).firstOrNull {
                    it.kind == Holiday.Kind.LUNAR_MAJOR || it.kind == Holiday.Kind.LUNAR_CULTURAL
                }
                val title = when {
                    holiday != null -> holiday.shortName
                    lunar.day == 1 -> "Mùng 1 ${lunar.monthDisplayName}"
                    lunar.day == 15 -> "Rằm ${lunar.monthDisplayName}"
                    else -> null
                }
                if (title != null) {
                    val sub = "${solar.vietnameseWeekdayName}, ${solar.formattedDDMM}"
                    val badge = if (offset == 0) "Hôm nay" else "$offset ngày"
                    result.add(RowData(title, sub, badge, offset == 0, false))
                }
                if (result.size >= 3) break
            }
            return result
        }

        private fun bindRow(
            views: RemoteViews,
            row: RowData?,
            rowId: Int,
            titleId: Int,
            subId: Int,
            badgeId: Int
        ) {
            if (row == null) {
                views.setViewVisibility(rowId, View.GONE)
                return
            }
            views.setViewVisibility(rowId, View.VISIBLE)
            views.setTextViewText(titleId, row.title)
            views.setTextViewText(subId, row.sub)
            views.setTextViewText(badgeId, row.badge)
            val bgRes = when {
                row.urgent -> R.drawable.widget_pill_vermilion
                row.isMemorial -> R.drawable.widget_pill_memorial
                else -> R.drawable.widget_pill_gold
            }
            views.setInt(badgeId, "setBackgroundResource", bgRes)
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val today = SolarDate.today()
            val lunar = VietnameseLunarCalendar.solarToLunar(today.day, today.month, today.year)
            val canChi = CanChiCalculator.info(today, lunar)
            val upcoming = MemorialCalculator.sortedUpcoming(LunarStorage.loadMemorials(context), today)
                .filter { it.daysRemaining >= 0 }

            val minHeight = manager.getAppWidgetOptions(appWidgetId).getInt("appWidgetMinHeight", 140)
            val isCompactBar = minHeight in 1..115

            val rows: List<RowData> = if (upcoming.isEmpty()) {
                upcomingMilestones(today).take(3)
            } else {
                upcoming.take(3).map { occ ->
                    val badge = when (occ.daysRemaining) {
                        0 -> "Hôm nay"
                        1 -> "Mai"
                        else -> "${occ.daysRemaining} ngày"
                    }
                    val sub = if (occ.memorial.isLunar) {
                        "${occ.memorial.shortLunarLabel} → ${occ.solarDate.formattedDDMM}"
                    } else {
                        "${occ.memorial.shortLunarLabel} · ${occ.solarDate.formattedDDMM}"
                    }
                    RowData(
                        title = "${occ.memorial.emoji} ${occ.memorial.title}",
                        sub = sub,
                        badge = badge,
                        urgent = occ.daysRemaining <= 7,
                        isMemorial = true
                    )
                }
            }

            val views = if (isCompactBar) {
                RemoteViews(context.packageName, R.layout.widget_bar).apply {
                    setTextViewText(R.id.tv_bar_day, lunar.day.toString())
                    setTextViewText(R.id.tv_bar_month, lunar.monthDisplayName)
                    setTextViewText(R.id.tv_bar_year, "${canChi.yearName} ${canChi.zodiacEmoji}")
                    setTextViewText(R.id.tv_bar_solar, "${today.vietnameseWeekdayName}, ${today.formattedDDMMYYYY}")
                    val first = rows.firstOrNull()
                    if (first != null) {
                        setTextViewText(R.id.tv_bar_next, if (first.isMemorial) first.title else "✨ ${first.title}")
                        setTextViewText(R.id.tv_bar_badge, first.badge)
                        val bgRes = when {
                            first.urgent -> R.drawable.widget_pill_vermilion
                            first.isMemorial -> R.drawable.widget_pill_memorial
                            else -> R.drawable.widget_pill_gold
                        }
                        setInt(R.id.tv_bar_badge, "setBackgroundResource", bgRes)
                    } else {
                        setTextViewText(R.id.tv_bar_next, "Ngày ${canChi.dayName}")
                        setViewVisibility(R.id.tv_bar_badge, View.GONE)
                    }
                }
            } else {
                RemoteViews(context.packageName, R.layout.widget_today).apply {
                    setTextViewText(R.id.tv_lunar_day, lunar.day.toString())
                    setTextViewText(R.id.tv_lunar_month, lunar.monthDisplayName)
                    setTextViewText(R.id.tv_solar_date, "${today.vietnameseWeekdayName}, ${today.formattedDDMM}")
                    setTextViewText(R.id.tv_canchi, "${canChi.dayName} · ${canChi.yearName} ${canChi.zodiacEmoji}")
                    setTextViewText(
                        R.id.tv_section_header,
                        if (upcoming.isNotEmpty()) "⭐ SỰ KIỆN SẮP TỚI" else "✨ SẮP TỚI TRONG LỊCH"
                    )
                    bindRow(this, rows.getOrNull(0), R.id.row_1, R.id.row_1_title, R.id.row_1_sub, R.id.row_1_badge)
                    bindRow(this, rows.getOrNull(1), R.id.row_2, R.id.row_2_title, R.id.row_2_sub, R.id.row_2_badge)
                    bindRow(this, rows.getOrNull(2), R.id.row_3, R.id.row_3_title, R.id.row_3_sub, R.id.row_3_badge)
                }
            }

            val deepLink = if (upcoming.isNotEmpty()) "h2calendar://memorials" else "h2calendar://today"
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse(deepLink)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_today_root, pi)
            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
