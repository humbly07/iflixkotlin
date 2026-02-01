package com.example.iflix.network

import com.example.iflix.models.ApiResponse
import com.example.iflix.models.Content
import com.example.iflix.models.ContentListResponse
import com.example.iflix.models.Playlist
import com.example.iflix.models.Comment
import com.example.iflix.models.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("auth/login.php")
    suspend fun login(@Body body: Map<String, String>): Response<LoginResponse>

    @POST("auth/register.php")
    suspend fun register(@Body body: Map<String, String>): Response<LoginResponse>

    @GET("content/list.php")
    suspend fun getContents(): Response<ContentListResponse>

    @GET("content/detail.php")
    suspend fun getContent(@Query("id") id: Int): Response<ApiResponse<Content>>

    @POST("content/create.php")
    suspend fun createContent(@Body body: Map<String, String>): Response<ApiResponse<Content>>

    @POST("content/update.php")
    suspend fun updateContent(@Body body: Map<String, String>): Response<ApiResponse<Content>>

    @POST("content/delete.php")
    suspend fun deleteContent(@Body body: Map<String, String>): Response<ApiResponse<Any>>

    // Playlists
    @GET("playlists/list.php")
    suspend fun getPlaylists(): Response<ApiResponse<List<Playlist>>>

    @GET("playlists/detail.php")
    suspend fun getPlaylist(@Query("id") id: Int): Response<ApiResponse<Playlist>>

    @POST("playlists/create.php")
    suspend fun createPlaylist(@Body body: Map<String, String>): Response<ApiResponse<Playlist>>

    @POST("playlists/update.php")
    suspend fun updatePlaylist(@Body body: Map<String, String>): Response<ApiResponse<Playlist>>

    @POST("playlists/delete.php")
    suspend fun deletePlaylist(@Body body: Map<String, String>): Response<ApiResponse<Any>>

    // Comments
    @GET("comments/list.php")
    suspend fun getComments(@Query("content_id") contentId: Int): Response<ApiResponse<List<Comment>>>

    @POST("comments/create.php")
    suspend fun createComment(@Body body: Map<String, String>): Response<ApiResponse<Comment>>

    @POST("comments/delete.php")
    suspend fun deleteComment(@Body body: Map<String, String>): Response<ApiResponse<Any>>
}
