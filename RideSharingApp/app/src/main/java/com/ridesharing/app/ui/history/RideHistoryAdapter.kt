package com.ridesharing.app.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ridesharing.app.data.model.Ride
import com.ridesharing.app.data.model.RideStatus
import com.ridesharing.app.databinding.ItemRideHistoryBinding
import com.ridesharing.app.utils.AppUtils

class RideHistoryAdapter(
    private val onItemClick: (Ride) -> Unit
) : ListAdapter<Ride, RideHistoryAdapter.ViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRideHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ViewHolder(
        private val binding: ItemRideHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
        }
        
        fun bind(ride: Ride) {
            binding.apply {
                tvPickupAddress.text = ride.pickupLocation.address
                tvDropoffAddress.text = ride.dropoffLocation.address
                tvDate.text = AppUtils.formatDate(ride.createdAt)
                tvTime.text = AppUtils.formatTime(ride.createdAt)
                tvFare.text = AppUtils.formatCurrency(ride.fare.totalFare)
                tvDistance.text = AppUtils.formatDistance(ride.distance)
                
                tvStatus.text = when (ride.status) {
                    RideStatus.COMPLETED -> "Completed"
                    RideStatus.CANCELLED -> "Cancelled"
                    else -> "Unknown"
                }
                
                tvStatus.setTextColor(
                    if (ride.status == RideStatus.COMPLETED) 
                        android.graphics.Color.GREEN 
                    else 
                        android.graphics.Color.RED
                )
            }
        }
    }
    
    class DiffCallback : DiffUtil.ItemCallback<Ride>() {
        override fun areItemsTheSame(oldItem: Ride, newItem: Ride) =
            oldItem.rideId == newItem.rideId
        
        override fun areContentsTheSame(oldItem: Ride, newItem: Ride) =
            oldItem == newItem
    }
}
