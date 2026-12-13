package dev.ghostbyte.nowandagain.domain

import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.due_today
import dev.ghostbyte.nowandagain.generated.resources.interval_every_day
import dev.ghostbyte.nowandagain.generated.resources.interval_every_days
import dev.ghostbyte.nowandagain.generated.resources.interval_every_week
import dev.ghostbyte.nowandagain.generated.resources.interval_every_weeks
import dev.ghostbyte.nowandagain.generated.resources.last_done_days_ago
import dev.ghostbyte.nowandagain.generated.resources.last_done_never
import dev.ghostbyte.nowandagain.generated.resources.last_done_today
import dev.ghostbyte.nowandagain.generated.resources.last_done_yesterday
import dev.ghostbyte.nowandagain.generated.resources.overdue_days
import dev.ghostbyte.nowandagain.generated.resources.overdue_one_day
import dev.ghostbyte.nowandagain.generated.resources.until_date
import dev.ghostbyte.nowandagain.generated.resources.until_tomorrow
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.getString

actual fun Task.dueLabel(today: LocalDate): String {
    val left = daysLeft(today)
    val due = dueDate()
    return runBlocking {
        when {
            left == -1L -> getString(Res.string.overdue_one_day)
            left < -1 -> getString(Res.string.overdue_days, -left)
            left == 0L -> getString(Res.string.due_today)
            left == 1L -> getString(Res.string.until_tomorrow)
            left < 7 -> getString(Res.string.until_date, getString(due.dayOfWeek.stringRes()))
            else -> {
                val monthFormatted = getString(due.month.stringRes())
                getString(Res.string.until_date, "${due.dayOfMonth}. $monthFormatted")
            }
        }
    }
}

actual fun Task.intervalLabel(): String {
    return runBlocking {
        when {
            intervalDays == 1 -> getString(Res.string.interval_every_day)
            intervalDays == 7 -> getString(Res.string.interval_every_week)
            (intervalDays % 7 == 0) && (intervalDays <= 28) ->
                getString(Res.string.interval_every_weeks, intervalDays / 7)
            else -> getString(Res.string.interval_every_days, intervalDays)
        }
    }
}

actual fun Task.lastDoneLabel(today: LocalDate): String {
    val done = lastDoneDate ?: return runBlocking { getString(Res.string.last_done_never) }
    val ago = (today.toEpochDays() - done.toEpochDays()).toLong()
    return runBlocking {
        when {
            ago <= 0L -> getString(Res.string.last_done_today)
            ago == 1L -> getString(Res.string.last_done_yesterday)
            else -> getString(Res.string.last_done_days_ago, ago)
        }
    }
}
