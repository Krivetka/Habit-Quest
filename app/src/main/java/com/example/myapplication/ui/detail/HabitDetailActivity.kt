package com.example.myapplication.ui.detail

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapplication.R
import com.example.myapplication.data.entity.Difficulty
import com.example.myapplication.data.entity.Habit
import com.example.myapplication.data.entity.HabitType
import com.example.myapplication.databinding.ActivityHabitDetailBinding
import com.example.myapplication.ui.common.RepositoryProvider
import com.example.myapplication.ui.edit.HabitEditActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class HabitDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHabitDetailBinding

    private val habitId: Long by lazy { intent.getLongExtra(EXTRA_HABIT_ID, -1L) }

    private val viewModel: HabitDetailViewModel by viewModels {
        HabitDetailViewModel.Factory(RepositoryProvider.get(this), habitId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHabitDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.fabComplete.setOnClickListener { viewModel.complete() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        state.habit?.let { render(it, state) }
                    }
                }
                launch {
                    viewModel.rewards.collect { result ->
                        val text = getString(R.string.snack_awarded, result.awardedXp, result.newStreak)
                        Snackbar.make(binding.root, text, Snackbar.LENGTH_SHORT).show()
                        if (result.leveledUp) {
                            Snackbar.make(
                                binding.root,
                                getString(R.string.snack_level_up, result.newLevel),
                                Snackbar.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }
    }

    private fun render(habit: Habit, state: HabitDetailState) {
        supportActionBar?.title = habit.title
        binding.titleView.text = habit.title
        binding.descriptionView.text = habit.description.ifBlank { "—" }
        binding.emojiView.text = habit.emoji
        val color = runCatching { Color.parseColor(habit.colorHex) }.getOrDefault(Color.parseColor("#5E35B1"))
        binding.colorStripe.setBackgroundColor(color)

        bindRow(binding.rowType.root, getString(R.string.label_type), when (habit.type) {
            HabitType.DAILY -> getString(R.string.type_daily)
            HabitType.WEEKLY -> getString(R.string.type_weekly)
        })
        bindRow(binding.rowDifficulty.root, getString(R.string.label_difficulty), when (habit.difficulty) {
            Difficulty.EASY -> getString(R.string.difficulty_easy)
            Difficulty.MEDIUM -> getString(R.string.difficulty_medium)
            Difficulty.HARD -> getString(R.string.difficulty_hard)
        })
        val specificLabel: String
        val specificValue: String
        when (habit.type) {
            HabitType.DAILY -> {
                specificLabel = getString(R.string.label_reminder)
                specificValue = if (habit.reminderHour != null && habit.reminderMinute != null) {
                    "%02d:%02d".format(habit.reminderHour, habit.reminderMinute)
                } else getString(R.string.label_reminder_none)
            }
            HabitType.WEEKLY -> {
                specificLabel = getString(R.string.label_target_per_week)
                specificValue = getString(R.string.label_target_per_week_value, habit.targetPerWeek ?: 1)
            }
        }
        bindRow(binding.rowTypeSpecific.root, specificLabel, specificValue)
        bindRow(binding.rowStreak.root, getString(R.string.label_current_streak),
            getString(R.string.label_current_streak_value, state.currentStreak))
        bindRow(binding.rowBestStreak.root, getString(R.string.label_best_streak),
            getString(R.string.label_best_streak_value, state.bestStreak))
        bindRow(binding.rowTotal.root, getString(R.string.label_completions_total), state.totalCompletions.toString())
        bindRow(binding.rowWeek.root, getString(R.string.label_completions_week), state.weekCompletions.toString())
    }

    private fun bindRow(root: android.view.View, label: String, value: String) {
        root.findViewById<android.widget.TextView>(R.id.labelView).text = label
        root.findViewById<android.widget.TextView>(R.id.valueView).text = value
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_edit -> {
                startActivity(HabitEditActivity.intent(this, habitId))
                true
            }
            R.id.action_delete -> {
                AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_msg)
                    .setNegativeButton(R.string.action_cancel, null)
                    .setPositiveButton(R.string.action_delete) { _, _ ->
                        viewModel.delete { finish() }
                    }
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        private const val EXTRA_HABIT_ID = "extra_habit_id"

        fun intent(context: Context, habitId: Long): Intent =
            Intent(context, HabitDetailActivity::class.java).putExtra(EXTRA_HABIT_ID, habitId)
    }
}
