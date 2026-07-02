package com.example.myapplication.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.HabitRepository
import com.example.myapplication.data.entity.Difficulty
import com.example.myapplication.data.entity.Habit
import com.example.myapplication.data.entity.HabitType
import com.example.myapplication.util.ColorPalette
import com.example.myapplication.util.EmojiCatalog
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HabitFormState(
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    val type: HabitType = HabitType.DAILY,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val colorHex: String = ColorPalette.default().hex,
    val emoji: String = EmojiCatalog.default(),
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val targetPerWeek: Int = 3,
    val isEditing: Boolean = false,
    val titleError: Boolean = false,
    val loaded: Boolean = false
)

class HabitEditViewModel(
    private val repository: HabitRepository,
    private val editingId: Long
) : ViewModel() {

    private val _state = MutableStateFlow(HabitFormState())
    val state: StateFlow<HabitFormState> = _state.asStateFlow()

    private val _finish = Channel<Unit>(Channel.BUFFERED)
    val finish = _finish.receiveAsFlow()

    init {
        if (editingId > 0) {
            viewModelScope.launch {
                repository.getHabit(editingId)?.let { habit ->
                    _state.value = HabitFormState(
                        id = habit.id,
                        title = habit.title,
                        description = habit.description,
                        type = habit.type,
                        difficulty = habit.difficulty,
                        colorHex = habit.colorHex,
                        emoji = habit.emoji,
                        reminderEnabled = habit.reminderHour != null,
                        reminderHour = habit.reminderHour ?: 8,
                        reminderMinute = habit.reminderMinute ?: 0,
                        targetPerWeek = habit.targetPerWeek ?: 3,
                        isEditing = true,
                        loaded = true
                    )
                }
            }
        } else {
            _state.value = _state.value.copy(loaded = true)
        }
    }

    fun onTitle(text: String) = _state.update { it.copy(title = text, titleError = false) }
    fun onDescription(text: String) = _state.update { it.copy(description = text) }
    fun onType(type: HabitType) = _state.update { if (it.isEditing) it else it.copy(type = type) }
    fun onDifficulty(d: Difficulty) = _state.update { it.copy(difficulty = d) }
    fun onColor(hex: String) = _state.update { it.copy(colorHex = hex) }
    fun onEmoji(e: String) = _state.update { it.copy(emoji = e) }
    fun onReminderEnabled(enabled: Boolean) = _state.update { it.copy(reminderEnabled = enabled) }
    fun onReminderTime(hour: Int, minute: Int) =
        _state.update { it.copy(reminderHour = hour, reminderMinute = minute) }
    fun onWeeklyTarget(value: Int) = _state.update { it.copy(targetPerWeek = value) }

    fun save() {
        val s = _state.value
        if (s.title.isBlank()) {
            _state.update { it.copy(titleError = true) }
            return
        }
        viewModelScope.launch {
            val createdAt = if (s.id == 0L) System.currentTimeMillis()
            else repository.getHabit(s.id)?.createdAt ?: System.currentTimeMillis()
            val habit = Habit(
                id = s.id,
                title = s.title.trim(),
                description = s.description.trim(),
                type = s.type,
                difficulty = s.difficulty,
                colorHex = s.colorHex,
                emoji = s.emoji,
                createdAt = createdAt,
                reminderHour = if (s.type == HabitType.DAILY && s.reminderEnabled) s.reminderHour else null,
                reminderMinute = if (s.type == HabitType.DAILY && s.reminderEnabled) s.reminderMinute else null,
                targetPerWeek = if (s.type == HabitType.WEEKLY) s.targetPerWeek else null
            )
            if (s.isEditing) repository.updateHabit(habit) else repository.addHabit(habit)
            _finish.send(Unit)
        }
    }

    class Factory(
        private val repository: HabitRepository,
        private val editingId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HabitEditViewModel(repository, editingId) as T
        }
    }
}
