package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapplication.data.entity.CharacterState
import com.example.myapplication.data.entity.Completion
import com.example.myapplication.data.entity.Habit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Habit::class, Completion::class, CharacterState::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun completionDao(): CompletionDao
    abstract fun characterDao(): CharacterDao

    companion object {
        @Volatile
        private var instance: HabitDatabase? = null

        fun getInstance(context: Context): HabitDatabase {
            return instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }
        }

        private fun build(context: Context): HabitDatabase {
            return Room.databaseBuilder(context, HabitDatabase::class.java, "habit_quest.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        db.execSQL("INSERT INTO character_state (id, xp) VALUES (1, 0)")
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                .also { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        if (database.characterDao().get() == null) {
                            database.characterDao().upsert(CharacterState(id = 1, xp = 0))
                        }
                    }
                }
        }
    }
}
