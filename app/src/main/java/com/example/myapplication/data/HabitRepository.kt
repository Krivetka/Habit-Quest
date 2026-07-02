package com.example.myapplication.data

import android.content.Context
import com.example.myapplication.data.entity.CharacterState
import com.example.myapplication.data.entity.Completion
import com.example.myapplication.data.entity.Habit
import com.example.myapplication.util.StreakCalculator
import com.example.myapplication.util.XpCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepository private constructor(
    private val habitDao: HabitDao,
    private val completionDao: CompletionDao,
    private val characterDao: CharacterDao
) {
    val habits: Flow<List<Habit>> = habitDao.observeAll()
    val character: Flow<CharacterState> =
        characterDao.observe().map { it ?: CharacterState(id = 1, xp = 0) }
    val totalCompletions: Flow<Int> = completionDao.observeTotal()

    fun observeHabit(id: Long): Flow<Habit?> = habitDao.observeById(id)

    fun observeCompletions(habitId: Long): Flow<List<Completion>> =
        completionDao.observeForHabit(habitId)

    suspend fun getHabit(id: Long): Habit? = habitDao.findById(id)

    suspend fun addHabit(habit: Habit): Long = habitDao.insert(habit)

    suspend fun updateHabit(habit: Habit) = habitDao.update(habit)

    suspend fun deleteHabit(habit: Habit) = habitDao.delete(habit)

    /**
     * Отмечает выполнение и начисляет XP.
     * Возвращает CompletionResult с гранулярной информацией о награде.
     */
    suspend fun markCompleted(habit: Habit, now: Long = System.currentTimeMillis()): CompletionResult {
        completionDao.insert(Completion(habitId = habit.id, completedAt = now))
        val completions = completionDao.getForHabit(habit.id)
        val streak = StreakCalculator.currentStreak(completions.map { it.completedAt }, now)
        val awarded = XpCalculator.reward(habit.difficulty, streak)

        val before = characterDao.get() ?: CharacterState(id = 1, xp = 0).also { characterDao.upsert(it) }
        characterDao.addXp(awarded)
        val after = characterDao.get() ?: before.copy(xp = before.xp + awarded)

        return CompletionResult(
            awardedXp = awarded,
            newStreak = streak,
            leveledUp = after.level > before.level,
            newLevel = after.level
        )
    }

    suspend fun bestStreak(habitId: Long): Int {
        val timestamps = completionDao.getForHabit(habitId).map { it.completedAt }
        return StreakCalculator.bestStreak(timestamps)
    }

    suspend fun completionsCount(habitId: Long): Int = completionDao.countForHabit(habitId)

    suspend fun completionsThisWeek(habitId: Long, now: Long = System.currentTimeMillis()): Int {
        val weekAgo = now - 7L * 24 * 60 * 60 * 1000
        return completionDao.countForHabitSince(habitId, weekAgo)
    }

    companion object {
        @Volatile
        private var instance: HabitRepository? = null

        fun getInstance(context: Context): HabitRepository {
            return instance ?: synchronized(this) {
                instance ?: create(context).also { instance = it }
            }
        }

        private fun create(context: Context): HabitRepository {
            val db = HabitDatabase.getInstance(context)
            return HabitRepository(db.habitDao(), db.completionDao(), db.characterDao())
        }
    }
}

data class CompletionResult(
    val awardedXp: Int,
    val newStreak: Int,
    val leveledUp: Boolean,
    val newLevel: Int
)
