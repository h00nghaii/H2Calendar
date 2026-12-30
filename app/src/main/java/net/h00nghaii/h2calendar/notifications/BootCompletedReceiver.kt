package net.h00nghaii.h2calendar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import net.h00nghaii.h2calendar.widget.LunarWidgetUpdater

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            NotificationScheduler.rescheduleAll(context)
            LunarWidgetUpdater.refreshAll(context)
        }
    }
}
