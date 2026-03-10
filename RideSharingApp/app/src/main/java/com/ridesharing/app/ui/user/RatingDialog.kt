package com.ridesharing.app.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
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
            dismiss()
            activity?.finish()
        }
        
        btnSkip.setOnClickListener {
            dismiss()
            activity?.finish()
        }
    }
}
