package com.example.iflix.models

import com.google.gson.annotations.SerializedName

data class Playlist(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("is_public") val isPublic: Int = 0
)
