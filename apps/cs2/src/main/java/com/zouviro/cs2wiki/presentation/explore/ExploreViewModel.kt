package com.zouviro.cs2wiki.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zouviro.core.common.model.GameContent
import com.zouviro.games.cs2.content.Cs2ContentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExploreCategoryUiModel(
    val id: String,
    val title: String,
    val description: String,
    val itemCount: Int = 0
)

data class ExploreUiState(
    val categories: List<ExploreCategoryUiModel> = emptyList(),
    val allContent: List<GameContent> = emptyList(),
    val selectedCategory: String? = null,
    val items: List<GameContent> = emptyList(),
    val selectedItem: GameContent? = null,
    val openedFromFavorites: Boolean = false,
    val openedFromHome: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val searchResults: List<GameContent> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: String? = null
)

class ExploreViewModel(
    private val repository: Cs2ContentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val allItems = repository.getAll()
                val categories = listOf(
                    ExploreCategoryUiModel("weapon", "Weapons", "Rifles, pistols and equipment", allItems.count { it.category.equals("weapon", ignoreCase = true) }),
                    ExploreCategoryUiModel("knifes", "Knifes", "CS2 knives and blades", allItems.count { it.category.equals("knifes", ignoreCase = true) }),
                    ExploreCategoryUiModel("equipment", "Equipment", "Grenades and tactical equipment", allItems.count { it.category.equals("equipment", ignoreCase = true) }),
                    ExploreCategoryUiModel("map", "Maps", "Explore competitive battlefields", allItems.count { it.category.equals("map", ignoreCase = true) }),
                    ExploreCategoryUiModel("rank", "Ranks", "Competitive ranking system", allItems.count { it.category.equals("rank", ignoreCase = true) }),
                    ExploreCategoryUiModel("guide", "Guides", "Tips for players", allItems.count { it.category.equals("guide", ignoreCase = true) })
                )

                _uiState.value = _uiState.value.copy(
                    categories = categories,
                    allContent = allItems,
                    isLoading = false
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Unable to load game content"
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
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message
                )
            }
        }
    }

    fun selectItem(item: GameContent) {
        _uiState.value = _uiState.value.copy(selectedItem = item)
    }

    fun openItem(
        item: GameContent,
        fromFavorites: Boolean = false,
        fromHome: Boolean = false
    ) {
        _uiState.value = _uiState.value.copy(
            selectedItem = item,
            openedFromFavorites = fromFavorites,
            openedFromHome = fromHome
        )
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedCategory = null,
            selectedItem = null,
            openedFromFavorites = false
        )
    }

    fun clearItemSelection() {
        _uiState.value = _uiState.value.copy(
            selectedItem = null,
            openedFromFavorites = false,
            openedFromHome = false
        )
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
                        searchError = exception.message
                    )
                }
            }
        }
    }

    fun retry() {
        val category = _uiState.value.selectedCategory
        if (category != null) {
            selectCategory(category)
        }
    }

    companion object {
        fun factory(repository: Cs2ContentRepository): androidx.lifecycle.ViewModelProvider.Factory =
            object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ExploreViewModel(repository) as T
                }
            }
    }
}
