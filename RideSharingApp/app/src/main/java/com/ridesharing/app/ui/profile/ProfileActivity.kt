package com.ridesharing.app.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.ridesharing.app.R
import com.ridesharing.app.databinding.ActivityProfileBinding
import com.ridesharing.app.utils.AppUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by viewModels()
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                viewModel.uploadProfileImage(uri)
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupListeners()
        observeViewModel()
        
        viewModel.loadProfile()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "My Profile"
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
    
    private fun setupListeners() {
        binding.ivEditPhoto.setOnClickListener {
            openImagePicker()
        }
        
        binding.btnSaveChanges.setOnClickListener {
            saveProfile()
        }
    }
    
    private fun observeViewModel() {
        viewModel.user.observe(this) { user ->
            binding.apply {
                etName.setText(user.name)
                etEmail.setText(user.email)
                etPhone.setText(user.phone)
                tvRating.text = "★ ${user.getAverageRating()}"
                tvTotalRides.text = "${user.totalRides} rides"
                
                Glide.with(this@ProfileActivity)
                    .load(user.profileImage)
                    .placeholder(R.drawable.ic_location)
                    .circleCrop()
                    .into(ivProfilePhoto)
            }
        }
        
        viewModel.updateState.observe(this) { state ->
            when (state) {
                is ProfileUpdateState.Loading -> showLoading(true)
                is ProfileUpdateState.Success -> {
                    showLoading(false)
                    AppUtils.showToast(this, "Profile updated successfully")
                }
                is ProfileUpdateState.Error -> {
                    showLoading(false)
                    AppUtils.showToast(this, state.message)
                }
                else -> showLoading(false)
            }
        }
    }
    
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }
    
    private fun saveProfile() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        
        if (name.isEmpty()) {
            binding.tilName.error = "Name is required"
            return
        }
        
        if (phone.isEmpty()) {
            binding.tilPhone.error = "Phone is required"
            return
        }
        
        viewModel.updateProfile(name, phone)
    }
    
    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnSaveChanges.isEnabled = !isLoading
    }
}
