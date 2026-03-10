package com.ridesharing.app.ui.driver

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.ridesharing.app.R
import com.ridesharing.app.databinding.ActivityDriverMainBinding
import com.ridesharing.app.service.LocationTrackingService
import com.ridesharing.app.utils.AppUtils
import com.ridesharing.app.utils.Constants
import com.ridesharing.app.utils.PermissionUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DriverMainActivity : AppCompatActivity(), OnMapReadyCallback {
    
    private lateinit var binding: ActivityDriverMainBinding
    private lateinit var googleMap: GoogleMap
    private val viewModel: DriverMainViewModel by viewModels()
    
    @Inject
    lateinit var fusedLocationClient: FusedLocationProviderClient
    
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            enableMyLocation()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDriverMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupMap()
        setupListeners()
        observeViewModel()
        checkLocationPermission()
        
        // Check for active ride
        viewModel.checkActiveRide()
    }
    
    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }
    
    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.apply {
            isZoomControlsEnabled = true
            isCompassEnabled = true
            isMyLocationButtonEnabled = true
        }
        
        if (PermissionUtils.hasLocationPermission(this)) {
            enableMyLocation()
        }
    }
    
    private fun enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val currentLatLng = LatLng(it.latitude, it.longitude)
                    googleMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(currentLatLng, Constants.DEFAULT_ZOOM)
                    )
                }
            }
        }
    }
    
    private fun setupListeners() {
        binding.switchOnline.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleOnlineStatus(isChecked)
            
            if (isChecked) {
                startLocationService()
            } else {
                stopLocationService()
            }
        }
        
        binding.cardEarnings.setOnClickListener {
            startActivity(Intent(this, com.ridesharing.app.ui.driver.earnings.EarningsActivity::class.java))
        }
    }
    
    private fun observeViewModel() {
        viewModel.driver.observe(this) { driver ->
            binding.tvDriverName.text = driver?.userId ?: "Driver"
            binding.tvRating.text = "★ ${driver?.getAverageRating() ?: 5.0}"
            binding.switchOnline.isChecked = driver?.isOnline ?: false
        }
        
        viewModel.todayEarnings.observe(this) { earnings ->
            binding.tvTodayEarnings.text = AppUtils.formatCurrency(earnings)
        }
        
        viewModel.activeRide.observe(this) { ride ->
            if (ride != null) {
                startActivity(Intent(this, DriverActiveRideActivity::class.java).apply {
                    putExtra("RIDE_ID", ride.rideId)
                })
            }
        }
    }
    
    private fun startLocationService() {
        val intent = Intent(this, LocationTrackingService::class.java)
        intent.putExtra(LocationTrackingService.EXTRA_DRIVER_ID, viewModel.getDriverId())
        startForegroundService(intent)
    }
    
    private fun stopLocationService() {
        val intent = Intent(this, LocationTrackingService::class.java)
        stopService(intent)
    }
    
    private fun checkLocationPermission() {
        if (!PermissionUtils.hasLocationPermission(this)) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        if (binding.switchOnline.isChecked) {
            stopLocationService()
        }
    }
}
