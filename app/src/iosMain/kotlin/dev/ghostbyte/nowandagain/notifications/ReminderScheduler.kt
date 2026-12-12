package dev.ghostbyte.nowandagain.notifications

import dev.ghostbyte.nowandagain.data.AppDatabase
import dev.ghostbyte.nowandagain.data.SettingsRepository
import dev.ghostbyte.nowandagain.data.currentLocalDate
import dev.ghostbyte.nowandagain.domain.TaskStatus
import dev.ghostbyte.nowandagain.domain.daysLeft
import dev.ghostbyte.nowandagain.domain.dueLabel
import dev.ghostbyte.nowandagain.domain.status
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.notification_title_many
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

object ReminderScheduler {
    private const val NOTIFICATION_IDENTIFIER = "daily_reminder"

    fun schedule(database: AppDatabase, settingsRepository: SettingsRepository) {
        CoroutineScope(Dispatchers.IO).launch {
            val settings = settingsRepository.settings.value
            val center = UNUserNotificationCenter.currentNotificationCenter()

            if (!settings.reminderEnabled) {
                center.removePendingNotificationRequestsWithIdentifiers(listOf(NOTIFICATION_IDENTIFIER))
                return@launch
            }

            val today = currentLocalDate()
            val due = database.taskDao().getActive()
                .filter {
                    val s = it.status(today)
                    s == TaskStatus.DueToday || s == TaskStatus.Overdue
                }
                .sortedBy { it.daysLeft(today) }

            if (due.isEmpty()) {
                center.removePendingNotificationRequestsWithIdentifiers(listOf(NOTIFICATION_IDENTIFIER))
                return@launch
            }

            val content = UNMutableNotificationContent().apply {
                if (due.size == 1) {
                    val task = due.first()
                    setTitle(task.name)
                    setBody(task.dueLabel(today))
                } else {
                    val titleText = getString(Res.string.notification_title_many, due.size)
                    setTitle(titleText)
                    setBody(due.joinToString(", ") { it.name })
                }
                setSound(UNNotificationSound.defaultSound)
            }

            val dateComponents = NSDateComponents().apply {
                hour = settings.reminderHour.toLong()
                minute = settings.reminderMinute.toLong()
            }

            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
                dateComponents = dateComponents,
                repeats = true,
            )

            val request = UNNotificationRequest.requestWithIdentifier(
                identifier = NOTIFICATION_IDENTIFIER,
                content = content,
                trigger = trigger,
            )

            center.addNotificationRequest(request) { _ -> }
        }
    }
}
