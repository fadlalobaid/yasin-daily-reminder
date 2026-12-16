package com.yasinreminder.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Restores the daily Surah Yasin reminder after device reboot.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED && PrefsHelper.isReminderEnabled(context)) {
            ReminderScheduler.scheduleDaily(
                context,
                PrefsHelper.getReminderHour(context),
                PrefsHelper.getReminderMinute(context)
            )
        }
    }
}
