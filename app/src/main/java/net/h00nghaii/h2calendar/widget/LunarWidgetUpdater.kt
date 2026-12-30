package net.h00nghaii.h2calendar.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context

object LunarWidgetUpdater {
    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        for (id in manager.getAppWidgetIds(ComponentName(context, TodayLunarWidgetProvider::class.java))) {
            TodayLunarWidgetProvider.updateWidget(context, manager, id)
        }
        for (id in manager.getAppWidgetIds(ComponentName(context, StandardTodayLunarWidgetProvider::class.java))) {
            TodayLunarWidgetProvider.updateWidget(context, manager, id)
        }
        for (id in manager.getAppWidgetIds(ComponentName(context, SmallLunarWidgetProvider::class.java))) {
            SmallLunarWidgetProvider.updateWidget(context, manager, id)
        }
        for (id in manager.getAppWidgetIds(ComponentName(context, StandardSmallLunarWidgetProvider::class.java))) {
            SmallLunarWidgetProvider.updateWidget(context, manager, id)
        }
    }
}
