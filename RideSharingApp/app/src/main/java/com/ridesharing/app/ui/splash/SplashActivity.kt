package com.ridesharing.app.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.ridesharing.app.databinding.ActivitySplashBinding
import com.ridesharing.app.ui.auth.AuthActivity
import com.ridesharing.app.ui.driver.DriverMainActivity
import com.ridesharing.app.ui.onboarding.OnboardingActivity
import com.ridesharing.app.ui.user.UserMainActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySplashBinding
    private val viewModel: SplashViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        observeViewModel()
        
        Handler(Looper.getMainLooper()).postDelayed({
            viewModel.checkAuthState()
        }, 2000)
    }
    
    private fun observeViewModel() {
        viewModel.navigationState.observe(this) { state ->
            when (state) {
                is SplashNavigationState.ToOnboarding -> {
                    startActivity(Intent(this, OnboardingActivity::class.java))
                    finish()
                }
                is SplashNavigationState.ToAuth -> {
                    startActivity(Intent(this, AuthActivity::class.java))
                    finish()
                }
                is SplashNavigationState.ToUserMain -> {
                    startActivity(Intent(this, UserMainActivity::class.java))
                    finish()
                }
                is SplashNavigationState.ToDriverMain -> {
                    startActivity(Intent(this, DriverMainActivity::class.java))
                    finish()
                }
            }
        }
    }
}
