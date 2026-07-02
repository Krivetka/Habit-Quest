package com.example.myapplication.ui.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.HabitRepository
import com.example.myapplication.data.entity.CharacterState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CharacterScreenState(
    val character: CharacterState = CharacterState(),
    val totalCompletions: Int = 0,
    val habitsCount: Int = 0
)

class CharacterViewModel(repository: HabitRepository) : ViewModel() {

    val state: StateFlow<CharacterScreenState> = combine(
        repository.character,
        repository.totalCompletions,
        repository.habits.map { it.size }
    ) { character, total, count ->
        CharacterScreenState(character, total, count)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CharacterScreenState())

    class Factory(private val repository: HabitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CharacterViewModel(repository) as T
        }
    }
}
