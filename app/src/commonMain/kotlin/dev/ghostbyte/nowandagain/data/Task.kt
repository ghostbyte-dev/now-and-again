package dev.ghostbyte.nowandagain.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val intervalDays: Int,
    val createdDate: LocalDate = currentLocalDate(),
    val lastDoneDate: LocalDate? = null,
    val archived: Boolean = false,
)

fun currentLocalDate(): LocalDate =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

/** The day the clock started: last completion, or creation if never done. */
val Task.startDate: LocalDate
    get() = lastDoneDate ?: createdDate.minus(1, DateTimeUnit.DAY)
