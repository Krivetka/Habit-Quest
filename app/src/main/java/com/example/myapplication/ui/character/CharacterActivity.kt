package com.example.myapplication.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapplication.R
import com.example.myapplication.databinding.ActivityCharacterBinding
import com.example.myapplication.databinding.ItemAchievementBinding
import com.example.myapplication.ui.common.RepositoryProvider
import com.example.myapplication.util.AchievementCatalog
import kotlinx.coroutines.launch

class CharacterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCharacterBinding

    private val viewModel: CharacterViewModel by viewModels {
        CharacterViewModel.Factory(RepositoryProvider.get(this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCharacterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::render)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun render(state: CharacterScreenState) {
        binding.levelText.text = getString(R.string.character_level, state.character.level)
        binding.xpText.text = getString(R.string.character_xp_progress, state.character.xpToNextLevel)
        binding.xpProgress.progress = state.character.xpInCurrentLevel
        binding.statHabitsCount.text = state.habitsCount.toString()
        binding.statCompletions.text = state.totalCompletions.toString()

        val unlocked = AchievementCatalog.unlocked(state.totalCompletions, state.character.level)
        binding.achievementsContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        AchievementCatalog.all.forEach { ach ->
            val itemBinding = ItemAchievementBinding.inflate(inflater, binding.achievementsContainer, false)
            itemBinding.achievementEmoji.text = ach.emoji
            itemBinding.achievementTitle.text = ach.title
            itemBinding.achievementDescription.text = ach.description
            val isUnlocked = unlocked.any { it.id == ach.id }
            itemBinding.achievementStatus.text = if (isUnlocked) "✓" else "🔒"
            itemBinding.root.alpha = if (isUnlocked) 1f else 0.4f
            binding.achievementsContainer.addView(itemBinding.root)
        }
    }
}
