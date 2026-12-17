package com.zouviro.dota2wiki.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouviro.core.common.model.GameContent
import com.zouviro.core.database.preferences.FavoritesPreferencesRepository
import com.zouviro.games.dota2.content.Dota2ContentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class DotaFavoritesUiState(
    val items: List<GameContent> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class Dota2FavoritesViewModel(
    private val favoritesRepository: FavoritesPreferencesRepository,
    private val contentRepository: Dota2ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DotaFavoritesUiState())
    val uiState: StateFlow<DotaFavoritesUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoritesRepository.favoriteIds
                .catch { exception ->
                    if (exception is CancellationException) throw exception
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Unable to load favorites"
                    )
                }
                .collect { favoriteIds ->
                    loadFavoriteItems(favoriteIds)
                }
        }
    }

    private suspend fun loadFavoriteItems(favoriteIds: Set<String>) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        try {
            val allItems = contentRepository.getAll()
            _uiState.value = DotaFavoritesUiState(
                items = allItems.filter { it.id in favoriteIds },
                isLoading = false
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = exception.message ?: "Unable to load favorite content"
            )
        }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch {
            favoritesRepository.removeFavorite(id)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                loadFavoriteItems(favoritesRepository.favoriteIds.first())
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unable to refresh favorites"
                )
            }
        }
    }

    companion object {
        fun factory(
            favoritesRepository: FavoritesPreferencesRepository,
            contentRepository: Dota2ContentRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(Dota2FavoritesViewModel::class.java)) {
                        return Dota2FavoritesViewModel(
                            favoritesRepository,
                            contentRepository
                        ) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
    }
}
