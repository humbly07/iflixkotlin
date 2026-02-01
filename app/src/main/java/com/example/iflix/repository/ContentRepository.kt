package com.example.iflix.repository

import android.content.Context
import com.example.iflix.models.ApiResponse
import com.example.iflix.models.Content
import com.example.iflix.models.ContentListResponse
import com.example.iflix.network.ApiClient
import com.example.iflix.network.ApiService

class ContentRepository {

    private fun getApi(context: Context): ApiService {
        return ApiClient.create(context).create(ApiService::class.java)
    }

    suspend fun list(context: Context): Result<List<Content>> {
        return try {
            val resp = getApi(context).getContents()
            if (resp.isSuccessful) {
                val body: ContentListResponse? = resp.body()
                Result.success(body?.data?.content ?: emptyList())
            } else {
                Result.failure(Exception("List failed: ${resp.code()}"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    suspend fun get(context: Context, id: Int): Result<Content> {
        return try {
            val resp = getApi(context).getContent(id)
            if (resp.isSuccessful) {
                val body = resp.body()
                body?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty content"))
            } else {
                Result.failure(Exception("Get failed: ${resp.code()}"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    suspend fun create(context: Context, title: String, description: String): Result<Content> {
        return try {
            val body = mapOf("title" to title, "description" to description)
            val resp = getApi(context).createContent(body)
            if (resp.isSuccessful) {
                val data = resp.body()?.data
                data?.let { Result.success(it) } ?: Result.failure(Exception("Create returned empty"))
            } else {
                Result.failure(Exception("Create failed: ${resp.code()}"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    suspend fun update(context: Context, id: Int, title: String, description: String): Result<Content> {
        return try {
            val body = mapOf("id" to id.toString(), "title" to title, "description" to description)
            val resp = getApi(context).updateContent(body)
            if (resp.isSuccessful) {
                val data = resp.body()?.data
                data?.let { Result.success(it) } ?: Result.failure(Exception("Update returned empty"))
            } else {
                Result.failure(Exception("Update failed: ${resp.code()}"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    suspend fun delete(context: Context, id: Int): Result<Boolean> {
        return try {
            val body = mapOf("id" to id.toString())
            val resp = getApi(context).deleteContent(body)
            if (resp.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Delete failed: ${resp.code()}"))
            }
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }
}
