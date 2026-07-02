package com.example.myapplication.ui.list

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.entity.Difficulty
import com.example.myapplication.data.entity.Habit
import com.example.myapplication.data.entity.HabitType
import com.example.myapplication.databinding.ItemHabitCardBinding
import com.example.myapplication.databinding.ItemHabitRowBinding

class HabitAdapter(
    private val onClick: (Habit) -> Unit,
    private val onLongClick: (Habit) -> Unit
) : ListAdapter<Habit, RecyclerView.ViewHolder>(DIFF) {

    var viewMode: ViewMode = ViewMode.LIST
        set(value) {
            if (field != value) {
                field = value
                notifyDataSetChanged()
            }
        }

    override fun getItemViewType(position: Int): Int = viewMode.ordinal

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == ViewMode.LIST.ordinal) {
            RowHolder(ItemHabitRowBinding.inflate(inflater, parent, false))
        } else {
            CardHolder(ItemHabitCardBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val habit = getItem(position)
        when (holder) {
            is RowHolder -> holder.bind(habit)
            is CardHolder -> holder.bind(habit)
        }
    }

    private fun bindCommon(
        habit: Habit,
        onClickView: android.view.View,
        colorStripe: android.view.View,
        emojiView: android.widget.TextView,
        titleView: android.widget.TextView,
        subtitleView: android.widget.TextView,
        typeChip: android.widget.TextView
    ) {
        val context = onClickView.context
        val color = runCatching { Color.parseColor(habit.colorHex) }.getOrDefault(Color.parseColor("#5E35B1"))
        colorStripe.setBackgroundColor(color)
        emojiView.text = habit.emoji
        titleView.text = habit.title
        val diffLabel = when (habit.difficulty) {
            Difficulty.EASY -> context.getString(R.string.difficulty_easy)
            Difficulty.MEDIUM -> context.getString(R.string.difficulty_medium)
            Difficulty.HARD -> context.getString(R.string.difficulty_hard)
        }
        val extra = when (habit.type) {
            HabitType.DAILY -> {
                if (habit.reminderHour != null && habit.reminderMinute != null) {
                    " · %02d:%02d".format(habit.reminderHour, habit.reminderMinute)
                } else ""
            }
            HabitType.WEEKLY -> " · ${habit.targetPerWeek ?: 1}×/нед"
        }
        subtitleView.text = "$diffLabel$extra"
        val typeText = when (habit.type) {
            HabitType.DAILY -> context.getString(R.string.type_daily)
            HabitType.WEEKLY -> context.getString(R.string.type_weekly)
        }
        typeChip.text = typeText
        val chipBg = typeChip.background.mutate()
        val chipColor = when (habit.type) {
            HabitType.DAILY -> Color.parseColor("#4CAF50")
            HabitType.WEEKLY -> Color.parseColor("#FF9800")
        }
        chipBg.setTint(chipColor)
        typeChip.background = chipBg
        onClickView.setOnClickListener { onClick(habit) }
        onClickView.setOnLongClickListener {
            onLongClick(habit)
            true
        }
    }

    inner class RowHolder(private val binding: ItemHabitRowBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(habit: Habit) {
            bindCommon(
                habit,
                binding.cardRoot,
                binding.colorStripe,
                binding.emojiView,
                binding.titleView,
                binding.subtitleView,
                binding.typeChip
            )
        }
    }

    inner class CardHolder(private val binding: ItemHabitCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(habit: Habit) {
            bindCommon(
                habit,
                binding.cardRoot,
                binding.colorStripe,
                binding.emojiView,
                binding.titleView,
                binding.subtitleView,
                binding.typeChip
            )
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Habit>() {
            override fun areItemsTheSame(oldItem: Habit, newItem: Habit): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Habit, newItem: Habit): Boolean =
                oldItem == newItem
        }
    }
}
