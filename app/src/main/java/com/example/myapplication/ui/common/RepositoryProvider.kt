package com.example.myapplication.ui.common

import android.content.Context
import com.example.myapplication.data.HabitRepository

object RepositoryProvider {
    fun get(context: Context): HabitRepository = HabitRepository.getInstance(context)
}
