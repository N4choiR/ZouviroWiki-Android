package com.zouviro.dota2wiki.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouviro.core.common.model.GameContent
import com.zouviro.games.dota2.content.Dota2ContentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Dota2HomeUiState(
    val allContent: List<GameContent> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<GameContent> = emptyList(),
    val selectedCategory: String? = null,
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,
    val error: String? = null,
    val searchError: String? = null
)

class Dota2ViewModel(
    private val repository: Dota2ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(Dota2HomeUiState())
    val uiState: StateFlow<Dota2HomeUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadContent()
    }

    private fun loadContent() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val content = repository.getAll()
                _uiState.value = _uiState.value.copy(
                    allContent = content,
                    isLoading = false
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Unable to load Dota 2 content"
                )
            }
        }
    }

    fun selectCategory(category: String) {
        val current = _uiState.value.selectedCategory
        _uiState.value = _uiState.value.copy(
            selectedCategory = if (current == category) null else category
        )
    }

    fun clearCategory() {
        _uiState.value = _uiState.value.copy(selectedCategory = null)
    }

    fun searchContent(query: String) {
        searchJob?.cancel()

        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            searchResults = emptyList(),
            isSearching = query.isNotBlank(),
            searchError = null
        )

        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(isSearching = false)
            return
        }

        searchJob = viewModelScope.launch {
            try {
                delay(250)
                val results = repository.search(query)

                if (_uiState.value.searchQuery == query) {
                    _uiState.value = _uiState.value.copy(
                        searchResults = results,
                        isSearching = false
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (_uiState.value.searchQuery == query) {
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        searchError = exception.message ?: "Search failed"
                    )
                }
            }
        }
    }

    fun retry() {
        loadContent()
    }

    companion object {
        fun factory(repository: Dota2ContentRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return Dota2ViewModel(repository) as T
                }
            }
    }
}
