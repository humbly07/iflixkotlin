package com.example.iflix.repository

import android.content.Context
import com.example.iflix.models.LoginResponse
import com.example.iflix.network.ApiClient
import com.example.iflix.network.ApiService
import com.google.gson.Gson

class AuthRepository {
    private fun getApi(context: Context): ApiService = ApiClient.create(context).create(ApiService::class.java)

    suspend fun login(context: Context, email: String, password: String): Result<LoginResponse> {
        return try {
            val body = mapOf("email" to email, "password" to password)
            val resp = getApi(context).login(body)
            
            if (resp.isSuccessful) {
                val response = resp.body()
                // Check if response indicates success
                if (response?.status == "success" && response.data?.token != null) {
                    // persist token and user role if present
                    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                    prefs.edit().putString("auth_token", response.data.token).apply()
                    response.data.user?.let { user ->
                        user.role?.let { prefs.edit().putString("user_role", it).apply() }
                        user.id?.let { prefs.edit().putInt("user_id", it).apply() }
                        user.name?.let { prefs.edit().putString("user_name", it).apply() }
                    }
                    Result.success(response)
                } else {
                    // Server returned success status but no token - treat as error
                    val errorMsg = response?.message ?: "Login failed: No token received"
                    Result.failure(Exception(errorMsg))
                }
            } else {
                // HTTP error - try to parse error body
                val errorBody = resp.errorBody()?.string()
                val errorMsg = parseErrorMessage(errorBody) ?: "Login failed: ${resp.code()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    suspend fun register(context: Context, name: String, email: String, password: String): Result<LoginResponse> {
        return try {
            val body = mapOf("name" to name, "email" to email, "password" to password)
            val resp = getApi(context).register(body)
            
            if (resp.isSuccessful) {
                val response = resp.body()
                // Check if response indicates success
                if (response?.status == "success" && response.data?.token != null) {
                    // persist token and user role if present
                    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                    prefs.edit().putString("auth_token", response.data.token).apply()
                    response.data.user?.let { user ->
                        user.role?.let { prefs.edit().putString("user_role", it).apply() }
                        user.id?.let { prefs.edit().putInt("user_id", it).apply() }
                        user.name?.let { prefs.edit().putString("user_name", it).apply() }
                    }
                    Result.success(response)
                } else {
                    // Server returned success status but no token - treat as error
                    val errorMsg = response?.message ?: "Registration failed: No token received"
                    Result.failure(Exception(errorMsg))
                }
            } else {
                // HTTP error - try to parse error body
                val errorBody = resp.errorBody()?.string()
                val errorMsg = parseErrorMessage(errorBody) ?: "Registration failed: ${resp.code()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    /**
     * Parse error message from various possible JSON formats
     */
    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        
        return try {
            val gson = Gson()
            
            // Try parsing as LoginResponse first
            val loginResponse = gson.fromJson(errorBody, LoginResponse::class.java)
            if (!loginResponse.message.isNullOrBlank()) {
                return loginResponse.message
            }
            
            // Try parsing as generic map
            val map = gson.fromJson(errorBody, Map::class.java)
            when {
                map.containsKey("message") -> map["message"]?.toString()
                map.containsKey("error") -> map["error"]?.toString()
                map.containsKey("status") -> map["status"]?.toString()
                else -> null
            }
        } catch (e: Exception) {
            // If parsing fails, try to extract message from raw string
            if (errorBody.contains("message")) {
                val match = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                match?.groupValues?.getOrNull(1)
            } else if (errorBody.contains("error")) {
                val match = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errorBody)
                match?.groupValues?.getOrNull(1)
            } else {
                // Return truncated version of the error body
                errorBody.take(100)
            }
        }
    }
}
