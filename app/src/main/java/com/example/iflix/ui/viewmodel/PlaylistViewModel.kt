package com.example.iflix.ui.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iflix.models.Playlist
import com.example.iflix.repository.PlaylistRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Playlist-related screens
 * Manages playlist list, detail, create, update, and delete operations
 */
class PlaylistViewModel : ViewModel() {

    private val repository = PlaylistRepository()

    // Playlist list state
    private val _playlists = MutableLiveData<List<Playlist>>()
    val playlists: LiveData<List<Playlist>> = _playlists

    // Single playlist detail state
    private val _playlist = MutableLiveData<Playlist?>()
    val playlist: LiveData<Playlist?> = _playlist

    // Loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Error state
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Operation success state
    private val _operationResult = MutableLiveData<Boolean>()
    val operationResult: LiveData<Boolean> = _operationResult

    /**
     * Load all playlists
     */
    fun loadPlaylists(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.list(context)
            _isLoading.value = false

            result.fold(
                onSuccess = { playlistList: List<Playlist> ->
                    _playlists.value = playlistList
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to load playlists"
                    _playlists.value = emptyList()
                }
            )
        }
    }

    /**
     * Load a single playlist by ID
     */
    fun loadPlaylist(context: Context, id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.get(context, id)
            _isLoading.value = false

            result.fold(
                onSuccess = { playlistItem: Playlist ->
                    _playlist.value = playlistItem
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to load playlist details"
                    _playlist.value = null
                }
            )
        }
    }

    /**
     * Create new playlist
     */
    fun createPlaylist(context: Context, title: String, description: String, isPublic: Int = 0) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.create(context, title, description, isPublic)
            _isLoading.value = false

            result.fold(
                onSuccess = { newPlaylist: Playlist ->
                    val currentList = _playlists.value.orEmpty().toMutableList()
                    currentList.add(0, newPlaylist)
                    _playlists.value = currentList
                    _operationResult.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to create playlist"
                    _operationResult.value = false
                }
            )
        }
    }

    /**
     * Update existing playlist
     */
    fun updatePlaylist(context: Context, id: Int, title: String, description: String, isPublic: Int = 0) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.update(context, id, title, description, isPublic)
            _isLoading.value = false

            result.fold(
                onSuccess = { updatedPlaylist: Playlist ->
                    val currentList = _playlists.value.orEmpty().toMutableList()
                    val index = currentList.indexOfFirst { it.id == id }
                    if (index != -1) {
                        currentList[index] = updatedPlaylist
                        _playlists.value = currentList
                    }
                    _playlist.value = updatedPlaylist
                    _operationResult.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to update playlist"
                    _operationResult.value = false
                }
            )
        }
    }

    /**
     * Delete playlist
     */
    fun deletePlaylist(context: Context, id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.delete(context, id)
            _isLoading.value = false

            result.fold(
                onSuccess = {
                    val currentList = _playlists.value.orEmpty().toMutableList()
                    currentList.removeAll { it.id == id }
                    _playlists.value = currentList
                    _operationResult.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "Failed to delete playlist"
                    _operationResult.value = false
                }
            )
        }
    }

    /**
     * Refresh playlist list
     */
    fun refresh(context: Context) {
        loadPlaylists(context)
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
     * Clear playlist detail (when navigating away)
     */
    fun clearPlaylistDetail() {
        _playlist.value = null
    }
}
