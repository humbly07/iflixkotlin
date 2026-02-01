package com.example.iflix

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // If user is not authenticated, send to LoginActivity. Otherwise go to Dashboard.
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val token = prefs.getString("auth_token", null)
        if (token.isNullOrEmpty()) {
            startActivity(android.content.Intent(this, com.example.iflix.ui.LoginActivity::class.java))
            finish()
            return
        }
        // user is logged in; open Dashboard and finish launcher
        startActivity(android.content.Intent(this, com.example.iflix.ui.DashboardActivity::class.java))
        finish()
    }
}