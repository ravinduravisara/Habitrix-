package com.sliit.wellness.ui.habits

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.sliit.wellness.R
import com.sliit.wellness.data.model.Habit
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.HabitRepository
import com.sliit.wellness.databinding.FragmentHabitsBinding
import com.sliit.wellness.utils.HabitDailyReset
import com.sliit.wellness.utils.WidgetUpdater

class HabitsFragment : Fragment() {
    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    private lateinit var repo: HabitRepository
    private lateinit var adapter: HabitAdapter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        repo = HabitRepository.getInstance(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.habits_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_add_habit -> { openAddDialog(); true }
        else -> super.onOptionsItemSelected(item)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d(TAG, "onViewCreated")
        adapter = HabitAdapter(
            onIncrement = { habit ->
                repo.incrementToday(habit.id)
                refresh()
            },
            onDelete = { habit -> confirmDelete(habit) },
            onEdit = { habit -> openEditDialog(habit) }
        )
        binding.habitsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.habitsRecycler.adapter = adapter
        binding.fabAddHabit.setOnClickListener { openAddDialog() }

        // Daily reset before loading
        HabitDailyReset.resetIfNeeded(requireContext(), repo, PrefStore(requireContext()))

        refresh()
    }

    private fun openAddDialog() {
        AddEditHabitDialog { title, target ->
            repo.create(title, target)
            Toast.makeText(requireContext(), "Habit added", Toast.LENGTH_SHORT).show()
            WidgetUpdater.refreshHabitSummary(requireContext())
            refresh()
        }.show(childFragmentManager, "addHabit")
    }

    private fun openEditDialog(habit: Habit) {
        AddEditHabitDialog(existing = habit) { title, target ->
            val updated = habit.copy(
                title = title,
                targetPerDay = target,
                completionsToday = if (target > 0) habit.completionsToday.coerceAtMost(target) else habit.completionsToday
            )
            repo.upsert(updated)
            Toast.makeText(requireContext(), getString(R.string.habit_edit), Toast.LENGTH_SHORT).show()
            WidgetUpdater.refreshHabitSummary(requireContext())
            refresh()
        }.show(childFragmentManager, "editHabit")
    }

    private fun confirmDelete(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.habit_delete_title))
            .setMessage(getString(R.string.habit_delete_message))
            .setPositiveButton(R.string.habit_delete) { _, _ ->
                repo.delete(habit.id)
                Toast.makeText(requireContext(), getString(R.string.habit_delete), Toast.LENGTH_SHORT).show()
                WidgetUpdater.refreshHabitSummary(requireContext())
                refresh()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun refresh() {
        val data = repo.getAll()
        Log.d(TAG, "Habits count=${data.size}")
        adapter.submitList(data)
        val empty = data.isEmpty()
        binding.habitsEmpty.visibility = if (empty) View.VISIBLE else View.GONE
        binding.habitsRecycler.visibility = if (empty) View.GONE else View.VISIBLE

        val totalTarget = data.sumOf { it.targetPerDay.coerceAtLeast(0) }
        val totalDone = data.sumOf { it.completionsToday.coerceAtMost(it.targetPerDay) }
        val percent = if (totalTarget > 0) (totalDone * 100 / totalTarget) else 0

        binding.dailyProgressContainer.visibility = if (empty) View.GONE else View.VISIBLE
        if (!empty) {
            binding.dailyProgressText.text = getString(
                R.string.habits_daily_progress_fmt,
                totalDone,
                totalTarget
            )
            binding.dailyProgressPercent.text = getString(
                R.string.habits_daily_progress_percent_fmt,
                percent
            )
            binding.dailyProgressIndicator.setProgressCompat(percent, true)
        } else {
            binding.dailyProgressIndicator.setProgressCompat(0, false)
            binding.dailyProgressText.text = getString(R.string.habits_daily_progress_fmt, 0, 0)
            binding.dailyProgressPercent.text = getString(R.string.habits_daily_progress_percent_fmt, 0)
        }

        // Update widget each refresh for accuracy
        WidgetUpdater.refreshHabitSummary(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object { private const val TAG = "HabitsFragment" }
}
