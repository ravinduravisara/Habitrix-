package com.sliit.wellness.ui.hydration

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.sliit.wellness.R
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.databinding.FragmentHydrationBinding
import com.sliit.wellness.reminder.ReminderScheduler

class HydrationFragment : Fragment() {
    private var _binding: FragmentHydrationBinding? = null
    private val binding get() = _binding!!
    private lateinit var repo: HydrationRepository

    override fun onAttach(context: Context) {
        super.onAttach(context)
        repo = HydrationRepository(PrefStore(context))
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHydrationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        refresh()
        binding.btnAdd250.setOnClickListener {
            repo.add(250)
            refresh()
        }
        binding.btnSetGoal.setOnClickListener { showNumberDialog(R.string.hydration_goal_prompt) { goal -> repo.setGoal(goal); refresh() } }
        binding.btnSetInterval.setOnClickListener { showNumberDialog(R.string.hydration_interval_prompt) { hrs -> repo.setIntervalHours(hrs); Toast.makeText(requireContext(), getString(R.string.hydration_saved), Toast.LENGTH_SHORT).show() } }
        binding.btnSchedule.setOnClickListener {
            ReminderScheduler.scheduleHydration(requireContext(), repo.getIntervalHours().toLong())
            Toast.makeText(requireContext(), getString(R.string.hydration_saved), Toast.LENGTH_SHORT).show()
        }
    }

    private fun showNumberDialog(msgRes: Int, onValue: (Int) -> Unit) {
        val input = EditText(requireContext())
        input.inputType = InputType.TYPE_CLASS_NUMBER
        AlertDialog.Builder(requireContext())
            .setMessage(getString(msgRes))
            .setView(input)
            .setPositiveButton(R.string.action_save) { _, _ ->
                val v = input.text.toString().toIntOrNull()
                if (v == null || v <= 0) {
                    Toast.makeText(requireContext(), getString(R.string.hydration_invalid_input), Toast.LENGTH_SHORT).show()
                } else onValue(v)
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun refresh() {
        val goal = repo.getGoal()
        val today = repo.getToday()
        binding.txtHydrationProgress.text = getString(R.string.hydration_progress_fmt, today, goal)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

