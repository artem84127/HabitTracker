package com.example.habittracker

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.habittracker.databinding.ActivityArchiveBinding
import com.example.habittracker.ui.ArchiveAdapter
import com.example.habittracker.ui.ArchiveViewModel

class ArchiveActivity : AppCompatActivity() {

    private lateinit var binding: ActivityArchiveBinding
    private lateinit var viewModel: ArchiveViewModel
    private lateinit var archiveAdapter: ArchiveAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArchiveBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ArchiveViewModel::class.java]

        setupToolbar()
        setupRecyclerView()

        // ИЗМЕНЕНИЯ ЗДЕСЬ
        viewModel.archivedHabits.observe(this) { habits ->
            if (habits.isNullOrEmpty()) {
                binding.recyclerViewArchive.visibility = View.GONE
                binding.emptyStateArchiveContainer.visibility = View.VISIBLE
            } else {
                binding.recyclerViewArchive.visibility = View.VISIBLE
                binding.emptyStateArchiveContainer.visibility = View.GONE
                archiveAdapter.setData(habits)
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbarArchive.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        archiveAdapter = ArchiveAdapter(viewModel)
        binding.recyclerViewArchive.apply {
            adapter = archiveAdapter
            layoutManager = LinearLayoutManager(this@ArchiveActivity)
        }
    }
}