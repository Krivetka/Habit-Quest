package com.example.myapplication.ui.edit

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapplication.R
import com.example.myapplication.data.entity.Difficulty
import com.example.myapplication.data.entity.HabitType
import com.example.myapplication.databinding.ActivityHabitEditBinding
import com.example.myapplication.ui.common.RepositoryProvider
import com.example.myapplication.util.ColorPalette
import com.example.myapplication.util.EmojiCatalog
import kotlinx.coroutines.launch

class HabitEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHabitEditBinding

    private val editingId: Long by lazy { intent.getLongExtra(EXTRA_HABIT_ID, -1L) }

    private val viewModel: HabitEditViewModel by viewModels {
        HabitEditViewModel.Factory(RepositoryProvider.get(this), editingId)
    }

    private val colorViews = mutableMapOf<String, View>()
    private val emojiViews = mutableMapOf<String, TextView>()
    private var suppressTextEvents = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHabitEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (editingId > 0) getString(R.string.title_edit_habit)
        else getString(R.string.title_new_habit)

        buildColorSwatches()
        buildEmojiRow()

        binding.titleInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (!suppressTextEvents) viewModel.onTitle(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        })
        binding.descriptionInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (!suppressTextEvents) viewModel.onDescription(s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        })
        binding.typeGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.typeDaily -> viewModel.onType(HabitType.DAILY)
                R.id.typeWeekly -> viewModel.onType(HabitType.WEEKLY)
            }
        }
        binding.difficultyGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.difficultyEasy -> viewModel.onDifficulty(Difficulty.EASY)
                R.id.difficultyMedium -> viewModel.onDifficulty(Difficulty.MEDIUM)
                R.id.difficultyHard -> viewModel.onDifficulty(Difficulty.HARD)
            }
        }
        binding.reminderCheck.setOnCheckedChangeListener { _, checked ->
            viewModel.onReminderEnabled(checked)
        }
        binding.reminderTime.setOnClickListener {
            val s = viewModel.state.value
            TimePickerDialog(this, { _, h, m ->
                viewModel.onReminderTime(h, m)
            }, s.reminderHour, s.reminderMinute, true).show()
        }
        binding.weeklyPicker.minValue = 1
        binding.weeklyPicker.maxValue = 7
        binding.weeklyPicker.setOnValueChangedListener { _, _, newVal ->
            viewModel.onWeeklyTarget(newVal)
        }
        binding.saveButton.setOnClickListener { viewModel.save() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { render(it) }
                }
                launch {
                    viewModel.finish.collect { finish() }
                }
            }
        }
    }

    private fun render(state: HabitFormState) {
        if (!state.loaded) return
        if (binding.titleInput.text?.toString() != state.title) {
            suppressTextEvents = true
            binding.titleInput.setText(state.title)
            binding.titleInput.setSelection(state.title.length)
            suppressTextEvents = false
        }
        if (binding.descriptionInput.text?.toString() != state.description) {
            suppressTextEvents = true
            binding.descriptionInput.setText(state.description)
            suppressTextEvents = false
        }
        binding.titleInput.error = if (state.titleError) getString(R.string.error_title_empty) else null

        val targetTypeId = if (state.type == HabitType.DAILY) R.id.typeDaily else R.id.typeWeekly
        if (binding.typeGroup.checkedRadioButtonId != targetTypeId) {
            binding.typeGroup.check(targetTypeId)
        }
        binding.typeDaily.isEnabled = !state.isEditing
        binding.typeWeekly.isEnabled = !state.isEditing

        val targetDiffId = when (state.difficulty) {
            Difficulty.EASY -> R.id.difficultyEasy
            Difficulty.MEDIUM -> R.id.difficultyMedium
            Difficulty.HARD -> R.id.difficultyHard
        }
        if (binding.difficultyGroup.checkedRadioButtonId != targetDiffId) {
            binding.difficultyGroup.check(targetDiffId)
        }

        colorViews.forEach { (hex, view) -> view.isSelected = hex == state.colorHex }
        emojiViews.forEach { (emoji, view) ->
            view.alpha = if (emoji == state.emoji) 1f else 0.35f
        }

        binding.dailySection.visibility = if (state.type == HabitType.DAILY) View.VISIBLE else View.GONE
        binding.weeklySection.visibility = if (state.type == HabitType.WEEKLY) View.VISIBLE else View.GONE

        binding.reminderCheck.isChecked = state.reminderEnabled
        binding.reminderTime.text = "%02d:%02d".format(state.reminderHour, state.reminderMinute)
        binding.reminderTime.isEnabled = state.reminderEnabled

        if (binding.weeklyPicker.value != state.targetPerWeek) {
            binding.weeklyPicker.value = state.targetPerWeek
        }
    }

    private fun buildColorSwatches() {
        binding.colorRow.removeAllViews()
        ColorPalette.swatches.forEach { swatch ->
            val size = dp(44)
            val margin = dp(6)
            val view = View(this)
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(swatch.hex))
            }
            view.background = bg
            val ring = resources.getDrawable(R.drawable.bg_color_swatch, theme)
            val container = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(size + dp(8), size + dp(8)).apply {
                    marginStart = margin
                    marginEnd = margin
                }
                gravity = Gravity.CENTER
                background = ring
            }
            val inner = LinearLayout.LayoutParams(size, size)
            container.addView(view, inner)
            container.setOnClickListener { viewModel.onColor(swatch.hex) }
            colorViews[swatch.hex] = container
            binding.colorRow.addView(container)
        }
    }

    private fun buildEmojiRow() {
        binding.emojiRow.removeAllViews()
        EmojiCatalog.all.forEach { emoji ->
            val tv = TextView(this).apply {
                text = emoji
                textSize = 26f
                gravity = Gravity.CENTER
                val size = dp(48)
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    marginStart = dp(6)
                    marginEnd = dp(6)
                }
                setBackgroundResource(R.drawable.bg_habit_emoji)
                setOnClickListener { viewModel.onEmoji(emoji) }
            }
            emojiViews[emoji] = tv
            binding.emojiRow.addView(tv)
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    companion object {
        private const val EXTRA_HABIT_ID = "extra_habit_id"

        fun intent(context: Context, habitId: Long): Intent =
            Intent(context, HabitEditActivity::class.java).putExtra(EXTRA_HABIT_ID, habitId)
    }
}
