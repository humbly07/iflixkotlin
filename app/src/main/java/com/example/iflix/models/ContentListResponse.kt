package com.example.iflix.models

import com.google.gson.annotations.SerializedName

data class ContentListResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: ContentListData?
)

data class ContentListData(
    @SerializedName("content") val content: List<Content>?,
    @SerializedName("genres") val genres: List<Genre>?,
    @SerializedName("pagination") val pagination: Pagination?
)

data class Genre(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("slug") val slug: String?
)

data class Pagination(
    @SerializedName("current_page") val currentPage: Int?,
    @SerializedName("per_page") val perPage: Int?,
    @SerializedName("total") val total: Int?,
    @SerializedName("total_pages") val totalPages: Int?
)
