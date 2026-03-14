package com.partner.healthtracker.data.database

import androidx.room.TypeConverter
import com.partner.healthtracker.data.model.CyclePhase
import com.partner.healthtracker.data.model.LogCategory
import java.time.LocalDate
import java.time.LocalDateTime

class Converters {

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime?): String? = dateTime?.toString()

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? = value?.let { LocalDateTime.parse(it) }

    @TypeConverter
    fun fromCyclePhase(phase: CyclePhase?): String? = phase?.name

    @TypeConverter
    fun toCyclePhase(value: String?): CyclePhase? = value?.let { CyclePhase.fromString(it) }

    @TypeConverter
    fun fromLogCategory(category: LogCategory?): String? = category?.name

    @TypeConverter
    fun toLogCategory(value: String?): LogCategory? = value?.let { LogCategory.fromString(it) }
}
