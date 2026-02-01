package com.example.iflix.ui.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iflix.models.Content
import com.example.iflix.repository.ContentRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Content-related screens
 * Manages content list, detail, create, update, delete, and shorts operations
 */
class ContentViewModel : ViewModel() {

    private val repository = ContentRepository()

    // Content list state
    private val _contents = MutableLiveData<List<Content>>()
    val contents: LiveData<List<Content>> = _contents

    // Shorts list state (for TikTok-style vertical scrolling)
    private val _shorts = MutableLiveData<List<Content>>()
    val shorts: LiveData<List<Content>> = _shorts

    // Single content detail state
    private val _content = MutableLiveData<Content?>()
    val content: LiveData<Content?> = _content

    // Loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Error state
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Operation success state (for create, update, delete)
    private val _operationResult = MutableLiveData<Boolean>()
    val operationResult: LiveData<Boolean> = _operationResult

    // Pagination state
    private val _page = MutableLiveData<Int>(1)
    val page: LiveData<Int> = _page

    private val _hasMorePages = MutableLiveData<Boolean>(true)
    val hasMorePages: LiveData<Boolean> = _hasMorePages

    /**
     * Load all content from repository
     */
    fun loadContents(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.list(context)
            _isLoading.value = false

            result.fold(
                onSuccess = { contentList: List<Content> ->
                    _contents.value = contentList
                    _hasMorePages.value = contentList.isNotEmpty()
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to load content"
                    _contents.value = emptyList()
                }
            )
        }
    }

    /**
     * Load shorts (TikTok-style vertical scrolling content)
     * Filters content with contentType = "short" or has video_url
     */
    fun loadShorts(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.list(context)
            _isLoading.value = false

            result.fold(
                onSuccess = { contentList: List<Content> ->
                    // Filter shorts - content with video_url or contentType = "short"
                    val shortsList = contentList.filter { 
                        it.isShort() || it.contentType?.lowercase() == "short"
                    }
                    _shorts.value = shortsList.ifEmpty {
                        // If no dedicated shorts, use first 10 content items as demo
                        contentList.take(10).map { it.copy(
                            creatorName = "@user${it.id}",
                            viewCount = (100..10000).random(),
                            likeCount = (10..1000).random(),
                            commentCount = (1..100).random()
                        )}
                    }
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to load shorts"
                    _shorts.value = emptyList()
                }
            )
        }
    }

    /**
     * Load content with pagination support
     */
    fun loadContentsWithPagination(context: Context, pageNumber: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.list(context)
            _isLoading.value = false

            result.fold(
                onSuccess = { contentList: List<Content> ->
                    _page.value = pageNumber
                    if (pageNumber == 1) {
                        _contents.value = contentList
                    } else {
                        val currentList = _contents.value.orEmpty()
                        _contents.value = currentList + contentList
                    }
                    _hasMorePages.value = contentList.isNotEmpty()
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to load content"
                }
            )
        }
    }

    /**
     * Load a single content item by ID
     */
    fun loadContent(context: Context, id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.get(context, id)
            _isLoading.value = false

            result.fold(
                onSuccess = { contentItem: Content ->
                    _content.value = contentItem
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to load content details"
                    _content.value = null
                }
            )
        }
    }

    /**
     * Create new content
     */
    fun createContent(context: Context, title: String, description: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.create(context, title, description)
            _isLoading.value = false

            result.fold(
                onSuccess = { newContent: Content ->
                    // Add to current list
                    val currentList = _contents.value.orEmpty().toMutableList()
                    currentList.add(0, newContent)
                    _contents.value = currentList
                    _operationResult.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to create content"
                    _operationResult.value = false
                }
            )
        }
    }

    /**
     * Update existing content
     */
    fun updateContent(context: Context, id: Int, title: String, description: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.update(context, id, title, description)
            _isLoading.value = false

            result.fold(
                onSuccess = { updatedContent: Content ->
                    // Update in current list
                    val currentList = _contents.value.orEmpty().toMutableList()
                    val index = currentList.indexOfFirst { it.id == id }
                    if (index != -1) {
                        currentList[index] = updatedContent
                        _contents.value = currentList
                    }
                    _content.value = updatedContent
                    _operationResult.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to update content"
                    _operationResult.value = false
                }
            )
        }
    }

    /**
     * Delete content
     */
    fun deleteContent(context: Context, id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.delete(context, id)
            _isLoading.value = false

            result.fold(
                onSuccess = {
                    // Remove from current list
                    val currentList = _contents.value.orEmpty().toMutableList()
                    currentList.removeAll { it.id == id }
                    _contents.value = currentList
                    _operationResult.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to delete content"
                    _operationResult.value = false
                }
            )
        }
    }

    /**
     * Refresh content list
     */
    fun refresh(context: Context) {
        _page.value = 1
        _hasMorePages.value = true
        loadContents(context)
    }

    /**
     * Refresh shorts list
     */
    fun refreshShorts(context: Context) {
        loadShorts(context)
    }

    /**
     * Load next page
     */
    fun loadNextPage(context: Context) {
        val currentPage = _page.value ?: 1
        if (_hasMorePages.value == true) {
            loadContentsWithPagination(context, currentPage + 1)
        }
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
     * Clear content detail (when navigating away)
     */
    fun clearContentDetail() {
        _content.value = null
    }

    /**
     * Clear shorts (when navigating away)
     */
    fun clearShorts() {
        _shorts.value = emptyList()
    }
}
