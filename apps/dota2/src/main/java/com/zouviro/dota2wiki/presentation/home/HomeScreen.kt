package com.zouviro.dota2wiki.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zouviro.core.common.model.GameContent

private val dotaRed = Color(0xFFC23B3A)

private data class DotaCategory(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val symbol: String
)

private val dotaCategories = listOf(
    DotaCategory("heroes", "Heroes", "قهرمانان", "Discover every hero", "قهرمانان دوتا ۲ را بشناسید", "♟"),
    DotaCategory("items", "Items", "آیتم‌ها", "Equipment and item builds", "آیتم‌ها و تجهیزات بازی", "◈"),
    DotaCategory("abilities", "Abilities", "توانایی‌ها", "Skills and abilities", "مهارت‌ها و توانایی‌ها", "✧"),
    DotaCategory("guides", "Guides", "راهنماها", "Tips and strategies", "آموزش و استراتژی", "▤")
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

    val filteredContent = if (state.selectedCategory == null) {
        state.allContent
    } else {
        state.allContent.filter {
            it.category.equals(state.selectedCategory, ignoreCase = true)
        }
    }

    val categoryTitle = dotaCategories.firstOrNull {
        it.id == state.selectedCategory
    }?.let {
        if (isFa) it.titleFa else it.titleEn
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "DOTA 2 WIKI",
                    color = dotaRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = if (isFa) "دنیای دوتا ۲" else "The World of Dota 2",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isFa) {
                        "دانشنامه جامع قهرمانان، آیتم‌ها و استراتژی‌ها"
                    } else {
                        "Your guide to heroes, items and strategies"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF351D20)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isFa) "به میدان نبرد خوش آمدید" else "WELCOME TO THE BATTLE",
                        color = Color(0xFFE6A09B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = if (isFa) "دانش خود را افزایش دهید." else "Master the battlefield.",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isFa) {
                            "قهرمانان را کشف کنید، آیتم‌ها را بشناسید و استراتژی خود را بسازید."
                        } else {
                            "Discover heroes, learn item builds and improve your strategy."
                        },
                        color = Color(0xFFD8C4C4),
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }

        item {
            DotaHeroSlider(language = language)
        }

        item {
            SearchSection(
                language = language,
                query = state.searchQuery,
                onQueryChange = viewModel::searchContent,
                onClear = { viewModel.searchContent("") }
            )
        }

        if (state.searchQuery.isNotBlank()) {
            item {
                SectionTitle(
                    title = if (isFa) "نتایج جست‌وجو" else "Search Results",
                    subtitle = if (isFa) {
                        "${state.searchResults.size} نتیجه پیدا شد"
                    } else {
                        "${state.searchResults.size} results found"
                    }
                )
            }

            when {
                state.isSearching -> item {
                    LoadingState(language)
                }

                state.searchError != null -> item {
                    Text(
                        text = if (isFa) "خطا در جست‌وجو. دوباره تلاش کنید." else "Search failed. Please try again.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }

                state.searchResults.isEmpty() -> item {
                    EmptyState(
                        language = language,
                        title = if (isFa) "نتیجه‌ای پیدا نشد" else "No results found",
                        subtitle = if (isFa) {
                            "نام قهرمان، آیتم یا توانایی دیگری را جست‌وجو کنید."
                        } else {
                            "Try another hero, item or ability name."
                        }
                    )
                }

                else -> items(state.searchResults, key = { it.id }) { content ->
                    ContentCard(
                        content = content,
                        isFa = isFa,
                        onClick = { onItemClick(content) }
                    )
                }
            }
        } else {
            item {
                SectionTitle(
                    title = if (isFa) "دسته‌بندی‌ها" else "Explore Categories",
                    subtitle = if (isFa) {
                        "بخش موردنظر خود را انتخاب کنید"
                    } else {
                        "Explore the Dota 2 universe"
                    }
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dotaCategories.chunked(2).forEach { rowCategories ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowCategories.forEach { category ->
                                CategoryCard(
                                    category = category,
                                    isFa = isFa,
                                    count = state.allContent.count {
                                        it.category.equals(category.id, true)
                                    },
                                    selected = state.selectedCategory == category.id,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onCategoryClick(category.id) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (categoryTitle != null) {
                                categoryTitle
                            } else if (isFa) {
                                "محتوای منتخب"
                            } else {
                                "Featured Content"
                            },
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (state.selectedCategory != null) {
                                if (isFa) "مطالب این دسته‌بندی" else "Content from this category"
                            } else {
                                if (isFa) "موضوعات پیشنهادی برای شروع" else "Discover something new"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }

                    if (state.selectedCategory != null) {
                        Text(
                            text = if (isFa) "نمایش همه" else "VIEW ALL",
                            color = dotaRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                viewModel.clearCategory()
                            }.padding(6.dp)
                        )
                    }
                }
            }

            when {
                state.isLoading -> item {
                    LoadingState(language)
                }

                state.error != null -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isFa) "بارگذاری محتوا ناموفق بود." else "Failed to load content.",
                            color = MaterialTheme.colorScheme.error
                        )
                        TextButton(onClick = viewModel::retry) {
                            Text(if (isFa) "تلاش دوباره" else "Retry")
                        }
                    }
                }

                filteredContent.isEmpty() -> item {
                    EmptyState(
                        language = language,
                        title = if (isFa) "هنوز محتوایی وجود ندارد" else "No content yet",
                        subtitle = if (isFa) {
                            "محتوای این بخش به‌زودی اضافه می‌شود."
                        } else {
                            "Content for this section will be added soon."
                        }
                    )
                }

                else -> items(
                    items = if (state.selectedCategory == null) filteredContent.take(6) else filteredContent,
                    key = { it.id }
                ) { content ->
                    ContentCard(
                        content = content,
                        isFa = isFa,
                        onClick = { onItemClick(content) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchSection(
    language: String,
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (language == "fa") "دنبال چیزی می‌گردی؟" else "Find something",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    text = if (language == "fa") {
                        "جست‌وجوی قهرمان، آیتم، توانایی..."
                    } else {
                        "Search heroes, items, abilities..."
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {
                Text(
                    text = "⌕",
                    color = dotaRed,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    Text(
                        text = "×",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 25.sp,
                        modifier = Modifier
                            .clickable(onClick = onClear)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                focusedBorderColor = dotaRed,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                cursorColor = dotaRed,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun CategoryCard(
    category: DotaCategory,
    isFa: Boolean,
    count: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(126.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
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
                color = dotaRed,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isFa) category.titleFa else category.titleEn,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isFa) category.descriptionFa else category.descriptionEn,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$count ${if (isFa) "مورد" else "items"}",
                    color = dotaRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ContentCard(
    content: GameContent,
    isFa: Boolean,
    onClick: () -> Unit
) {
    val title = if (isFa) content.title.fa.ifBlank { content.title.en } else content.title.en.ifBlank { content.title.fa }
    val description = if (isFa) content.description.fa.ifBlank { content.description.en } else content.description.en.ifBlank { content.description.fa }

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
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = content.category.uppercase(),
                    color = dotaRed,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (content.tags.isNotEmpty()) {
                    Text(
                        text = content.tags.take(3).joinToString("  •  "),
                        color = dotaRed.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "›",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 26.sp
            )
        }
    }
}

@Composable
private fun LoadingState(language: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            color = dotaRed,
            strokeWidth = 2.dp
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (language == "fa") "در حال بارگذاری..." else "Loading...",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun EmptyState(
    language: String,
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = "⌕",
                color = dotaRed,
                fontSize = 30.sp
            )
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
    }
}
