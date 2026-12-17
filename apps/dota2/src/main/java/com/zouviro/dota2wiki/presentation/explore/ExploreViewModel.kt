package com.zouviro.dota2wiki.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zouviro.core.common.model.GameContent
import com.zouviro.games.dota2.content.Dota2ContentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DotaExploreCategory(
    val id: String,
    val title: String,
    val description: String,
    val itemCount: Int = 0
)

data class DotaExploreUiState(
    val categories: List<DotaExploreCategory> = emptyList(),
    val allContent: List<GameContent> = emptyList(),
    val selectedCategory: String? = null,
    val items: List<GameContent> = emptyList(),
    val selectedItem: GameContent? = null,
    val openedFromFavorites: Boolean = false,
    val openedFromHome: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

class Dota2ExploreViewModel(
    private val repository: Dota2ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DotaExploreUiState())
    val uiState: StateFlow<DotaExploreUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val allItems = repository.getAll()

                val categories = listOf(
                    DotaExploreCategory(
                        "heroes",
                        "Heroes",
                        "Discover heroes, roles and attributes",
                        allItems.count { it.category.equals("heroes", true) }
                    ),
                    DotaExploreCategory(
                        "items",
                        "Items",
                        "Explore equipment and useful items",
                        allItems.count { it.category.equals("items", true) }
                    ),
                    DotaExploreCategory(
                        "abilities",
                        "Abilities",
                        "Learn about hero abilities",
                        allItems.count { it.category.equals("abilities", true) }
                    ),
                    DotaExploreCategory(
                        "guides",
                        "Guides",
                        "Improve your gameplay with guides",
                        allItems.count { it.category.equals("guides", true) }
                    )
                )

                _uiState.value = _uiState.value.copy(
                    categories = categories,
                    allContent = allItems,
                    isLoading = false,
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unable to load Dota 2 content"
                )
            }
        }
    }

    fun selectCategory(categoryId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedCategory = categoryId,
                selectedItem = null,
                isLoading = true,
                error = null
            )

            try {
                val items = repository.getByCategory(categoryId)
                _uiState.value = _uiState.value.copy(
                    items = items,
                    isLoading = false
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unable to load category"
                )
            }
        }
    }

    fun selectItem(item: GameContent) {
        _uiState.value = _uiState.value.copy(
            selectedItem = item,
            openedFromFavorites = false,
            openedFromHome = false
        )
    }

    fun openItem(
        item: GameContent,
        fromFavorites: Boolean = false,
        fromHome: Boolean = false
    ) {
        _uiState.value = _uiState.value.copy(
            selectedItem = item,
            selectedCategory = item.category,
            openedFromFavorites = fromFavorites,
            openedFromHome = fromHome
        )
    }

    fun clearItemSelection() {
        _uiState.value = _uiState.value.copy(
            selectedItem = null,
            openedFromFavorites = false,
            openedFromHome = false
        )
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedCategory = null,
            selectedItem = null,
            openedFromFavorites = false,
            openedFromHome = false,
            items = emptyList()
        )
    }

    fun retry() {
        val category = _uiState.value.selectedCategory
        if (category == null) {
            loadCategories()
        } else {
            selectCategory(category)
        }
    }

    companion object {
        fun factory(
            repository: Dota2ContentRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    return Dota2ExploreViewModel(repository) as T
                }
            }
    }
}

