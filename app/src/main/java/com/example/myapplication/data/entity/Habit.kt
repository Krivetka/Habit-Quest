package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val type: HabitType,
    val difficulty: Difficulty,
    val colorHex: String,
    val emoji: String,
    val createdAt: Long,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val targetPerWeek: Int? = null
)
