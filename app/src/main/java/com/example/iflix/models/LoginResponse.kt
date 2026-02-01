package com.example.iflix.models

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: LoginData?
)

data class LoginData(
    @SerializedName("user") val user: User?,
    @SerializedName("token") val token: String?,
    @SerializedName("role") val role: String?,
    @SerializedName("redirect_url") val redirectUrl: String?
)
