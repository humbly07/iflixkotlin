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
 * Login Activity with ViewModel for state management
 * Supports role-based navigation after successful login
 */
class LoginActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels()

    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var loginBtn: Button
    private lateinit var registerBtn: Button
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initViews()
        setupClickListeners()
        observeViewModel()
    }

    private fun initViews() {
        emailEt = findViewById(R.id.email)
        passwordEt = findViewById(R.id.password)
        loginBtn = findViewById(R.id.loginButton)
        registerBtn = findViewById(R.id.registerButton)
        progress = findViewById(R.id.loginProgress)
    }

    private fun setupClickListeners() {
        loginBtn.setOnClickListener {
            val email = emailEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()
            
            if (email.isEmpty()) {
                emailEt.error = getString(R.string.email_hint)
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                passwordEt.error = getString(R.string.password_hint)
                return@setOnClickListener
            }

            viewModel.login(this, email, password)
        }

        registerBtn.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }
    }

    private fun observeViewModel() {
        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            progress.visibility = if (isLoading) View.VISIBLE else View.GONE
            loginBtn.isEnabled = !isLoading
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

        // Observe current user role for navigation
        viewModel.userRole.observe(this) { role ->
            // This will trigger when login sets the user role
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
     * @param role The user's role from the login response
     */
    private fun navigateBasedOnRole(role: String?) {
        when (role?.lowercase()) {
            "admin" -> {
                // Admin users go to Dashboard (which shows admin features)
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Welcome, Admin!",
                    Snackbar.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, DashboardActivity::class.java))
            }
            "editor", "moderator" -> {
                // Editors/Moderators can manage content
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Welcome, Editor!",
                    Snackbar.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, DashboardActivity::class.java))
            }
            else -> {
                // Regular users go to content list
                Snackbar.make(
                    findViewById(android.R.id.content),
                    getString(R.string.welcome_back),
                    Snackbar.LENGTH_SHORT
                ).show()
                startActivity(Intent(this, ContentListActivity::class.java))
            }
        }
        finish()
    }
}
