package dev.ghostbyte.nowandagain.domain

import androidx.compose.runtime.Composable
import dev.ghostbyte.nowandagain.data.Task
import dev.ghostbyte.nowandagain.data.currentLocalDate
import dev.ghostbyte.nowandagain.generated.resources.Res
import dev.ghostbyte.nowandagain.generated.resources.day_friday
import dev.ghostbyte.nowandagain.generated.resources.day_monday
import dev.ghostbyte.nowandagain.generated.resources.day_saturday
import dev.ghostbyte.nowandagain.generated.resources.day_sunday
import dev.ghostbyte.nowandagain.generated.resources.day_thursday
import dev.ghostbyte.nowandagain.generated.resources.day_tuesday
import dev.ghostbyte.nowandagain.generated.resources.day_wednesday
import dev.ghostbyte.nowandagain.generated.resources.due_today
import dev.ghostbyte.nowandagain.generated.resources.interval_every_day
import dev.ghostbyte.nowandagain.generated.resources.interval_every_days
import dev.ghostbyte.nowandagain.generated.resources.interval_every_week
import dev.ghostbyte.nowandagain.generated.resources.interval_every_weeks
import dev.ghostbyte.nowandagain.generated.resources.last_done_days_ago
import dev.ghostbyte.nowandagain.generated.resources.last_done_never
import dev.ghostbyte.nowandagain.generated.resources.last_done_today
import dev.ghostbyte.nowandagain.generated.resources.last_done_yesterday
import dev.ghostbyte.nowandagain.generated.resources.month_apr
import dev.ghostbyte.nowandagain.generated.resources.month_aug
import dev.ghostbyte.nowandagain.generated.resources.month_dec
import dev.ghostbyte.nowandagain.generated.resources.month_feb
import dev.ghostbyte.nowandagain.generated.resources.month_jan
import dev.ghostbyte.nowandagain.generated.resources.month_jul
import dev.ghostbyte.nowandagain.generated.resources.month_jun
import dev.ghostbyte.nowandagain.generated.resources.month_mar
import dev.ghostbyte.nowandagain.generated.resources.month_may
import dev.ghostbyte.nowandagain.generated.resources.month_nov
import dev.ghostbyte.nowandagain.generated.resources.month_oct
import dev.ghostbyte.nowandagain.generated.resources.month_sep
import dev.ghostbyte.nowandagain.generated.resources.overdue_days
import dev.ghostbyte.nowandagain.generated.resources.overdue_one_day
import dev.ghostbyte.nowandagain.generated.resources.until_date
import dev.ghostbyte.nowandagain.generated.resources.until_tomorrow
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

expect fun Task.dueLabel(today: LocalDate = currentLocalDate()): String

expect fun Task.intervalLabel(): String

expect fun Task.lastDoneLabel(today: LocalDate = currentLocalDate()): String

@Composable
fun Task.dueLabelComposable(today: LocalDate = currentLocalDate()): String {
    val left = daysLeft(today)
    val due = dueDate()
    return when {
        left == -1L -> stringResource(Res.string.overdue_one_day)
        left < -1 -> stringResource(Res.string.overdue_days, -left)
        left == 0L -> stringResource(Res.string.due_today)
        left == 1L -> stringResource(Res.string.until_tomorrow)
        left < 7 -> stringResource(Res.string.until_date, stringResource(due.dayOfWeek.stringRes()))
        else -> {
            val monthFormatted = stringResource(due.month.stringRes())
            stringResource(Res.string.until_date, "${due.dayOfMonth}. $monthFormatted")
        }
    }
}

@Composable
fun Task.intervalLabelComposable(): String = when {
    intervalDays == 1 -> stringResource(Res.string.interval_every_day)
    intervalDays == 7 -> stringResource(Res.string.interval_every_week)
    (intervalDays % 7 == 0) && (intervalDays <= 28) ->
        stringResource(Res.string.interval_every_weeks, intervalDays / 7)
    else -> stringResource(Res.string.interval_every_days, intervalDays)
}

@Composable
fun Task.lastDoneLabelComposable(today: LocalDate = currentLocalDate()): String {
    val done = lastDoneDate ?: return stringResource(Res.string.last_done_never)
    val ago = (today.toEpochDays() - done.toEpochDays()).toLong()
    return when {
        ago <= 0L -> stringResource(Res.string.last_done_today)
        ago == 1L -> stringResource(Res.string.last_done_yesterday)
        else -> stringResource(Res.string.last_done_days_ago, ago)
    }
}

internal fun DayOfWeek.stringRes(): StringResource = when (this) {
    DayOfWeek.MONDAY -> Res.string.day_monday
    DayOfWeek.TUESDAY -> Res.string.day_tuesday
    DayOfWeek.WEDNESDAY -> Res.string.day_wednesday
    DayOfWeek.THURSDAY -> Res.string.day_thursday
    DayOfWeek.FRIDAY -> Res.string.day_friday
    DayOfWeek.SATURDAY -> Res.string.day_saturday
    DayOfWeek.SUNDAY -> Res.string.day_sunday
}

internal fun Month.stringRes(): StringResource = when (this) {
    Month.JANUARY -> Res.string.month_jan
    Month.FEBRUARY -> Res.string.month_feb
    Month.MARCH -> Res.string.month_mar
    Month.APRIL -> Res.string.month_apr
    Month.MAY -> Res.string.month_may
    Month.JUNE -> Res.string.month_jun
    Month.JULY -> Res.string.month_jul
    Month.AUGUST -> Res.string.month_aug
    Month.SEPTEMBER -> Res.string.month_sep
    Month.OCTOBER -> Res.string.month_oct
    Month.NOVEMBER -> Res.string.month_nov
    Month.DECEMBER -> Res.string.month_dec
}
