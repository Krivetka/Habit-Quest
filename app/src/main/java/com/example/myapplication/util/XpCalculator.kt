package com.example.myapplication.util

import com.example.myapplication.data.entity.Difficulty
import kotlin.math.min

object XpCalculator {
    fun reward(difficulty: Difficulty, streakDays: Int): Int {
        val streakBonus = min(streakDays, 7) * 3
        return difficulty.baseXp + streakBonus
    }
}
