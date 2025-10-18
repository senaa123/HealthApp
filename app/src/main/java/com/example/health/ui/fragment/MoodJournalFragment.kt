package com.example.health.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.health.R
import com.example.health.ui.adapter.MoodAdapter
import com.example.health.ui.dialog.MoodEntryDialog
import com.example.health.model.MoodEntry
import com.example.health.ui.viewmodel.MoodViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MoodJournalFragment : Fragment() {
    
    private lateinit var moodViewModel: MoodViewModel
    private lateinit var moodAdapter: MoodAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateText: TextView
    private lateinit var fabAddMood: FloatingActionButton
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_journal, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews(view)
        setupViewModel()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }
    
    private fun setupViews(view: View) {
        recyclerView = view.findViewById(R.id.recyclerViewMoodEntries)
        emptyStateText = view.findViewById(R.id.textEmptyState)
        fabAddMood = view.findViewById(R.id.fabAddMood)
    }
    
    private fun setupViewModel() {
        moodViewModel = ViewModelProvider(this)[MoodViewModel::class.java]
    }
    
    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(
            moodEntries = emptyList(),
            onEditClick = { moodEntry ->
                showMoodEntryDialog(moodEntry)
            },
            onDeleteClick = { moodEntry ->
                moodViewModel.deleteMoodEntry(moodEntry.id)
            }
        )
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodAdapter
        }
    }
    
    private fun setupFab() {
        fabAddMood.setOnClickListener {
            showMoodEntryDialog()
        }
    }
    
    private fun observeViewModel() {
        moodViewModel.moodEntries.observe(viewLifecycleOwner) { moodEntries ->
            moodAdapter.updateMoodEntries(moodEntries)
            updateEmptyState(moodEntries.isEmpty())
        }
    }
    
    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            emptyStateText.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyStateText.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }
    
    private fun showMoodEntryDialog(moodEntry: MoodEntry? = null) {
        val dialog = MoodEntryDialog.newInstance(moodEntry)
        dialog.setOnSaveListener { entry ->
            if (moodEntry != null) {
                // Update existing entry
                moodViewModel.updateMoodEntry(entry)
            } else {
                // Add new entry
                moodViewModel.addMoodEntry(entry.emoji, entry.note)
            }
        }
        dialog.show(parentFragmentManager, "MoodEntryDialog")
    }
}

