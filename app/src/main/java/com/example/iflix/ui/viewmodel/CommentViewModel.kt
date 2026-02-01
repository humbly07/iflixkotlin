package com.example.iflix.ui.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iflix.models.Comment
import com.example.iflix.repository.CommentRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Comment-related screens
 * Manages comment list, create, and delete operations
 */
class CommentViewModel : ViewModel() {

    private val repository = CommentRepository()

    // Comments list state
    private val _comments = MutableLiveData<List<Comment>>()
    val comments: LiveData<List<Comment>> = _comments

    // Loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Error state
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Operation success state
    private val _operationResult = MutableLiveData<Boolean>()
    val operationResult: LiveData<Boolean> = _operationResult

    // Current content ID
    private var currentContentId: Int = 0

    /**
     * Load comments for a specific content
     */
    fun loadComments(context: Context, contentId: Int) {
        currentContentId = contentId
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.listForContent(context, contentId)
            _isLoading.value = false

            result.fold(
                onSuccess = { commentList: List<Comment> ->
                    _comments.value = commentList
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to load comments"
                    _comments.value = emptyList()
                }
            )
        }
    }

    /**
     * Refresh comments for current content
     */
    fun refresh(context: Context) {
        if (currentContentId > 0) {
            loadComments(context, currentContentId)
        }
    }

    /**
     * Create a new comment
     */
    fun createComment(context: Context, contentId: Int, text: String) {
        if (text.isBlank()) {
            _error.value = "Comment cannot be empty"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.create(context, contentId, text)
            _isLoading.value = false

            result.fold(
                onSuccess = { newComment: Comment ->
                    val currentList = _comments.value.orEmpty().toMutableList()
                    currentList.add(0, newComment)
                    _comments.value = currentList
                    _operationResult.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to post comment"
                    _operationResult.value = false
                }
            )
        }
    }

    /**
     * Delete a comment
     */
    fun deleteComment(context: Context, commentId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.delete(context, commentId)
            _isLoading.value = false

            result.fold(
                onSuccess = {
                    val currentList = _comments.value.orEmpty().toMutableList()
                    currentList.removeAll { it.id == commentId }
                    _comments.value = currentList
                    _operationResult.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to delete comment"
                    _operationResult.value = false
                }
            )
        }
    }

    /**
     * Check if user can delete a comment
     * Returns true if current user is the comment owner or admin
     */
    fun canDeleteComment(comment: Comment, currentUserId: Int?, userRole: String?): Boolean {
        // Admin can delete any comment
        if (userRole == "admin") return true
        
        // User can delete their own comment
        if (currentUserId != null && comment.userId == currentUserId) return true
        
        return false
    }

    /**
     * Clear error state
     */
    fun clearError() {
        _error.value = null
    }

    /**
     * Reset operation result
     */
    fun resetOperationResult() {
        _operationResult.value = false
    }

    /**
     * Clear comments (when navigating away)
     */
    fun clearComments() {
        _comments.value = emptyList()
        currentContentId = 0
    }
}
