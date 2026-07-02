package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myapplication.data.entity.Completion
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {
    @Insert
    suspend fun insert(completion: Completion): Long

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY completedAt DESC")
    fun observeForHabit(habitId: Long): Flow<List<Completion>>

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY completedAt DESC")
    suspend fun getForHabit(habitId: Long): List<Completion>

    @Query("SELECT COUNT(*) FROM completions WHERE habitId = :habitId")
    suspend fun countForHabit(habitId: Long): Int

    @Query("SELECT COUNT(*) FROM completions")
    fun observeTotal(): Flow<Int>

    @Query("SELECT COUNT(*) FROM completions")
    suspend fun total(): Int

    @Query("SELECT COUNT(*) FROM completions WHERE habitId = :habitId AND completedAt >= :fromMillis")
    suspend fun countForHabitSince(habitId: Long, fromMillis: Long): Int

    @Query("DELETE FROM completions WHERE habitId = :habitId")
    suspend fun deleteForHabit(habitId: Long)
}
