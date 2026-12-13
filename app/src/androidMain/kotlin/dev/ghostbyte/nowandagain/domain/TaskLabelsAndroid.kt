package dev.ghostbyte.nowandagain.domain

import android.content.res.Resources
import android.text.format.DateFormat
import dev.ghostbyte.nowandagain.R
import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.currentLocalDate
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
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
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

fun Task.dueLabel(resources: Resources, today: LocalDate = currentLocalDate()): String {
    val left = daysLeft(today)
    val due = dueDate()
    val locale = resources.configuration.locales[0]
    val javaDue = java.time.LocalDate.of(due.year, due.monthNumber, due.dayOfMonth)
    return when {
        left == -1L -> resources.getString(R.string.overdue_one_day)
        left < -1 -> resources.getString(R.string.overdue_days, -left)
        left == 0L -> resources.getString(R.string.due_today)
        left == 1L -> resources.getString(R.string.until_tomorrow)
        left < 7 -> resources.getString(
            R.string.until_date,
            javaDue.dayOfWeek.getDisplayName(TextStyle.FULL, locale),
        )
        else -> {
            val pattern = DateFormat.getBestDateTimePattern(locale, "EEEdMMM")
            resources.getString(
                R.string.until_date,
                javaDue.format(java.time.format.DateTimeFormatter.ofPattern(pattern, locale)),
            )
        }
    }
}

fun Task.intervalLabel(resources: Resources): String = when {
    intervalDays == 1 -> resources.getString(R.string.interval_every_day)
    intervalDays == 7 -> resources.getString(R.string.interval_every_week)
    intervalDays % 7 == 0 && intervalDays <= 28 ->
        resources.getString(R.string.interval_every_weeks, intervalDays / 7)
    else -> resources.getString(R.string.interval_every_days, intervalDays)
}

fun Task.lastDoneLabel(resources: Resources, today: LocalDate = currentLocalDate()): String {
    val done = lastDoneDate ?: return resources.getString(R.string.last_done_never)
    val ago = ChronoUnit.DAYS.between(
        java.time.LocalDate.of(done.year, done.monthNumber, done.dayOfMonth),
        java.time.LocalDate.of(today.year, today.monthNumber, today.dayOfMonth)
    )
    return when {
        ago <= 0L -> resources.getString(R.string.last_done_today)
        ago == 1L -> resources.getString(R.string.last_done_yesterday)
        else -> resources.getString(R.string.last_done_days_ago, ago)
    }
}
