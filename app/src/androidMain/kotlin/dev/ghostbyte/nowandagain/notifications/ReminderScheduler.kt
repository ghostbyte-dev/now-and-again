package dev.ghostbyte.nowandagain.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.russhwolf.settings.SharedPreferencesSettings
import dev.ghostbyte.nowandagain.data.SettingsRepository
import java.time.Duration
import java.time.ZonedDateTime

object ReminderScheduler {
    private const val WORK_NAME = "daily_reminder"

    fun schedule(context: Context, policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP) {
        val settingsRepo = SettingsRepository(
            SharedPreferencesSettings(context.getSharedPreferences("settings", Context.MODE_PRIVATE))
        )
        val settings = settingsRepo.settings.value
        val now = ZonedDateTime.now()
        var next = now.toLocalDate()
            .atTime(settings.reminderHour, settings.reminderMinute)
            .atZone(now.zone)
        if (!next.isAfter(now)) next = next.plusDays(1)

        val request = OneTimeWorkRequestBuilder<DailyReminderWorker>()
            .setInitialDelay(Duration.between(now, next))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, policy, request)
    }
}
