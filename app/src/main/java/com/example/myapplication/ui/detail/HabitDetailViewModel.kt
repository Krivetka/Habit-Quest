package com.example.myapplication.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.CompletionResult
import com.example.myapplication.data.HabitRepository
import com.example.myapplication.data.entity.Habit
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitDetailState(
    val habit: Habit? = null,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val weekCompletions: Int = 0
)

class HabitDetailViewModel(
    private val repository: HabitRepository,
    private val habitId: Long
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0L)

    private val statsFlow = repository.observeCompletions(habitId)

    val state: StateFlow<HabitDetailState> = combine(
        repository.observeHabit(habitId),
        statsFlow,
        refreshTrigger
    ) { habit, completions, _ ->
        val timestamps = completions.map { it.completedAt }
        val current = com.example.myapplication.util.StreakCalculator.currentStreak(timestamps)
        val best = com.example.myapplication.util.StreakCalculator.bestStreak(timestamps)
        val weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        val week = timestamps.count { it >= weekAgo }
        HabitDetailState(
            habit = habit,
            currentStreak = current,
            bestStreak = best,
            totalCompletions = timestamps.size,
            weekCompletions = week
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitDetailState())

    private val _rewards = Channel<CompletionResult>(Channel.BUFFERED)
    val rewards = _rewards.receiveAsFlow()

    fun complete() {
        val habit = state.value.habit ?: return
        viewModelScope.launch {
            val result = repository.markCompleted(habit)
            _rewards.send(result)
            refreshTrigger.value = System.currentTimeMillis()
        }
    }

    fun delete(onDone: () -> Unit) {
        val habit = state.value.habit ?: return onDone()
        viewModelScope.launch {
            repository.deleteHabit(habit)
            onDone()
        }
    }

    class Factory(
        private val repository: HabitRepository,
        private val habitId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HabitDetailViewModel(repository, habitId) as T
        }
    }
}
