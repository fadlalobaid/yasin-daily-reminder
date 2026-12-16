package com.yasinreminder.app

import android.content.Context
import java.time.LocalDate

/**
 * Persists daily reading streak and reminder settings in SharedPreferences.
 */
object PrefsHelper {
    private const val PREFS_NAME = "yasin_reminder_prefs"
    private const val KEY_LAST_READ_DATE = "last_read_date"
    private const val KEY_CURRENT_STREAK = "current_streak"
    private const val KEY_BEST_STREAK = "best_streak"
    private const val KEY_TOTAL_READS = "total_reads"
    private const val KEY_REMINDER_ENABLED = "reminder_enabled"
    private const val KEY_REMINDER_HOUR = "reminder_hour"
    private const val KEY_REMINDER_MINUTE = "reminder_minute"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isReadToday(context: Context): Boolean {
        val last = prefs(context).getString(KEY_LAST_READ_DATE, null) ?: return false
        return last == LocalDate.now().toString()
    }

    /**
     * Returns the active streak (0 if the user missed yesterday and hasn't read today).
     */
    fun getActiveStreak(context: Context): Int {
        val p = prefs(context)
        val lastStr = p.getString(KEY_LAST_READ_DATE, null) ?: return 0
        val lastDate = runCatching { LocalDate.parse(lastStr) }.getOrNull() ?: return 0
        val today = LocalDate.now()
        return if (lastDate == today || lastDate == today.minusDays(1)) {
            p.getInt(KEY_CURRENT_STREAK, 0)
        } else {
            0
        }
    }

    fun getBestStreak(context: Context): Int =
        prefs(context).getInt(KEY_BEST_STREAK, 0)

    fun getTotalReads(context: Context): Int =
        prefs(context).getInt(KEY_TOTAL_READS, 0)

    /**
     * Marks today as read and updates current streak, best streak, and total reads.
     * Returns true if newly marked today, false if already marked today.
     */
    fun markReadToday(context: Context): Boolean {
        if (isReadToday(context)) return false

        val p = prefs(context)
        val today = LocalDate.now()
        val lastStr = p.getString(KEY_LAST_READ_DATE, null)
        val lastDate = lastStr?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

        val newStreak = if (lastDate == today.minusDays(1)) {
            p.getInt(KEY_CURRENT_STREAK, 0) + 1
        } else {
            1
        }
        val bestStreak = maxOf(p.getInt(KEY_BEST_STREAK, 0), newStreak)
        val totalReads = p.getInt(KEY_TOTAL_READS, 0) + 1

        p.edit()
            .putString(KEY_LAST_READ_DATE, today.toString())
            .putInt(KEY_CURRENT_STREAK, newStreak)
            .putInt(KEY_BEST_STREAK, bestStreak)
            .putInt(KEY_TOTAL_READS, totalReads)
            .apply()

        return true
    }

    fun isReminderEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_REMINDER_ENABLED, false)

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_REMINDER_ENABLED, enabled).apply()
    }

    fun getReminderHour(context: Context): Int =
        prefs(context).getInt(KEY_REMINDER_HOUR, 20) // Default 8:00 PM

    fun getReminderMinute(context: Context): Int =
        prefs(context).getInt(KEY_REMINDER_MINUTE, 0)

    fun setReminderTime(context: Context, hour: Int, minute: Int) {
        prefs(context).edit()
            .putInt(KEY_REMINDER_HOUR, hour)
            .putInt(KEY_REMINDER_MINUTE, minute)
            .apply()
    }
}
