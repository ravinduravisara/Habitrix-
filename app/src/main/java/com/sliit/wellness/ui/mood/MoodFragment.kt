package com.sliit.wellness.ui.mood

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.sliit.wellness.R
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.MoodRepository
import com.sliit.wellness.databinding.FragmentMoodBinding
import com.sliit.wellness.domain.GetMoodTrendDay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MoodFragment : Fragment() {
    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    private lateinit var repo: MoodRepository
    private lateinit var adapter: MoodAdapter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        repo = MoodRepository.getInstance(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d("MoodFragment", "onViewCreated start")
        adapter = MoodAdapter()
        binding.moodRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.moodRecycler.adapter = adapter

        // Swipe-to-refresh: reload list
        binding.swipeRefresh.setOnRefreshListener {
            Log.d("MoodFragment", "Swipe refresh triggered")
            updateDailyTrendChart()
            refresh()
        }

        // FAB click -> add mood
        binding.btnAddMood.setOnClickListener {
            Log.d("MoodFragment", "Add Mood button clicked")
            MoodEntryDialog { emoji, note ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val inserted = repo.addAsync(emoji, note)
                    Log.d("MoodFragment", "Mood added id=${inserted.id}; total=${repo.getCount()}")
                    // Manual fallback refresh in case Flow emission is delayed
                    val listNow = repo.getAll()
                    adapter.submitList(listNow)
                    val isEmpty = listNow.isEmpty()
                    binding.moodEmptyContainer.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    binding.moodRecycler.visibility = if (isEmpty) View.GONE else View.VISIBLE
                    updateDailyTrendChart()
                    Toast.makeText(requireContext(), "Mood added", Toast.LENGTH_SHORT).show()
                }
            }.show(childFragmentManager, "addMood")
        }

        // Hide / show FAB on scroll
        binding.moodRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 8 && binding.btnAddMood.isExtended) {
                    binding.btnAddMood.shrink()
                } else if (dy < -8 && !binding.btnAddMood.isExtended) {
                    binding.btnAddMood.extend()
                }
            }
        })

        // Observe moods reactively
        viewLifecycleOwner.lifecycleScope.launch {
            repo.observeAll().collectLatest { data ->
                adapter.submitList(data)
                val isEmpty = data.isEmpty()
                binding.moodEmptyContainer.visibility = if (isEmpty) View.VISIBLE else View.GONE
                binding.moodRecycler.visibility = if (isEmpty) View.GONE else View.VISIBLE
                updateDailyTrendChart()
            }
        }

        binding.moodEmptyCta.setOnClickListener { binding.btnAddMood.performClick() }

        refresh()
    }

    private fun refresh() {
        try {
            // Only stop refresher; reactive flow handles list
            binding.swipeRefresh.isRefreshing = false
        } catch (e: Exception) {
            Log.e("MoodFragment", "Error refreshing moods", e)
            Toast.makeText(requireContext(), "Failed to load moods", Toast.LENGTH_SHORT).show()
        } finally {
            if (binding.swipeRefresh.isRefreshing) binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun updateDailyTrendChart() {
        val trend = GetMoodTrendDay(repo).invoke()
        val hasData = trend.values.any { it > 0 }
        val chart = binding.dailyMoodChart
        if (!hasData) {
            binding.dailyMoodTrendEmpty.visibility = View.VISIBLE
            chart.visibility = View.GONE
            return
        } else {
            binding.dailyMoodTrendEmpty.visibility = View.GONE
            chart.visibility = View.VISIBLE
        }
        val entries = trend.entries.map { (seg, value) -> BarEntry(seg.toFloat(), value.toFloat()) }
        val dataSet = BarDataSet(entries, getString(R.string.daily_mood_segments)).apply {
            color = 0xFFFF7EAA.toInt()
            valueTextSize = 9f
        }
        chart.apply {
            data = BarData(dataSet).apply { barWidth = 0.6f }
            description.isEnabled = false
            axisRight.isEnabled = false
            legend.isEnabled = false
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            xAxis.axisMinimum = 1f
            xAxis.axisMaximum = 5f
            xAxis.setDrawGridLines(false)
            xAxis.valueFormatter = object : ValueFormatter() {
                private val segs = arrayOf("0-5","6-11","12-15","16-19","20-23")
                override fun getFormattedValue(value: Float): String {
                    val idx = (value.toInt() - 1).coerceIn(0,4)
                    return segs[idx]
                }
            }
            axisLeft.axisMinimum = 0f
            axisLeft.granularity = 1f
            axisLeft.setDrawGridLines(true)
            setFitBars(true)
            animateY(400)
            invalidate()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.mood_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when(item.itemId) {
        R.id.action_add_mood -> { binding.btnAddMood.performClick(); true }
        else -> super.onOptionsItemSelected(item)
    }
}
