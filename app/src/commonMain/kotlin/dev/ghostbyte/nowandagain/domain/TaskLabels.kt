package dev.ghostbyte.nowandagain.domain

import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.currentLocalDate
import kotlinx.datetime.LocalDate

fun Task.dueLabel(today: LocalDate = currentLocalDate()): String {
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

fun Task.intervalLabel(): String = when {
    intervalDays == 1 -> "At least every day"
    intervalDays == 7 -> "At least every week"
    intervalDays % 7 == 0 && intervalDays <= 28 -> "At least every ${intervalDays / 7} weeks"
    else -> "At least every $intervalDays days"
}

fun Task.lastDoneLabel(today: LocalDate = currentLocalDate()): String {
    val done = lastDoneDate ?: return "Not done yet"
    val ago = (today.toEpochDays() - done.toEpochDays()).toLong()
    return when {
        ago <= 0L -> "Done today"
        ago == 1L -> "Done yesterday"
        else -> "Done $ago days ago"
    }
}
