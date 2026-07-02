package com.example.myapplication.ui.list

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.databinding.ActivityHabitListBinding
import com.example.myapplication.ui.character.CharacterActivity
import com.example.myapplication.ui.common.RepositoryProvider
import com.example.myapplication.ui.detail.HabitDetailActivity
import com.example.myapplication.ui.edit.HabitEditActivity
import kotlinx.coroutines.launch

class HabitListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHabitListBinding
    private lateinit var adapter: HabitAdapter

    private val viewModel: HabitListViewModel by viewModels {
        HabitListViewModel.Factory(RepositoryProvider.get(this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityHabitListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyEdgeToEdgeInsets()

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.title_list)

        adapter = HabitAdapter(
            onClick = { habit ->
                startActivity(HabitDetailActivity.intent(this, habit.id))
            },
            onLongClick = { habit ->
                AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_msg)
                    .setNegativeButton(R.string.action_cancel, null)
                    .setPositiveButton(R.string.action_delete) { _, _ ->
                        viewModel.delete(habit)
                    }
                    .show()
            }
        )
        binding.habitsRecycler.adapter = adapter
        binding.habitsRecycler.layoutManager = LinearLayoutManager(this)

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, HabitEditActivity::class.java))
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        adapter.submitList(state.habits)
                        binding.emptyState.visibility =
                            if (state.habits.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                        binding.habitsRecycler.visibility =
                            if (state.habits.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
                        binding.heroLevel.text = getString(R.string.banner_level, state.character.level)
                        binding.heroXp.text = getString(
                            R.string.banner_xp,
                            state.character.xpInCurrentLevel,
                            100
                        )
                        binding.heroProgress.progress = state.character.xpInCurrentLevel
                        binding.heroCompletions.text =
                            getString(R.string.banner_completions, state.totalCompletions)
                    }
                }
                launch {
                    viewModel.viewMode.collect { mode ->
                        binding.habitsRecycler.layoutManager = when (mode) {
                            ViewMode.LIST -> LinearLayoutManager(this@HabitListActivity)
                            ViewMode.GRID -> GridLayoutManager(this@HabitListActivity, 2)
                        }
                        adapter.viewMode = mode
                        invalidateOptionsMenu()
                    }
                }
            }
        }
    }

    private fun applyEdgeToEdgeInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootLayout) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.appBar.updatePadding(top = systemBars.top)
            binding.contentContainer.updatePadding(
                left = systemBars.left,
                right = systemBars.right,
                bottom = systemBars.bottom + resources.getDimensionPixelSize(
                    android.R.dimen.thumbnail_height
                ).coerceAtMost(96)
            )
            binding.fabAdd.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = systemBars.bottom + dp(16)
                rightMargin = systemBars.right + dp(16)
                leftMargin = systemBars.left + dp(16)
            }
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_list, menu)
        val toggleItem = menu.findItem(R.id.action_toggle_view)
        toggleItem.setIcon(
            if (viewModel.viewMode.value == ViewMode.LIST) R.drawable.ic_view_grid
            else R.drawable.ic_view_list
        )
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_toggle_view -> {
                viewModel.toggleViewMode()
                true
            }
            R.id.action_character -> {
                startActivity(Intent(this, CharacterActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
