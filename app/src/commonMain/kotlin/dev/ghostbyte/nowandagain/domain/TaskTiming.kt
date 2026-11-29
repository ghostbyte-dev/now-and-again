package dev.ghostbyte.nowandagain.domain

import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.currentLocalDate
import dev.ghostbyte.nowandagain.data.startDate
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

fun Task.dueDate(): LocalDate = startDate.plus(intervalDays, DateTimeUnit.DAY)

fun Task.daysLeft(today: LocalDate = currentLocalDate()): Long =
    (dueDate().toEpochDays() - today.toEpochDays()).toLong()

fun Task.progress(now: LocalDateTime = currentLocalDateTime()): Float {
    val daysSinceStart = (now.date.toEpochDays() - startDate.toEpochDays()).toLong()
    val fractionOfToday = (now.hour * 3600 + now.minute * 60 + now.second) / 86_400f
    return ((daysSinceStart - 1 + fractionOfToday) / intervalDays).coerceAtLeast(0f)
}

fun Task.markDone(today: LocalDate = currentLocalDate()) = copy(lastDoneDate = today)

enum class TaskStatus { DoneToday, Fine, DueToday, Overdue }

fun Task.status(today: LocalDate = currentLocalDate()): TaskStatus {
    val left = daysLeft(today)
    val done = lastDoneDate
    return when {
        done != null && done >= today -> TaskStatus.DoneToday
        left < 0 -> TaskStatus.Overdue
        left == 0L -> TaskStatus.DueToday
        else -> TaskStatus.Fine
    }
}

fun currentLocalDateTime(): LocalDateTime =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
