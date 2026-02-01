package com.example.iflix.repository

import android.content.Context
import com.example.iflix.models.Comment
import com.example.iflix.network.ApiClient
import com.example.iflix.network.ApiService

class CommentRepository {

    private fun getApi(context: Context): ApiService {
        return ApiClient.create(context).create(ApiService::class.java)
    }

    suspend fun listForContent(context: Context, contentId: Int): Result<List<Comment>> {
        return try {
            val resp = getApi(context).getComments(contentId)
            if (resp.isSuccessful) Result.success(resp.body()?.data ?: emptyList())
            else Result.failure(Exception("List failed: ${resp.code()}"))
        } catch (ex: Exception) { Result.failure(ex) }
    }

    suspend fun create(context: Context, contentId: Int, text: String): Result<Comment> {
        return try {
            val resp = getApi(context).createComment(mapOf("content_id" to contentId.toString(), "comment" to text))
            if (resp.isSuccessful) resp.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty"))
            else Result.failure(Exception("Create failed: ${resp.code()}"))
        } catch (ex: Exception) { Result.failure(ex) }
    }

    suspend fun delete(context: Context, id: Int): Result<Boolean> {
        return try {
            val resp = getApi(context).deleteComment(mapOf("id" to id.toString()))
            if (resp.isSuccessful) Result.success(true) else Result.failure(Exception("Delete failed: ${resp.code()}"))
        } catch (ex: Exception) { Result.failure(ex) }
    }
}
