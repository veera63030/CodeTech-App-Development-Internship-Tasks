package com.ridesharing.app.ui.history

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.ridesharing.app.databinding.ActivityRideHistoryBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RideHistoryActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRideHistoryBinding
    private val viewModel: RideHistoryViewModel by viewModels()
    private lateinit var adapter: RideHistoryAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRideHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        observeViewModel()
        
        viewModel.loadRideHistory()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Ride History"
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
    
    private fun setupRecyclerView() {
        adapter = RideHistoryAdapter { ride ->
            // Handle ride item click - show details
        }
        
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(this@RideHistoryActivity)
            adapter = this@RideHistoryActivity.adapter
        }
    }
    
    private fun observeViewModel() {
        viewModel.rides.observe(this) { rides ->
            if (rides.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.rvHistory.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.rvHistory.visibility = View.VISIBLE
                adapter.submitList(rides)
            }
        }
        
        viewModel.loadingState.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }
}
