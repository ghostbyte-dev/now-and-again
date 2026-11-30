package dev.ghostbyte.nowandagain.domain

import android.content.res.Resources
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.ghostbyte.nowandagain.R
import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.currentLocalDate
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import kotlinx.datetime.LocalDate

actual fun Task.dueLabel(today: LocalDate): String {
    val left = daysLeft(today)
    val due = dueDate()
    return when {
        left == -1L -> "Overdue by 1 day"
        left < -1 -> "Overdue by ${-left} days"
        left == 0L -> "Due today"
        left == 1L -> "Until tomorrow"
        else -> "Until ${due.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }}"
    }
}

@Composable
actual fun Task.dueLabelComposable(today: LocalDate): String {
    val resources = LocalContext.current.resources
    return dueLabel(resources, today)
}

actual fun Task.intervalLabel(): String = "At least every $intervalDays days"

@Composable
actual fun Task.intervalLabelComposable(): String {
    val resources = LocalContext.current.resources
    return intervalLabel(resources)
}

actual fun Task.lastDoneLabel(today: LocalDate): String {
    val done = lastDoneDate ?: return "Not done yet"
    val ago = (today.toEpochDays() - done.toEpochDays()).toLong()
    return when {
        ago <= 0L -> "Done today"
        ago == 1L -> "Done yesterday"
        else -> "Done $ago days ago"
    }
}

@Composable
actual fun Task.lastDoneLabelComposable(today: LocalDate): String {
    val resources = LocalContext.current.resources
    return lastDoneLabel(resources, today)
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
