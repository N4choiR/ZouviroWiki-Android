package com.zouviro.cs2wiki.presentation.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.zouviro.core.ui.components.AppPageTitle
import com.zouviro.core.ui.components.AppCard

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    language: String,
    onItemClick: (GameContent) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AppPageTitle(
                title = if (language == "fa") "علاقه‌مندی‌ها" else "Favorites",
                subtitle = if (language == "fa") "محتوای ذخیره‌شده کانتر استرایک ۲" else "Your saved Counter-Strike 2 content"
            )
        }

        when {
            state.isLoading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (language == "fa") "بارگذاری علاقه‌مندی‌ها ناموفق بود" else (state.error ?: "Unable to load favorites"),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )

                        IconButton(
                            onClick = viewModel::refresh
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = if (language == "fa") "تلاش دوباره" else "Retry",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            state.items.isEmpty() -> {
                item {
                    EmptyFavorites(language)
                }
            }

            else -> {
                items(
                    items = state.items,
                    key = { it.id }
                ) { favorite ->
                    FavoriteCard(
                        item = favorite,
                        language = language,
                        onClick = {
                            onItemClick(favorite)
                        },
                        onRemove = {
                            viewModel.removeFavorite(favorite.id)
                        }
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(4.dp)
                )

                Text(
                    text = if (language == "fa") "هنوز علاقه‌مندی‌ای ثبت نشده" else "No favorites yet",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (language == "fa") "سلاح‌ها، نقشه‌ها و راهنماها را ذخیره کن تا بعداً از اینجا به آن‌ها دسترسی داشته باشی." else "Save weapons, maps and guides to find them here later.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
            }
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
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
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
                    text = if (language == "fa") when (item.category) { "weapon" -> "سلاح"; "equipment" -> "تجهیزات"; "map" -> "نقشه"; "rank" -> "رتبه"; "guide" -> "راهنما"; else -> item.category } else item.category.replaceFirstChar { it.uppercase() },
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(
                onClick = onRemove
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = if (language == "fa") "حذف از علاقه‌مندی‌ها" else "Remove from favorites",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = if (language == "fa") "مشاهده جزئیات" else "View details",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

