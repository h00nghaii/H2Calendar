package net.h00nghaii.h2calendar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.RemoteViews
import net.h00nghaii.h2calendar.MainActivity
import net.h00nghaii.h2calendar.R
import net.h00nghaii.h2calendar.lunar.CanChiCalculator
import net.h00nghaii.h2calendar.lunar.MemorialCalculator
import net.h00nghaii.h2calendar.lunar.SolarDate
import net.h00nghaii.h2calendar.lunar.VietnameseHolidays
import net.h00nghaii.h2calendar.lunar.VietnameseLunarCalendar
import net.h00nghaii.h2calendar.ui.LunarStorage
import java.util.Locale

open class SmallLunarWidgetProvider : AppWidgetProvider() {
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
        fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val today = SolarDate.today()
            val lunar = VietnameseLunarCalendar.solarToLunar(today.day, today.month, today.year)
            val canChi = CanChiCalculator.info(today, lunar)
            val memorial = LunarStorage.loadMemorials(context).firstOrNull {
                MemorialCalculator.matches(it, today, lunar)
            }
            val holiday = VietnameseHolidays.holidays(today, lunar).firstOrNull()

            val views = RemoteViews(context.packageName, R.layout.widget_small)
            views.setTextViewText(R.id.tv_small_weekday, today.vietnameseWeekdayName.uppercase(Locale.ROOT))
            views.setTextViewText(R.id.tv_small_solar, today.formattedDDMMYYYY)
            views.setTextViewText(R.id.tv_small_day, lunar.day.toString())
            views.setTextViewText(R.id.tv_small_month, lunar.monthDisplayName)
            views.setTextViewText(R.id.tv_small_year, "${canChi.yearName} ${canChi.zodiacEmoji}")

            val footer = when {
                memorial != null -> "${memorial.emoji} ${memorial.title}"
                holiday != null -> "✨ ${holiday.shortName}"
                else -> "Ngày ${canChi.dayName}"
            }
            views.setTextViewText(R.id.tv_small_footer, footer)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse("h2calendar://today")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                appWidgetId + 10000,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_small_root, pi)
            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
