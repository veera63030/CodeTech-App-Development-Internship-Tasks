package com.ridesharing.app.ui.driver.earnings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ridesharing.app.databinding.ActivityEarningsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EarningsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEarningsBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEarningsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Earnings"
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
        
        binding.tvTodayEarnings.text = "$0.00"
        binding.tvWeekEarnings.text = "$0.00"
        binding.tvMonthEarnings.text = "$0.00"
        binding.tvTotalEarnings.text = "$0.00"
    }
}
