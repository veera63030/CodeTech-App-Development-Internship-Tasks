package com.ridesharing.app.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.ridesharing.app.databinding.BottomSheetUserMenuBinding

class UserMenuBottomSheet : BottomSheetDialogFragment() {
    
    private var _binding: BottomSheetUserMenuBinding? = null
    private val binding get() = _binding!!
    
    private var onMenuItemClickListener: ((UserMenuItem) -> Unit)? = null
    
    fun setOnMenuItemClickListener(listener: (UserMenuItem) -> Unit) {
        onMenuItemClickListener = listener
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetUserMenuBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.apply {
            tvProfile.setOnClickListener {
                onMenuItemClickListener?.invoke(UserMenuItem.PROFILE)
                dismiss()
            }
            
            tvHistory.setOnClickListener {
                onMenuItemClickListener?.invoke(UserMenuItem.HISTORY)
                dismiss()
            }
            
            tvWallet.setOnClickListener {
                onMenuItemClickListener?.invoke(UserMenuItem.WALLET)
                dismiss()
            }
            
            tvSettings.setOnClickListener {
                onMenuItemClickListener?.invoke(UserMenuItem.SETTINGS)
                dismiss()
            }
            
            tvHelp.setOnClickListener {
                onMenuItemClickListener?.invoke(UserMenuItem.HELP)
                dismiss()
            }
            
            tvLogout.setOnClickListener {
                onMenuItemClickListener?.invoke(UserMenuItem.LOGOUT)
                dismiss()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

enum class UserMenuItem {
    PROFILE,
    HISTORY,
    WALLET,
    SETTINGS,
    HELP,
    LOGOUT
}
