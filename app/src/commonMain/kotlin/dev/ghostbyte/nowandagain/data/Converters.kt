package dev.ghostbyte.nowandagain.data

import androidx.room.TypeConverter
import kotlinx.datetime.LocalDate

class Converters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let { LocalDate.fromEpochDays(it.toInt()) }

    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? = date?.toEpochDays()?.toLong()
}
