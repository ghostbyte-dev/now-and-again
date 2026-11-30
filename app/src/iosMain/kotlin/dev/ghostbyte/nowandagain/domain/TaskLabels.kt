package dev.ghostbyte.nowandagain.domain

import androidx.compose.runtime.Composable
import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.currentLocalDate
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
actual fun Task.dueLabelComposable(today: LocalDate): String = dueLabel(today)

actual fun Task.intervalLabel(): String = when {
    intervalDays == 1 -> "At least every day"
    intervalDays == 7 -> "At least every week"
    intervalDays % 7 == 0 && intervalDays <= 28 -> "At least every ${intervalDays / 7} weeks"
    else -> "At least every $intervalDays days"
}

@Composable
actual fun Task.intervalLabelComposable(): String = intervalLabel()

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
actual fun Task.lastDoneLabelComposable(today: LocalDate): String = lastDoneLabel(today)
