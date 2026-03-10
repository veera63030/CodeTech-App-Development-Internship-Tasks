package com.ridesharing.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.ridesharing.app.R
import com.ridesharing.app.databinding.ActivityAuthBinding
import com.ridesharing.app.ui.driver.DriverMainActivity
import com.ridesharing.app.ui.user.UserMainActivity
import com.ridesharing.app.utils.AppUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAuthBinding
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var googleSignInClient: GoogleSignInClient
    
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account.idToken?.let { viewModel.signInWithGoogle(it) }
        } catch (e: ApiException) {
            AppUtils.showToast(this, "Google sign in failed: ${e.message}")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupGoogleSignIn()
        setupListeners()
        observeViewModel()
        
        showLoginForm()
    }
    
    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }
    
    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (validateLoginInput(email, password)) {
                viewModel.loginWithEmail(email, password)
            }
        }
        
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmailRegister.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val password = binding.etPasswordRegister.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            
            if (validateRegisterInput(name, email, phone, password, confirmPassword)) {
                viewModel.registerWithEmail(email, password, name, phone)
            }
        }
        
        binding.btnGoogleSignIn.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }
        
        binding.tvSwitchToRegister.setOnClickListener {
            showRegisterForm()
        }
        
        binding.tvSwitchToLogin.setOnClickListener {
            showLoginForm()
        }
        
        binding.tvForgotPassword.setOnClickListener {
            // Show forgot password dialog
            showForgotPasswordDialog()
        }
    }
    
    private fun observeViewModel() {
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthState.Loading -> showLoading(true)
                is AuthState.Success -> {
                    showLoading(false)
                    navigateToMain(state.isDriver)
                }
                is AuthState.Error -> {
                    showLoading(false)
                    AppUtils.showToast(this, state.message)
                }
                is AuthState.Idle -> showLoading(false)
            }
        }
    }
    
    private fun validateLoginInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            return false
        }
        if (!AppUtils.isValidEmail(email)) {
            binding.tilEmail.error = "Invalid email format"
            return false
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            return false
        }
        if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            return false
        }
        return true
    }
    
    private fun validateRegisterInput(
        name: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        if (name.isEmpty()) {
            binding.tilName.error = "Name is required"
            return false
        }
        if (email.isEmpty()) {
            binding.tilEmailRegister.error = "Email is required"
            return false
        }
        if (!AppUtils.isValidEmail(email)) {
            binding.tilEmailRegister.error = "Invalid email format"
            return false
        }
        if (phone.isEmpty()) {
            binding.tilPhone.error = "Phone is required"
            return false
        }
        if (!AppUtils.isValidPhoneNumber(phone)) {
            binding.tilPhone.error = "Invalid phone number"
            return false
        }
        if (password.isEmpty()) {
            binding.tilPasswordRegister.error = "Password is required"
            return false
        }
        if (password.length < 6) {
            binding.tilPasswordRegister.error = "Password must be at least 6 characters"
            return false
        }
        if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            return false
        }
        return true
    }
    
    private fun showLoginForm() {
        binding.layoutLogin.visibility = View.VISIBLE
        binding.layoutRegister.visibility = View.GONE
        clearErrors()
    }
    
    private fun showRegisterForm() {
        binding.layoutLogin.visibility = View.GONE
        binding.layoutRegister.visibility = View.VISIBLE
        clearErrors()
    }
    
    private fun clearErrors() {
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilName.error = null
        binding.tilEmailRegister.error = null
        binding.tilPhone.error = null
        binding.tilPasswordRegister.error = null
        binding.tilConfirmPassword.error = null
    }
    
    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !isLoading
        binding.btnRegister.isEnabled = !isLoading
        binding.btnGoogleSignIn.isEnabled = !isLoading
    }
    
    private fun navigateToMain(isDriver: Boolean) {
        val intent = if (isDriver) {
            Intent(this, DriverMainActivity::class.java)
        } else {
            Intent(this, UserMainActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
    
    private fun showForgotPasswordDialog() {
        val dialog = ForgotPasswordDialog()
        dialog.show(supportFragmentManager, "forgot_password")
    }
}
