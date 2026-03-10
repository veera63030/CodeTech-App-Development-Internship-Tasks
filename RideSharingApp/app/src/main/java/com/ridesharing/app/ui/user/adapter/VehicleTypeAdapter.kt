package com.ridesharing.app.ui.user.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ridesharing.app.databinding.ItemVehicleTypeBinding
import com.ridesharing.app.ui.user.VehicleTypeItem
import com.ridesharing.app.utils.AppUtils

class VehicleTypeAdapter(
    private val onItemClick: (com.ridesharing.app.data.model.VehicleType) -> Unit
) : ListAdapter<VehicleTypeItem, VehicleTypeAdapter.ViewHolder>(DiffCallback()) {
    
    private var selectedPosition = 0
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemVehicleTypeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), position == selectedPosition)
    }
    
    inner class ViewHolder(
        private val binding: ItemVehicleTypeBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val oldPosition = selectedPosition
                    selectedPosition = position
                    notifyItemChanged(oldPosition)
                    notifyItemChanged(selectedPosition)
                    onItemClick(getItem(position).type)
                }
            }
        }
        
        fun bind(item: VehicleTypeItem, isSelected: Boolean) {
            binding.tvVehicleName.text = item.type.displayName
            binding.tvCapacity.text = "${item.type.capacity} seats"
            binding.tvFare.text = AppUtils.formatCurrency(item.fare.totalFare)
            binding.tvEta.text = "ETA: ${item.fare.totalFare.toInt() / 10} min"
            
            // Update selection state
            binding.root.isSelected = isSelected
        }
    }
    
    class DiffCallback : DiffUtil.ItemCallback<VehicleTypeItem>() {
        override fun areItemsTheSame(oldItem: VehicleTypeItem, newItem: VehicleTypeItem) =
            oldItem.type == newItem.type
        
        override fun areContentsTheSame(oldItem: VehicleTypeItem, newItem: VehicleTypeItem) =
            oldItem == newItem
    }
}
