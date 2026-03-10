package com.ridesharing.app.ui.driver

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ridesharing.app.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DriverActiveRideActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_active_ride)
    }
}
