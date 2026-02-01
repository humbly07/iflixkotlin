package com.example.iflix.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.iflix.R
import com.example.iflix.ui.viewmodel.AuthViewModel
import com.google.android.material.snackbar.Snackbar

/**
 * Register Activity with ViewModel for state management
 * Supports role-based navigation after successful registration
 */
class RegisterActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()

    private lateinit var nameEt: EditText
    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var confirmPasswordEt: EditText
    private lateinit var registerBtn: Button
    private lateinit var loginBtn: Button
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        initViews()
        setupClickListeners()
        observeViewModel()
    }

    private fun initViews() {
        nameEt = findViewById(R.id.regName)
        emailEt = findViewById(R.id.regEmail)
        passwordEt = findViewById(R.id.regPassword)
        confirmPasswordEt = findViewById(R.id.regConfirmPassword)
        registerBtn = findViewById(R.id.regButton)
        loginBtn = findViewById(R.id.loginButton)
        progress = findViewById(R.id.regProgress)
    }

    private fun setupClickListeners() {
        registerBtn.setOnClickListener {
            val name = nameEt.text.toString().trim()
            val email = emailEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()
            val confirmPassword = confirmPasswordEt.text.toString().trim()

            // Validate inputs
            if (name.isEmpty()) {
                nameEt.error = getString(R.string.name_hint)
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                emailEt.error = getString(R.string.email_hint)
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                passwordEt.error = getString(R.string.password_hint)
                return@setOnClickListener
            }
            if (password.length < 8) {
                passwordEt.error = "Password must be at least 8 characters"
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                confirmPasswordEt.error = "Passwords do not match"
                return@setOnClickListener
            }

            viewModel.register(this, name, email, password)
        }

        loginBtn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun observeViewModel() {
        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            progress.visibility = if (isLoading) View.VISIBLE else View.GONE
            registerBtn.isEnabled = !isLoading
        }

        // Observe error state
        viewModel.error.observe(this) { error ->
            error?.let {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    it,
                    Snackbar.LENGTH_LONG
                ).show()
                viewModel.clearError()
            }
        }

        // Observe auth result for role-based navigation
        viewModel.authResult.observe(this) { result ->
            when (result) {
                is AuthViewModel.AuthResult.Success -> {
                    val role = result.role
                    navigateBasedOnRole(role)
                    viewModel.resetAuthResult()
                }
                is AuthViewModel.AuthResult.Error -> {
                    Snackbar.make(
                        findViewById(android.R.id.content),
                        result.message,
                        Snackbar.LENGTH_LONG
                    ).show()
                    viewModel.resetAuthResult()
                }
                null -> { /* No action needed */ }
            }
        }
    }

    /**
     * Navigate to different screens based on user role
     * @param role The user's role from the registration response
     */
    private fun navigateBasedOnRole(role: String?) {
        when (role?.lowercase()) {
            "admin" -> {
                // Admin users go to Dashboard
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Admin account created successfully!",
                    Snackbar.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, DashboardActivity::class.java))
            }
            "editor", "moderator" -> {
                // Editors/Moderators can manage content
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Account created successfully!",
                    Snackbar.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, DashboardActivity::class.java))
            }
            else -> {
                // Regular users go to content list
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Account created successfully!",
                    Snackbar.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, ContentListActivity::class.java))
            }
        }
        finish()
    }
}
