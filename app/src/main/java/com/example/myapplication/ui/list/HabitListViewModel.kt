package com.example.myapplication.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.HabitRepository
import com.example.myapplication.data.entity.CharacterState
import com.example.myapplication.data.entity.Habit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitListState(
    val habits: List<Habit> = emptyList(),
    val character: CharacterState = CharacterState(),
    val totalCompletions: Int = 0
)

class HabitListViewModel(private val repository: HabitRepository) : ViewModel() {

    val state: StateFlow<HabitListState> = combine(
        repository.habits,
        repository.character,
        repository.totalCompletions
    ) { habits, character, total ->
        HabitListState(habits, character, total)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitListState())

    private val _viewMode = MutableStateFlow(ViewMode.LIST)
    val viewMode: StateFlow<ViewMode> = _viewMode

    fun toggleViewMode() {
        _viewMode.value = if (_viewMode.value == ViewMode.LIST) ViewMode.GRID else ViewMode.LIST
    }

    fun delete(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    class Factory(private val repository: HabitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HabitListViewModel(repository) as T
        }
    }
}

enum class ViewMode { LIST, GRID }
