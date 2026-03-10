package com.ridesharing.app.ui.user

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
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
import com.google.android.gms.maps.model.MarkerOptions
import com.ridesharing.app.R
import com.ridesharing.app.databinding.ActivityUserMainBinding
import com.ridesharing.app.ui.history.RideHistoryActivity
import com.ridesharing.app.ui.profile.ProfileActivity
import com.ridesharing.app.utils.AppUtils
import com.ridesharing.app.utils.Constants
import com.ridesharing.app.utils.PermissionUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class UserMainActivity : AppCompatActivity(), OnMapReadyCallback {
    
    private lateinit var binding: ActivityUserMainBinding
    private lateinit var googleMap: GoogleMap
    private val viewModel: UserMainViewModel by viewModels()
    
    @Inject
    lateinit var fusedLocationClient: FusedLocationProviderClient
    
    private var currentLocation: LatLng? = null
    private var pickupLocation: LatLng? = null
    private var dropoffLocation: LatLng? = null
    
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            enableMyLocation()
        } else {
            AppUtils.showToast(this, "Location permission is required")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserMainBinding.inflate(layoutInflater)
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
        
        googleMap.setOnMapClickListener { latLng ->
            if (pickupLocation == null) {
                setPickupLocation(latLng)
            }
        }
    }
    
    private fun enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                location?.let {
                    currentLocation = LatLng(it.latitude, it.longitude)
                    googleMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(currentLocation!!, Constants.DEFAULT_ZOOM)
                    )
                    
                    // Set current location as pickup by default
                    pickupLocation = currentLocation
                    updatePickupLocationUI()
                }
            }
        }
    }
    
    private fun setupListeners() {
        binding.fabRequestRide.setOnClickListener {
            if (pickupLocation != null) {
                showRideRequestBottomSheet()
            } else {
                AppUtils.showToast(this, "Please set pickup location")
            }
        }
        
        binding.ivMenu.setOnClickListener {
            // Show navigation drawer or menu
            showMenuOptions()
        }
        
        binding.cardPickupLocation.setOnClickListener {
            openLocationSearchForPickup()
        }
        
        binding.cardDropoffLocation.setOnClickListener {
            openLocationSearchForDropoff()
        }
        
        binding.ivMyLocation.setOnClickListener {
            currentLocation?.let {
                googleMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(it, Constants.DEFAULT_ZOOM)
                )
            }
        }
    }
    
    private fun observeViewModel() {
        viewModel.activeRide.observe(this) { ride ->
            if (ride != null) {
                // Navigate to active ride screen
                startActivity(Intent(this, ActiveRideActivity::class.java).apply {
                    putExtra("RIDE_ID", ride.rideId)
                })
            }
        }
        
        viewModel.userProfile.observe(this) { user ->
            // Update UI with user info
            binding.tvUserName.text = user?.name ?: "User"
        }
    }
    
    private fun setPickupLocation(latLng: LatLng) {
        pickupLocation = latLng
        googleMap.clear()
        googleMap.addMarker(
            MarkerOptions()
                .position(latLng)
                .title("Pickup Location")
        )
        updatePickupLocationUI()
    }
    
    private fun setDropoffLocation(latLng: LatLng) {
        dropoffLocation = latLng
        googleMap.addMarker(
            MarkerOptions()
                .position(latLng)
                .title("Dropoff Location")
        )
        updateDropoffLocationUI()
        
        // Show fare estimate
        if (pickupLocation != null && dropoffLocation != null) {
            viewModel.calculateFareEstimate(pickupLocation!!, dropoffLocation!!)
        }
    }
    
    private fun updatePickupLocationUI() {
        pickupLocation?.let { location ->
            val address = AppUtils.getAddressFromLatLng(this, location)
            binding.tvPickupLocation.text = address ?: "Selected Location"
        }
    }
    
    private fun updateDropoffLocationUI() {
        dropoffLocation?.let { location ->
            val address = AppUtils.getAddressFromLatLng(this, location)
            binding.tvDropoffLocation.text = address ?: "Selected Location"
            binding.cardDropoffLocation.visibility = View.VISIBLE
        }
    }
    
    private fun showRideRequestBottomSheet() {
        val bottomSheet = RideRequestBottomSheet.newInstance(
            pickupLocation!!,
            dropoffLocation
        )
        bottomSheet.show(supportFragmentManager, "RideRequestBottomSheet")
    }
    
    private fun showMenuOptions() {
        val bottomSheet = UserMenuBottomSheet()
        bottomSheet.setOnMenuItemClickListener { menuItem ->
            when (menuItem) {
                UserMenuItem.PROFILE -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                }
                UserMenuItem.HISTORY -> {
                    startActivity(Intent(this, RideHistoryActivity::class.java))
                }
                UserMenuItem.WALLET -> {
                    // Navigate to wallet
                }
                UserMenuItem.SETTINGS -> {
                    // Navigate to settings
                }
                UserMenuItem.HELP -> {
                    // Navigate to help
                }
                UserMenuItem.LOGOUT -> {
                    viewModel.logout()
                    finish()
                }
            }
        }
        bottomSheet.show(supportFragmentManager, "UserMenuBottomSheet")
    }
    
    private fun openLocationSearchForPickup() {
        // Start location search activity for pickup
        val intent = Intent(this, com.ridesharing.app.ui.location.SearchLocationActivity::class.java)
        intent.putExtra("LOCATION_TYPE", "PICKUP")
        startActivityForResult(intent, REQUEST_PICKUP_LOCATION)
    }
    
    private fun openLocationSearchForDropoff() {
        // Start location search activity for dropoff
        val intent = Intent(this, com.ridesharing.app.ui.location.SearchLocationActivity::class.java)
        intent.putExtra("LOCATION_TYPE", "DROPOFF")
        startActivityForResult(intent, REQUEST_DROPOFF_LOCATION)
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && data != null) {
            val lat = data.getDoubleExtra("LATITUDE", 0.0)
            val lng = data.getDoubleExtra("LONGITUDE", 0.0)
            val latLng = LatLng(lat, lng)
            
            when (requestCode) {
                REQUEST_PICKUP_LOCATION -> setPickupLocation(latLng)
                REQUEST_DROPOFF_LOCATION -> setDropoffLocation(latLng)
            }
        }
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
    
    companion object {
        private const val REQUEST_PICKUP_LOCATION = 1001
        private const val REQUEST_DROPOFF_LOCATION = 1002
    }
}
