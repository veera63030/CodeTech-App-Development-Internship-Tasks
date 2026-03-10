// DriverActiveRideActivity.kt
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
        
        // Reuses the same layout as user ActiveRideActivity
        // Can be enhanced with driver-specific features later
    }
}

// RatingDialog.kt
package com.ridesharing.app.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.ridesharing.app.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RatingDialog : DialogFragment() {
    
    private var rideId: String? = null
    
    companion object {
        fun newInstance(rideId: String) = RatingDialog().apply {
            arguments = Bundle().apply {
                putString("RIDE_ID", rideId)
            }
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.dialog_rating, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        rideId = arguments?.getString("RIDE_ID")
        
        val ratingBar = view.findViewById<RatingBar>(R.id.ratingBar)
        val etReview = view.findViewById<EditText>(R.id.etReview)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmit)
        val btnSkip = view.findViewById<Button>(R.id.btnSkip)
        
        btnSubmit.setOnClickListener {
            val rating = ratingBar.rating.toInt()
            val review = etReview.text.toString()
            // TODO: Submit rating to Firebase
            dismiss()
            activity?.finish()
        }
        
        btnSkip.setOnClickListener {
            dismiss()
            activity?.finish()
        }
    }
}

// SearchLocationActivity.kt
package com.ridesharing.app.ui.location

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.AutocompleteActivity
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode
import com.ridesharing.app.BuildConfig
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchLocationActivity : AppCompatActivity() {
    
    private val AUTOCOMPLETE_REQUEST_CODE = 1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, BuildConfig.MAPS_API_KEY)
        }
        
        val fields = listOf(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG, Place.Field.ADDRESS)
        
        val intent = Autocomplete.IntentBuilder(AutocompleteActivityMode.FULLSCREEN, fields)
            .build(this)
        startActivityForResult(intent, AUTOCOMPLETE_REQUEST_CODE)
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        when (requestCode) {
            AUTOCOMPLETE_REQUEST_CODE -> {
                when (resultCode) {
                    Activity.RESULT_OK -> {
                        data?.let {
                            val place = Autocomplete.getPlaceFromIntent(it)
                            place.latLng?.let { latLng ->
                                val resultIntent = Intent().apply {
                                    putExtra("LATITUDE", latLng.latitude)
                                    putExtra("LONGITUDE", latLng.longitude)
                                    putExtra("ADDRESS", place.address ?: place.name)
                                }
                                setResult(Activity.RESULT_OK, resultIntent)
                            }
                        }
                        finish()
                    }
                    AutocompleteActivity.RESULT_ERROR -> {
                        data?.let {
                            val status = Autocomplete.getStatusFromIntent(it)
                            Toast.makeText(this, "Error: ${status.statusMessage}", Toast.LENGTH_SHORT).show()
                        }
                        finish()
                    }
                    Activity.RESULT_CANCELED -> {
                        finish()
                    }
                }
            }
        }
    }
}

// EarningsActivity.kt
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
        
        // Display earnings data
        binding.tvTodayEarnings.text = "$0.00"
        binding.tvWeekEarnings.text = "$0.00"
        binding.tvMonthEarnings.text = "$0.00"
        binding.tvTotalEarnings.text = "$0.00"
    }
}
