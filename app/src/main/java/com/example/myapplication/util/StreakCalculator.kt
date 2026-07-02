package com.example.myapplication.util

import java.util.Calendar

object StreakCalculator {
    private fun dayKey(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis / (24L * 60 * 60 * 1000)
    }

    fun currentStreak(timestamps: List<Long>, now: Long = System.currentTimeMillis()): Int {
        if (timestamps.isEmpty()) return 0
        val days = timestamps.map { dayKey(it) }.toSortedSet().reversed()
        val today = dayKey(now)
        var expected = if (days.first() == today) today else today - 1
        if (days.first() != expected) return 0
        var streak = 0
        for (day in days) {
            if (day == expected) {
                streak++
                expected -= 1
            } else if (day < expected) {
                break
            }
        }
        return streak
    }

    fun bestStreak(timestamps: List<Long>): Int {
        if (timestamps.isEmpty()) return 0
        val days = timestamps.map { dayKey(it) }.toSortedSet().toList()
        var best = 1
        var current = 1
        for (i in 1 until days.size) {
            if (days[i] == days[i - 1] + 1) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }
}
