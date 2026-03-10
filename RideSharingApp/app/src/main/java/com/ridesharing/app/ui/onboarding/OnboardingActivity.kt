package com.ridesharing.app.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.ridesharing.app.R
import com.ridesharing.app.databinding.ActivityOnboardingBinding
import com.ridesharing.app.ui.auth.AuthActivity
import com.ridesharing.app.utils.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var adapter: OnboardingAdapter
    
    @Inject
    lateinit var preferenceManager: PreferenceManager
    
    private val onboardingItems = listOf(
        OnboardingItem(
            R.drawable.ic_location,
            "Find Rides Nearby",
            "Connect with drivers near you in seconds"
        ),
        OnboardingItem(
            R.drawable.ic_notification,
            "Track Your Ride",
            "Real-time tracking and estimated arrival time"
        ),
        OnboardingItem(
            R.drawable.ic_location,
            "Safe & Secure",
            "Verified drivers and secure payment options"
        )
    )
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupViewPager()
        setupListeners()
    }
    
    private fun setupViewPager() {
        adapter = OnboardingAdapter(onboardingItems)
        binding.viewPager.adapter = adapter
        binding.dotsIndicator.setViewPager2(binding.viewPager)
        
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == onboardingItems.size - 1) {
                    binding.btnNext.text = getString(R.string.get_started)
                } else {
                    binding.btnNext.text = getString(R.string.next)
                }
            }
        })
    }
    
    private fun setupListeners() {
        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < onboardingItems.size - 1) {
                binding.viewPager.currentItem += 1
            } else {
                finishOnboarding()
            }
        }
        
        binding.tvSkip.setOnClickListener {
            finishOnboarding()
        }
    }
    
    private fun finishOnboarding() {
        preferenceManager.isFirstTime = false
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}

data class OnboardingItem(
    val image: Int,
    val title: String,
    val description: String
)
