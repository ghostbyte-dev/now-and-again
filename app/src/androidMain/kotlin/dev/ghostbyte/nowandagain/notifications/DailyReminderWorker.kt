package dev.ghostbyte.nowandagain.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkerParameters
import com.russhwolf.settings.SharedPreferencesSettings
import dev.ghostbyte.nowandagain.data.SettingsRepository
import dev.ghostbyte.nowandagain.data.currentLocalDate
import dev.ghostbyte.nowandagain.data.getDatabaseBuilder
import dev.ghostbyte.nowandagain.data.getRoomDatabase
import dev.ghostbyte.nowandagain.domain.TaskStatus
import dev.ghostbyte.nowandagain.domain.daysLeft
import dev.ghostbyte.nowandagain.domain.status
import dev.ghostbyte.nowandagain.widget.NextTasksWidget

class DailyReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        try {
            val today = currentLocalDate()
            val settingsRepo = SettingsRepository(
                SharedPreferencesSettings(applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE))
            )
            val settings = settingsRepo.settings.value
            val db = getRoomDatabase(getDatabaseBuilder(applicationContext))
            val due = db.taskDao().getActive()
                .filter {
                    val s = it.status(today)
                    s == TaskStatus.DueToday || s == TaskStatus.Overdue
                }
                .sortedBy { it.daysLeft(today) }

            if (settings.reminderEnabled && due.isNotEmpty()) {
                Notifications.postDue(applicationContext, due, today)
            }
            NextTasksWidget.refresh(applicationContext)
        } finally {
            ReminderScheduler.schedule(applicationContext, ExistingWorkPolicy.APPEND_OR_REPLACE)
        }
        return Result.success()
    }
}
