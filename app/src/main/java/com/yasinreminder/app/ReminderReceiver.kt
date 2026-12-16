package com.yasinreminder.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Fires at the scheduled daily time, notifies if not yet read today, and schedules tomorrow's alarm.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (!PrefsHelper.isReadToday(context)) {
            ReminderScheduler.showNotification(context)
        }

        if (PrefsHelper.isReminderEnabled(context)) {
            ReminderScheduler.scheduleDaily(
                context,
                PrefsHelper.getReminderHour(context),
                PrefsHelper.getReminderMinute(context)
            )
        }
    }
}
