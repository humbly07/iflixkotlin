package com.example.iflix.ui.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iflix.models.LoginResponse
import com.example.iflix.models.User
import com.example.iflix.repository.AuthRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Authentication-related screens
 * Manages login, registration, and user session state
 */
class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    // User state
    private val _currentUser = MutableLiveData<User?>()
    val currentUser: LiveData<User?> = _currentUser

    // Authentication state
    private val _isAuthenticated = MutableLiveData<Boolean>()
    val isAuthenticated: LiveData<Boolean> = _isAuthenticated

    // Loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Error state
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Login/Register result
    private val _authResult = MutableLiveData<AuthResult?>()
    val authResult: LiveData<AuthResult?> = _authResult

    // User role
    private val _userRole = MutableLiveData<String?>()
    val userRole: LiveData<String?> = _userRole

    init {
        // Check if user is already authenticated on initialization
        // Note: We can't access context here, so we skip the check
        // The actual check will happen when login/register is called
    }

    /**
     * Check current authentication state from SharedPreferences
     */
    fun checkAuthState(context: Context) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("auth_token", null)
        val userId = prefs.getInt("user_id", 0)
        val userName = prefs.getString("user_name", null)
        val userRole = prefs.getString("user_role", null)

        _isAuthenticated.value = !token.isNullOrEmpty()
        
        if (userId > 0) {
            _currentUser.value = User(
                id = userId,
                name = userName,
                role = userRole
            )
            _userRole.value = userRole
        }
    }

    /**
     * Perform login operation
     */
    fun login(context: Context, email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Email and password are required"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.login(context, email, password)
            _isLoading.value = false

            result.fold(
                onSuccess = { response ->
                    if (response.data?.token != null) {
                        _isAuthenticated.value = true
                        _currentUser.value = response.data.user
                        _userRole.value = response.data.user?.role
                        _authResult.value = AuthResult.Success(response.data.user?.role)
                    } else {
                        _error.value = response.message ?: "Login failed"
                        _authResult.value = AuthResult.Error(response.message ?: "Login failed")
                    }
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Login failed"
                    _authResult.value = AuthResult.Error(exception.message ?: "Login failed")
                }
            )
        }
    }

    /**
     * Perform registration operation
     */
    fun register(context: Context, name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _error.value = "All fields are required"
            return
        }

        if (password.length < 8) {
            _error.value = "Password must be at least 8 characters"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.register(context, name, email, password)
            _isLoading.value = false

            result.fold(
                onSuccess = { response ->
                    if (response.data?.token != null) {
                        _isAuthenticated.value = true
                        _currentUser.value = response.data.user
                        _userRole.value = response.data.user?.role
                        _authResult.value = AuthResult.Success(response.data.user?.role)
                    } else {
                        _error.value = response.message ?: "Registration failed"
                        _authResult.value = AuthResult.Error(response.message ?: "Registration failed")
                    }
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Registration failed"
                    _authResult.value = AuthResult.Error(exception.message ?: "Registration failed")
                }
            )
        }
    }

    /**
     * Logout user and clear session
     */
    fun logout(context: Context) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .remove("auth_token")
            .remove("user_role")
            .remove("user_id")
            .remove("user_name")
            .apply()

        _isAuthenticated.value = false
        _currentUser.value = null
        _userRole.value = null
        _authResult.value = null
    }

    /**
     * Check if current user is admin
     */
    fun isAdmin(): Boolean {
        return _userRole.value == "admin"
    }

    /**
     * Check if current user is authenticated
     */
    fun isLoggedIn(): Boolean {
        return _isAuthenticated.value == true
    }

    /**
     * Get user role
     */
    fun getUserRole(): String? {
        return _userRole.value
    }

    /**
     * Clear error state
     */
    fun clearError() {
        _error.value = null
    }

    /**
     * Reset auth result
     */
    fun resetAuthResult() {
        _authResult.value = null
    }

    /**
     * Authentication result sealed class
     */
    sealed class AuthResult {
        data class Success(val role: String?) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }
}
