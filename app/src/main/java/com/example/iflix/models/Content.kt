package com.example.iflix.models

import com.google.gson.annotations.SerializedName

/**
 * Content model with support for shorts/videos
 */
data class Content(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("video_url") val videoUrl: String? = null,
    @SerializedName("content_type") val contentType: String? = null,
    @SerializedName("duration") val duration: Int = 0, // Duration in seconds
    @SerializedName("view_count") val viewCount: Int = 0,
    @SerializedName("like_count") val likeCount: Int = 0,
    @SerializedName("comment_count") val commentCount: Int = 0,
    @SerializedName("creator_name") val creatorName: String? = null,
    @SerializedName("creator_avatar") val creatorAvatar: String? = null,
    @SerializedName("is_active") val isActive: Int = 1,
    @SerializedName("created_at") val createdAt: String? = null
) {
    /**
     * Check if this is a short video content
     */
    fun isShort(): Boolean = contentType?.lowercase() == "short" || 
                          contentType?.lowercase() == "video" ||
                          !videoUrl.isNullOrEmpty()

    /**
     * Get formatted duration string (e.g., "1:30")
     */
    fun getFormattedDuration(): String {
        val minutes = duration / 60
        val seconds = duration % 60
        return String.format("%d:%02d", minutes, seconds)
    }

    /**
     * Get formatted view count (e.g., "1.2K views")
     */
    fun getFormattedViewCount(): String {
        return when {
            viewCount >= 1_000_000 -> String.format("%.1fM views", viewCount / 1_000_000.0)
            viewCount >= 1_000 -> String.format("%.1fK views", viewCount / 1_000.0)
            else -> "$viewCount views"
        }
    }
}
