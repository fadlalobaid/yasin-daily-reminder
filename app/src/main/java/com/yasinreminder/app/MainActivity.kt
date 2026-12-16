package com.yasinreminder.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.yasinreminder.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var pendingEnableReminder = false

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                if (pendingEnableReminder) {
                    pendingEnableReminder = false
                    enableReminderNow()
                }
            } else {
                pendingEnableReminder = false
                binding.switchReminder.isChecked = false
                PrefsHelper.setReminderEnabled(this, false)
                Toast.makeText(this, R.string.permission_needed, Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ReminderScheduler.ensureNotificationChannel(this)
        setupListeners()
        refreshUI()
    }

    override fun onResume() {
        super.onResume()
        refreshUI()
    }

    private fun setupListeners() {
        binding.btnMarkRead.setOnClickListener {
            if (PrefsHelper.markReadToday(this)) {
                refreshUI()
            }
        }

        binding.switchReminder.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked == PrefsHelper.isReminderEnabled(this)) return@setOnCheckedChangeListener
            if (isChecked) {
                if (hasNotificationPermission()) {
                    enableReminderNow()
                } else {
                    pendingEnableReminder = true
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            } else {
                PrefsHelper.setReminderEnabled(this, false)
                ReminderScheduler.cancelDaily(this)
                Toast.makeText(this, R.string.reminder_disabled, Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnChangeTime.setOnClickListener {
            showTimePicker()
        }

        binding.btnTestNotification.setOnClickListener {
            if (hasNotificationPermission()) {
                ReminderScheduler.showNotification(this)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun enableReminderNow() {
        val hour = PrefsHelper.getReminderHour(this)
        val minute = PrefsHelper.getReminderMinute(this)
        PrefsHelper.setReminderEnabled(this, true)
        ReminderScheduler.scheduleDaily(this, hour, minute)
        val formatted = ReminderScheduler.formatTimeArabic(hour, minute)
        Toast.makeText(this, getString(R.string.reminder_scheduled, formatted), Toast.LENGTH_SHORT).show()
    }

    private fun showTimePicker() {
        val currentHour = PrefsHelper.getReminderHour(this)
        val currentMinute = PrefsHelper.getReminderMinute(this)

        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_12H)
            .setHour(currentHour)
            .setMinute(currentMinute)
            .setTitleText(getString(R.string.reminder_time_label))
            .build()

        picker.addOnPositiveButtonClickListener {
            PrefsHelper.setReminderTime(this, picker.hour, picker.minute)
            refreshUI()
            if (PrefsHelper.isReminderEnabled(this)) {
                ReminderScheduler.scheduleDaily(this, picker.hour, picker.minute)
                val formatted = ReminderScheduler.formatTimeArabic(picker.hour, picker.minute)
                Toast.makeText(this, getString(R.string.reminder_scheduled, formatted), Toast.LENGTH_SHORT).show()
            }
        }

        picker.show(supportFragmentManager, "yasin_time_picker")
    }

    private fun refreshUI() {
        val streak = PrefsHelper.getActiveStreak(this)
        val best = PrefsHelper.getBestStreak(this)
        val total = PrefsHelper.getTotalReads(this)
        val readToday = PrefsHelper.isReadToday(this)

        binding.tvStreakCount.text = streak.toString()
        binding.tvStreakUnit.text = if (streak in 3..10) "أيام" else "يوم"
        binding.tvBestStreak.text = best.toString()
        binding.tvTotalReads.text = total.toString()

        if (readToday) {
            binding.tvTodayStatus.text = getString(R.string.status_done_today)
            binding.tvTodayStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.sy_mint_soft))
            binding.btnMarkRead.isEnabled = false
            binding.btnMarkRead.text = getString(R.string.already_read_today)
            binding.btnMarkRead.setBackgroundColor(ContextCompat.getColor(this, R.color.sy_green_600))
        } else {
            binding.tvTodayStatus.text = getString(R.string.status_pending_today)
            binding.tvTodayStatus.setBackgroundColor(ContextCompat.getColor(this, R.color.sy_wheat))
            binding.btnMarkRead.isEnabled = true
            binding.btnMarkRead.text = getString(R.string.mark_read_today)
            binding.btnMarkRead.setBackgroundColor(ContextCompat.getColor(this, R.color.sy_green_700))
        }

        val hour = PrefsHelper.getReminderHour(this)
        val minute = PrefsHelper.getReminderMinute(this)
        binding.tvReminderTime.text = ReminderScheduler.formatTimeArabic(hour, minute)
        binding.switchReminder.isChecked = PrefsHelper.isReminderEnabled(this)
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }
}
