package com.example.iflix.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.iflix.R
import com.example.iflix.ui.viewmodel.AuthViewModel
import com.google.android.material.snackbar.Snackbar

/**
 * Dashboard Activity - Main hub for the app after login
 * Shows user info and navigation options based on role
 */
class DashboardActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    private lateinit var welcomeText: android.widget.TextView
    private lateinit var userNameText: android.widget.TextView
    private lateinit var userRoleBadge: android.widget.TextView
    private lateinit var adminButton: View
    private lateinit var contentButton: View
    private lateinit var playlistButton: View
    private lateinit var shortsButton: View
    private lateinit var logoutButton: View
    private lateinit var adminTitle: View
    private lateinit var adminCard: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        initViews()
        setupClickListeners()
        observeViewModel()
    }

    private fun initViews() {
        welcomeText = findViewById(R.id.welcomeText)
        userNameText = findViewById(R.id.userNameText)
        userRoleBadge = findViewById(R.id.userRoleBadge)
        adminButton = findViewById(R.id.adminButton)
        contentButton = findViewById(R.id.contentCard)
        playlistButton = findViewById(R.id.playlistCard)
        shortsButton = findViewById(R.id.shortsCard)
        logoutButton = findViewById(R.id.logoutButton)
        adminTitle = findViewById(R.id.adminTitle)
        adminCard = findViewById(R.id.adminCard)
    }

    private fun setupClickListeners() {
        // Navigate to content list (browse content)
        contentButton.setOnClickListener {
            startActivity(Intent(this, ContentListActivity::class.java))
        }

        // Navigate to playlist list
        playlistButton.setOnClickListener {
            startActivity(Intent(this, PlaylistListActivity::class.java))
        }

        // Navigate to Shorts (TikTok-style vertical scrolling)
        shortsButton.setOnClickListener {
            startActivity(Intent(this, ShortsActivity::class.java))
        }

        // Admin panel (placeholder for now)
        adminCard.setOnClickListener {
            Snackbar.make(
                findViewById(android.R.id.content),
                "Admin panel coming soon!",
                Snackbar.LENGTH_SHORT
            ).show()
        }

        // Legacy admin button (kept for compatibility)
        adminButton.setOnClickListener {
            Snackbar.make(
                findViewById(android.R.id.content),
                "Admin panel coming soon!",
                Snackbar.LENGTH_SHORT
            ).show()
        }

        // Logout
        logoutButton.setOnClickListener {
            authViewModel.logout(this)
            // Navigate to login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun observeViewModel() {
        // Observe current user
        authViewModel.currentUser.observe(this) { user ->
            user?.let {
                welcomeText.text = getString(R.string.welcome)
                userNameText.text = it.name
            }
        }

        // Observe user role
        authViewModel.userRole.observe(this) { role ->
            // Show admin button only for admin role
            adminTitle.visibility = if (role == "admin") View.VISIBLE else View.GONE
            adminCard.visibility = if (role == "admin") View.VISIBLE else View.GONE
            
            // Update role badge
            val displayRole = role?.replaceFirstChar { it.uppercase() } ?: "User"
            userRoleBadge.text = displayRole
            
            // Update badge color based on role
            if (role == "admin") {
                userRoleBadge.setBackgroundResource(R.drawable.bg_badge)
            } else {
                userRoleBadge.setBackgroundResource(android.R.drawable.ic_menu_info_details)
            }
        }
    }
}
