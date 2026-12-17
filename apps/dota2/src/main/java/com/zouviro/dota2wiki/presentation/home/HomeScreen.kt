package com.zouviro.dota2wiki.presentation.home

import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zouviro.core.common.model.GameContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val dotaAccent = Color(0xFFC23B3A)

private data class DotaCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val symbol: String
)

private data class DotaFeaturedItem(
    val title: String,
    val category: String,
    val description: String,
    val symbol: String,
    val content: GameContent
)

private val dotaCategories = listOf(
    DotaCategory("heroes", "Heroes", "Discover every hero", "\u265F"),
    DotaCategory("items", "Items", "Equipment and item builds", "\u25C8"),
    DotaCategory("abilities", "Abilities", "Skills and abilities", "\u2727"),
    DotaCategory("guides", "Guides", "Tips and strategies", "\u25A4")
)

@Composable
fun HomeScreen(
    viewModel: Dota2ViewModel,
    language: String = "en",
    onCategoryClick: (String) -> Unit,
    onItemClick: (GameContent) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isFa = language == "fa"
    val searchQuery = state.searchQuery

    val filteredItems = remember(
        state.allContent,
        state.selectedCategory,
        language
    ) {
        state.allContent
            .filter { item ->
                state.selectedCategory == null ||
                    item.category.equals(state.selectedCategory, ignoreCase = true)
            }
            .take(6)
            .map { item ->
                val category = dotaCategories.firstOrNull {
                    it.id.equals(item.category, ignoreCase = true)
                }

                DotaFeaturedItem(
                    title = if (isFa) {
                        item.title.fa.ifBlank { item.title.en }
                    } else {
                        item.title.en.ifBlank { item.title.fa }
                    },
                    category = category?.let {
                        if (isFa) {
                            when (it.id) {
                                "heroes" -> "\u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646"
                                "items" -> "\u0622\u06cc\u062a\u0645\u200c\u0647\u0627"
                                "abilities" -> "\u062a\u0648\u0627\u0646\u0627\u06cc\u06cc\u200c\u0647\u0627"
                                "guides" -> "\u0631\u0627\u0647\u0646\u0645\u0627\u0647\u0627"
                                else -> item.category.uppercase()
                            }
                        } else {
                            it.title.uppercase()
                        }
                    } ?: item.category.uppercase(),
                    description = if (isFa) {
                        item.description.fa.ifBlank { item.description.en }
                    } else {
                        item.description.en.ifBlank { item.description.fa }
                    },
                    symbol = when (item.category.lowercase()) {
                        "heroes" -> "H"
                        "items" -> "I"
                        "abilities" -> "A"
                        "guides" -> "G"
                        else -> "D"
                    },
                    content = item
                )
            }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            HomeHeader(language)
        }

        item {
            WelcomeBanner(language)
        }

        item {
            DotaHeroSlider(language = language)
        }

        item {
            SearchSection(
                language = language,
                query = searchQuery,
                onQueryChange = viewModel::searchContent
            )
        }

        if (searchQuery.isBlank()) {
            item {
                CategorySection(
                    language = language,
                    selectedCategory = state.selectedCategory,
                    onCategorySelected = { category ->
                        if (state.selectedCategory == category) {
                            viewModel.clearCategory()
                        } else {
                            onCategoryClick(category)
                        }
                    }
                )
            }

            item {
                FeaturedSection(
                    language = language,
                    items = filteredItems,
                    onItemClick = onItemClick,
                    onViewAll = {
                        viewModel.clearCategory()
                        viewModel.searchContent("")
                    }
                )
            }
        }

        if (searchQuery.isNotBlank()) {
            item {
                SearchResultsSection(
                    language = language,
                    items = state.searchResults,
                    isSearching = state.isSearching,
                    error = state.searchError,
                    onItemClick = onItemClick
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(language: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = if (language == "fa") {
                    "\u062f\u0648\u062a\u0627 2"
                } else {
                    "DOTA 2"
                },
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )

            Text(
                text = if (language == "fa") {
                    "\u062f\u0627\u0646\u0634\u0646\u0627\u0645\u0647 \u062c\u0627\u0645\u0639\u0647 \u0628\u0627\u0632\u06cc\u06a9\u0646\u0627\u0646"
                } else {
                    "COMMUNITY WIKI"
                },
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "D2",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun WelcomeBanner(language: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .padding(22.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = if (language == "fa") {
                        "\u062f\u0627\u0646\u0634\u0646\u0627\u0645\u0647 \u062f\u0648\u062a\u0627 2"
                    } else {
                        "THE DOTA 2 WIKI"
                    },
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 6.dp
                    )
                )
            }

            Text(
                text = if (language == "fa") {
                    "\u062e\u0648\u0634 \u0622\u0645\u062f\u06cc\u060c \u0628\u0627\u0632\u06cc\u06a9\u0646!"
                } else {
                    "Welcome, Player!"
                },
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (language == "fa") {
                    "\u0647\u0631 \u0686\u06cc\u0632\u06cc \u06a9\u0647 \u0628\u0627\u06cc\u062f \u062f\u0631\u0628\u0627\u0631\u0647 \u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646\u060c \u0622\u06cc\u062a\u0645\u200c\u0647\u0627 \u0648 \u0627\u0633\u062a\u0631\u0627\u062a\u0698\u06cc \u062f\u0648\u062a\u0627 2 \u0628\u062f\u0627\u0646\u06cc\u062f."
                } else {
                    "Everything you need to know about Dota 2."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun SearchSection(
    language: String,
    query: String,
    onQueryChange: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (language == "fa") {
                "\u062f\u0646\u0628\u0627\u0644 \u0686\u06cc\u0632\u06cc \u0645\u06cc\u200c\u06af\u0631\u062f\u06cc\u061f"
            } else {
                "Find something"
            },
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text(
                    text = if (language == "fa") {
                        "\u062c\u0633\u062a\u062c\u0648\u06cc \u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646\u060c \u0622\u06cc\u062a\u0645\u200c\u0647\u0627\u060c \u062a\u0648\u0627\u0646\u0627\u06cc\u06cc\u200c\u0647\u0627..."
                    } else {
                        "Search heroes, items, abilities..."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Text(
                    text = "\u2315",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 26.sp
                )
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
    }
}

@Composable
private fun CategorySection(
    language: String,
    selectedCategory: String?,
    onCategorySelected: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = if (language == "fa") {
                "\u06a9\u0627\u0648\u0634 \u062f\u0631 \u062f\u0648\u062a\u0627 2"
            } else {
                "Explore Dota 2"
            },
            subtitle = if (language == "fa") {
                "\u062f\u0627\u0646\u0634\u0646\u0627\u0645\u0647 \u0628\u0627\u0632\u06cc \u0631\u0627 \u0645\u0631\u0648\u0631 \u06a9\u0646\u06cc\u062f"
            } else {
                "Browse the game encyclopedia"
            }
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            dotaCategories.chunked(2).forEach { rowCategories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowCategories.forEach { category ->
                        CategoryCard(
                            language = language,
                            category = category,
                            selected = selectedCategory == category.id,
                            onClick = {
                                onCategorySelected(if (selectedCategory == category.id) "All" else category.id)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    language: String,
    category: DotaCategory,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(112.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = category.symbol,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (language == "fa") {
                        when (category.id) {
                            "heroes" -> "\u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646"
                            "items" -> "\u0622\u06cc\u062a\u0645\u200c\u0647\u0627"
                            "abilities" -> "\u062a\u0648\u0627\u0646\u0627\u06cc\u06cc\u200c\u0647\u0627"
                            "guides" -> "\u0631\u0627\u0647\u0646\u0645\u0627\u0647\u0627"
                            else -> category.title
                        }
                    } else {
                        category.title
                    },
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (language == "fa") {
                        when (category.id) {
                            "heroes" -> "\u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646 \u062f\u0648\u062a\u0627 2"
                            "items" -> "\u062a\u062c\u0647\u06cc\u0632\u0627\u062a \u0648 \u0622\u06cc\u062a\u0645\u200c\u0647\u0627"
                            "abilities" -> "\u0645\u0647\u0627\u0631\u062a\u200c\u0647\u0627 \u0648 \u062a\u0648\u0627\u0646\u0627\u06cc\u06cc\u200c\u0647\u0627"
                            "guides" -> "\u0646\u06a9\u0627\u062a \u0648 \u0627\u0633\u062a\u0631\u0627\u062a\u0698\u06cc\u200c\u0647\u0627"
                            else -> category.subtitle
                        }
                    } else {
                        category.subtitle
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeaturedSection(
    language: String,
    items: List<DotaFeaturedItem>,
    onItemClick: (GameContent) -> Unit,
    onViewAll: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (language == "fa") {
                        "\u0645\u062d\u062a\u0648\u0627\u06cc \u0645\u0646\u062a\u062e\u0628"
                    } else {
                        "Featured Content"
                    },
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (language == "fa") {
                        "\u0645\u0648\u0636\u0648\u0639\u0627\u062a \u0645\u062d\u0628\u0648\u0628 \u0631\u0627 \u06a9\u0634\u0641 \u06a9\u0646\u06cc\u062f"
                    } else {
                        "Discover popular topics"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }

            Text(
                text = if (language == "fa") {
                    "\u0645\u0634\u0627\u0647\u062f\u0647 \u0647\u0645\u0647"
                } else {
                    "VIEW ALL"
                },
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onViewAll)
                    .padding(4.dp)
            )
        }

        if (items.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (language == "fa") {
                        "\u0645\u062d\u062a\u0648\u0627\u06cc \u0645\u0646\u0627\u0633\u0628\u06cc \u067e\u06cc\u062f\u0627 \u0646\u0634\u062f."
                    } else {
                        "No matching content found."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            items.forEach { item ->
                FeaturedCard(
                    item = item,
                    onClick = { onItemClick(item.content) }
                )
            }
        }
    }
}

@Composable
private fun FeaturedCard(
    item: DotaFeaturedItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .then(
                        if (
                            item.content.category.equals("heroes", true) ||
                            item.content.category.equals("items", true)
                        ) {
                            Modifier.width(112.dp).height(64.dp)
                        } else {
                            Modifier.size(76.dp)
                        }
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val context = LocalContext.current

                val imageBitmap by produceState<ImageBitmap?>(
                    initialValue = null,
                    key1 = item.content.image
                ) {
                    value = withContext(Dispatchers.IO) {
                        runCatching {
                            item.content.image?.let { imagePath ->
                                context.assets.open(imagePath).use {
                                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                                }
                            }
                        }.getOrNull()
                    }
                }

                imageBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } ?: Text(
                    text = item.symbol,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.category,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Text(
                    text = item.title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = item.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "\u203A",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 25.sp
            )
        }
    }
}
@Composable
private fun SearchResultsSection(
    language: String,
    items: List<GameContent>,
    isSearching: Boolean,
    error: String?,
    onItemClick: (GameContent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (language == "fa") "\u0646\u062a\u0627\u06cc\u062c \u062c\u0633\u062a\u062c\u0648" else "Search Results",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        when {
            isSearching -> Text(
                if (language == "fa") "\u062f\u0631 \u062d\u0627\u0644 \u062c\u0633\u062a\u062c\u0648..." else "Searching...",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            error != null -> Text(
                if (language == "fa") "\u062e\u0637\u0627\u06cc\u06cc \u062f\u0631 \u062c\u0633\u062a\u062c\u0648 \u0631\u062e \u062f\u0627\u062f." else error,
                color = MaterialTheme.colorScheme.error
            )

            items.isEmpty() -> Text(
                if (language == "fa") "\u0645\u062d\u062a\u0648\u0627\u06cc \u0645\u0646\u0627\u0633\u0628\u06cc \u067e\u06cc\u062f\u0627 \u0646\u0634\u062f." else "No matching content found.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            else -> items.forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(item) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (language == "fa") {
                                when (item.category.lowercase()) {
                                    "heroes" -> "\u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646"
                                    "items" -> "\u0622\u06cc\u062a\u0645\u200c\u0647\u0627"
                                    "abilities" -> "\u0642\u0627\u0628\u0644\u06cc\u062a\u200c\u0647\u0627"
                                    "guides" -> "\u0631\u0627\u0647\u0646\u0645\u0627\u0647\u0627"
                                    else -> item.category.uppercase()
                                }
                            } else {
                                item.category.uppercase()
                            },
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (language == "fa") {
                                item.title.fa.ifBlank { item.title.en }
                            } else {
                                item.title.en.ifBlank { item.title.fa }
                            },
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (language == "fa") {
                                item.description.fa.ifBlank { item.description.en }
                            } else {
                                item.description.en.ifBlank { item.description.fa }
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (item.tags.isNotEmpty()) {
                            Text(
                                text = item.tags.joinToString("  \u2022  "),
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun SectionHeader(
    title: String,
    subtitle: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = subtitle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}







