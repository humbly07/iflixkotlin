package com.example.iflix.repository

import android.content.Context
import com.example.iflix.models.ApiResponse
import com.example.iflix.models.Playlist
import com.example.iflix.network.ApiClient
import com.example.iflix.network.ApiService

class PlaylistRepository {

    private fun getApi(context: Context): ApiService {
        return ApiClient.create(context).create(ApiService::class.java)
    }

    suspend fun list(context: Context): Result<List<Playlist>> {
        return try {
            val resp = getApi(context).getPlaylists()
            if (resp.isSuccessful) {
                Result.success(resp.body()?.data ?: emptyList())
            } else Result.failure(Exception("List failed: ${resp.code()}"))
        } catch (ex: Exception) { Result.failure(ex) }
    }

    suspend fun get(context: Context, id: Int): Result<Playlist> {
        return try {
            val resp = getApi(context).getPlaylist(id)
            if (resp.isSuccessful) resp.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty"))
            else Result.failure(Exception("Get failed: ${resp.code()}"))
        } catch (ex: Exception) { Result.failure(ex) }
    }

    suspend fun create(context: Context, title: String, description: String, isPublic: Int): Result<Playlist> {
        return try {
            val body = mapOf("title" to title, "description" to description, "is_public" to isPublic.toString())
            val resp = getApi(context).createPlaylist(body)
            if (resp.isSuccessful) resp.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty"))
            else Result.failure(Exception("Create failed: ${resp.code()}"))
        } catch (ex: Exception) { Result.failure(ex) }
    }

    suspend fun update(context: Context, id: Int, title: String, description: String, isPublic: Int): Result<Playlist> {
        return try {
            val body = mapOf("id" to id.toString(), "title" to title, "description" to description, "is_public" to isPublic.toString())
            val resp = getApi(context).updatePlaylist(body)
            if (resp.isSuccessful) resp.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty"))
            else Result.failure(Exception("Update failed: ${resp.code()}"))
        } catch (ex: Exception) { Result.failure(ex) }
    }

    suspend fun delete(context: Context, id: Int): Result<Boolean> {
        return try {
            val resp = getApi(context).deletePlaylist(mapOf("id" to id.toString()))
            if (resp.isSuccessful) Result.success(true) else Result.failure(Exception("Delete failed: ${resp.code()}"))
        } catch (ex: Exception) { Result.failure(ex) }
    }
}
