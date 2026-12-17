package com.zouviro.dota2wiki.presentation.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zouviro.core.common.model.GameContent
import com.zouviro.core.ui.components.AppCard
import com.zouviro.core.ui.components.AppPageTitle

@Composable
fun FavoritesScreen(
    viewModel: Dota2FavoritesViewModel,
    language: String,
    onItemClick: (GameContent) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AppPageTitle(
                title = if (language == "fa") {
                    "\u0639\u0644\u0627\u0642\u0647\u200c\u0645\u0646\u062f\u06cc\u200c\u0647\u0627"
                } else {
                    "Favorites"
                },
                subtitle = if (language == "fa") {
                    "\u0645\u062d\u062a\u0648\u0627\u06cc \u0630\u062e\u06cc\u0631\u0647\u200c\u0634\u062f\u0647 Dota 2"
                } else {
                    "Your saved Dota 2 content"
                }
            )
        }

        when {
            state.isLoading -> {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            state.error != null -> {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.error ?: "Unable to load favorites",
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        IconButton(onClick = viewModel::refresh) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Retry",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            state.items.isEmpty() -> {
                item { EmptyFavorites(language) }
            }

            else -> {
                items(state.items, key = { it.id }) { favorite ->
                    FavoriteCard(
                        item = favorite,
                        language = language,
                        onClick = { onItemClick(favorite) },
                        onRemove = { viewModel.removeFavorite(favorite.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFavorites(language: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = if (language == "fa") {
                    "\u0647\u0646\u0648\u0632 \u0645\u0648\u0631\u062f\u06cc \u0630\u062e\u06cc\u0631\u0647 \u0646\u06a9\u0631\u062f\u0647\u200c\u0627\u06cc"
                } else {
                    "No favorites yet"
                },
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (language == "fa") {
                    "\u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646\u060c \u0622\u06cc\u062a\u0645\u200c\u0647\u0627 \u0648 \u0631\u0627\u0647\u0646\u0645\u0627\u0647\u0627 \u0631\u0627 \u0627\u0632 \u0628\u062e\u0634 Explore \u0630\u062e\u06cc\u0631\u0647 \u06a9\u0646."
                } else {
                    "Save heroes, items, abilities and guides from Explore to find them here later."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun FavoriteCard(
    item: GameContent,
    language: String,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    AppCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                start = 16.dp,
                end = 8.dp,
                top = 12.dp,
                bottom = 12.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (language == "fa") item.title.fa else item.title.en,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (language == "fa") item.description.fa else item.description.en,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    maxLines = 2
                )
                Text(
                    text = categoryTitle(item.category, language),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = if (language == "fa") {
                        "\u062d\u0630\u0641 \u0627\u0632 \u0639\u0644\u0627\u0642\u0647\u200c\u0645\u0646\u062f\u06cc\u200c\u0647\u0627"
                    } else {
                        "Remove from favorites"
                    },
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = if (language == "fa") {
                    "\u0645\u0634\u0627\u0647\u062f\u0647 \u062c\u0632\u0626\u06cc\u0627\u062a"
                } else {
                    "View details"
                },
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun categoryTitle(category: String, language: String): String {
    if (language != "fa") return category.replaceFirstChar { it.uppercase() }

    return when (category) {
        "heroes" -> "\u0642\u0647\u0631\u0645\u0627\u0646"
        "items" -> "\u0622\u06cc\u062a\u0645"
        "abilities" -> "\u0642\u0627\u0628\u0644\u06cc\u062a"
        "guides" -> "\u0631\u0627\u0647\u0646\u0645\u0627"
        else -> category
    }
}
