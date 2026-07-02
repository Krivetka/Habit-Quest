package com.example.myapplication.data

import androidx.room.TypeConverter
import com.example.myapplication.data.entity.Difficulty
import com.example.myapplication.data.entity.HabitType

class Converters {
    @TypeConverter
    fun habitTypeToString(value: HabitType): String = value.name

    @TypeConverter
    fun stringToHabitType(value: String): HabitType = HabitType.valueOf(value)

    @TypeConverter
    fun difficultyToString(value: Difficulty): String = value.name

    @TypeConverter
    fun stringToDifficulty(value: String): Difficulty = Difficulty.valueOf(value)
}
