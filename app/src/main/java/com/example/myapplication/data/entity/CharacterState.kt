package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "character_state")
data class CharacterState(
    @PrimaryKey val id: Long = 1L,
    val xp: Int = 0
) {
    val level: Int get() = 1 + xp / 100
    val xpInCurrentLevel: Int get() = xp % 100
    val xpToNextLevel: Int get() = 100 - xpInCurrentLevel
}
