package com.kiran.upitracker.data.db

import androidx.room.TypeConverter
import com.kiran.upitracker.domain.model.Direction
import com.kiran.upitracker.domain.model.RawStatus
import com.kiran.upitracker.domain.model.Source

class DbConverters {
    @TypeConverter
    fun fromDirection(value: Direction): String = value.name

    @TypeConverter
    fun toDirection(value: String): Direction = Direction.valueOf(value)

    @TypeConverter
    fun fromSource(value: Source): String = value.name

    @TypeConverter
    fun toSource(value: String): Source = Source.valueOf(value)

    @TypeConverter
    fun fromRawStatus(value: RawStatus): String = value.name

    @TypeConverter
    fun toRawStatus(value: String): RawStatus = RawStatus.valueOf(value)
}
