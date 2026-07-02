package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.entity.CharacterState
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query("SELECT * FROM character_state WHERE id = 1")
    fun observe(): Flow<CharacterState?>

    @Query("SELECT * FROM character_state WHERE id = 1")
    suspend fun get(): CharacterState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: CharacterState)

    @Query("UPDATE character_state SET xp = xp + :delta WHERE id = 1")
    suspend fun addXp(delta: Int)
}
