package com.example.iflix.models

import com.google.gson.annotations.SerializedName

data class Comment(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("user_id") val userId: Int = 0,
    @SerializedName("content_id") val contentId: Int = 0,
    @SerializedName("comment") val comment: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
