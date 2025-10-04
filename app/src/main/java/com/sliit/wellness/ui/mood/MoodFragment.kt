package com.sliit.wellness.ui.mood

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sliit.wellness.data.prefs.PrefStore
import com.sliit.wellness.data.repo.MoodRepository
import com.sliit.wellness.databinding.FragmentMoodBinding

class MoodFragment : Fragment() {
    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    private lateinit var repo: MoodRepository
    private lateinit var adapter: MoodAdapter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        repo = MoodRepository(PrefStore(context))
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
            refresh()
        }

        // FAB click -> add mood
        binding.btnAddMood.setOnClickListener {
            Log.d("MoodFragment", "Add Mood button clicked")
            MoodEntryDialog { emoji, note ->
                Log.d("MoodFragment", "Adding mood entry: $emoji note=$note")
                repo.add(emoji, note)
                Toast.makeText(requireContext(), "Mood added", Toast.LENGTH_SHORT).show()
                refresh()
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

        refresh()
    }

    private fun refresh() {
        try {
            Log.d("MoodFragment", "Refreshing list")
            val data = repo.getAll()
            Log.d("MoodFragment", "Loaded mood entries count=${data.size}")
            adapter.submitList(data)
            val isEmpty = data.isEmpty()
            binding.moodEmptyContainer.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.moodRecycler.visibility = if (isEmpty) View.GONE else View.VISIBLE
        } catch (e: Exception) {
            Log.e("MoodFragment", "Error refreshing moods", e)
            Toast.makeText(requireContext(), "Failed to load moods", Toast.LENGTH_SHORT).show()
        } finally {
            // Always stop the refresh spinner if active
            if (binding.swipeRefresh.isRefreshing) binding.swipeRefresh.isRefreshing = false
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
