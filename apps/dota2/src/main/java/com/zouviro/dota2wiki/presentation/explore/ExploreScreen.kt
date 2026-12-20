package com.zouviro.dota2wiki.presentation.explore

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults

import androidx.compose.material.icons.filled.ArrowForward

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zouviro.core.common.model.GameContent
import com.zouviro.core.ui.components.AppCard
import com.zouviro.core.ui.components.AppPageTitle
import com.zouviro.core.ui.components.GameImage

@Composable
fun ExploreScreen(
    language: String,
    viewModel: Dota2ExploreViewModel,
    favoriteIds: Set<String>,
    onDetailBack: () -> Unit,
    onFavoriteToggle: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()


    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.selectedItem != null -> {
                ContentDetail(
                    language = language,
                    item = state.selectedItem!!,
                    isFavorite = state.selectedItem!!.id in favoriteIds,
                    onFavoriteToggle = {
                        onFavoriteToggle(state.selectedItem!!.id)
                    },
                    onBack = onDetailBack
                )
            }

            state.selectedCategory != null -> {
                ContentList(
                    language = language,
                    categoryId = state.selectedCategory!!,
                    items = state.items,
                    favoriteIds = favoriteIds,
                    isLoading = state.isLoading,
                    error = state.error,
                    onBack = viewModel::clearSelection,
                    onRetry = viewModel::retry,
                    onItemClick = viewModel::selectItem,
                    onFavoriteToggle = onFavoriteToggle
                )
            }

            else -> {
                CategoryList(
                    language = language,
                    categories = state.categories,
                    allContent = state.allContent,
                    isLoading = state.isLoading,
                    error = state.error,
                    onCategoryClick = viewModel::selectCategory,
                    onRetry = viewModel::retry
                )
            }
        }
    }
}
@Composable
private fun CategoryList(
    language: String,
    categories: List<DotaExploreCategory>,
    allContent: List<GameContent>,
    isLoading: Boolean,
    error: String?,
    onCategoryClick: (String) -> Unit,
    onRetry: () -> Unit
) {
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
                title = if (language == "fa") "\u06a9\u0627\u0648\u0634" else "Explore",
                subtitle = if (language == "fa") {
                    "دانشنامه دوتا ۲ را مرور کنید"
                } else {
                    "Browse the Dota 2 encyclopedia"
                }
            )
        }

        if (isLoading) {
            item {
                LoadingContent()
            }
        } else if (error != null) {
            item {
                ErrorContent(
                    message = error,
                    onRetry = onRetry
                )
            }
        } else {
            items(
                items = categories,
                key = { it.id }
            ) { category ->
                CategoryCard(
                    category = category,
                    previewImage = null,
                    language = language,
                    onClick = {
                        onCategoryClick(category.id)
                    }
                )
            }
        }
    }
}
@Composable
private fun CategoryCard(
    category: DotaExploreCategory,
    previewImage: String?,
    language: String,
    onClick: () -> Unit
) {
    val title = when (category.id) {
        "heroes" -> if (language == "fa") "\u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646" else "Heroes"
        "items" -> if (language == "fa") "\u0622\u06cc\u062a\u0645\u200c\u0647\u0627" else "Items"
        "abilities" -> if (language == "fa") "\u0642\u0627\u0628\u0644\u06cc\u062a\u200c\u0647\u0627" else "Abilities"
        "guides" -> if (language == "fa") "\u0631\u0627\u0647\u0646\u0645\u0627\u0647\u0627" else "Guides"
        else -> category.title
    }

    val description = when (category.id) {
        "heroes" -> if (language == "fa") "\u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646\u060c \u0646\u0642\u0634\u200c\u0647\u0627 \u0648 \u0648\u06cc\u0698\u06cc\u200c\u0647\u0627" else category.description
        "items" -> if (language == "fa") "\u062a\u062c\u0647\u06cc\u0632\u0627\u062a \u0648 \u0622\u06cc\u062a\u0645\u200c\u0647\u0627\u06cc \u0628\u0627\u0632\u06cc" else category.description
        "abilities" -> if (language == "fa") "\u0642\u0627\u0628\u0644\u06cc\u062a\u200c\u0647\u0627\u06cc \u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646" else category.description
        "guides" -> if (language == "fa") "\u0631\u0627\u0647\u0646\u0645\u0627\u06cc \u0628\u0647\u062a\u0631 \u0628\u0627\u0632\u06cc \u06a9\u0631\u062f\u0646" else category.description
        else -> category.description
    }

    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )

                Text(
                    text = if (language == "fa") {
                        "${category.itemCount} \u0645\u0648\u0631\u062f"
                    } else {
                        "${category.itemCount} items"
                    },
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = if (language == "fa") {
                    "\u0628\u0627\u0632 \u06a9\u0631\u062f\u0646 \u062f\u0633\u062a\u0647\u200c\u0628\u0646\u062f\u06cc"
                } else {
                    "Open $title"
                },
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
@Composable
private fun ContentList(
    language: String,
    categoryId: String,
    items: List<GameContent>,
    favoriteIds: Set<String>,
    isLoading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (GameContent) -> Unit,
    onFavoriteToggle: (String) -> Unit
) {
    val title = when (categoryId) {
        "heroes" -> if (language == "fa") "\u0642\u0647\u0631\u0645\u0627\u0646\u0627\u0646" else "Heroes"
        "items" -> if (language == "fa") "\u0622\u06cc\u062a\u0645\u200c\u0647\u0627" else "Items"
        "abilities" -> if (language == "fa") "\u0642\u0627\u0628\u0644\u06cc\u062a\u200c\u0647\u0627" else "Abilities"
        "guides" -> if (language == "fa") "\u0631\u0627\u0647\u0646\u0645\u0627\u0647\u0627" else "Guides"
        else -> if (language == "fa") "\u06a9\u0627\u0648\u0634" else "Explore"
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        PageHeader(
            language = language,
            title = title,
            onBack = onBack
        )

        when {
            isLoading -> LoadingContent()

            error != null -> ErrorContent(
                message = error,
                onRetry = onRetry
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = items,
                    key = { it.id }
                ) { item ->
                    ContentCard(
                        item = item,
                        language = language,
                        isFavorite = item.id in favoriteIds,
                        onClick = {
                            onItemClick(item)
                        },
                        onFavoriteToggle = {
                            onFavoriteToggle(item.id)
                        }
                    )
                }
            }
        }
    }
}
@Composable
private fun ContentCard(
    item: GameContent,
    language: String,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameImage(
                imagePath = item.image,
                contentDescription = item.title.localized(language),
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.title.localized(language),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = item.description.localized(language),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 3
                )
            }

            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = if (isFavorite) {
                        "Remove from favorites"
                    } else {
                        "Add to favorites"
                    },
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
@Composable
private fun ContentDetail(
    item: GameContent,
    language: String,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                language = language,
                title = item.title.localized(language),
                onBack = onBack
            )
        }

        if (!item.image.isNullOrBlank()) {
            item {
                GameImage(
                    imagePath = item.image,
                    contentDescription = item.title.localized(language),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.description.localized(language),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    lineHeight = 23.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onFavoriteToggle
                    ) {
                        Icon(
                            imageVector = if (isFavorite) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = if (isFavorite) {
                                "Remove from favorites"
                            } else {
                                "Add to favorites"
                            },
                            tint = if (isFavorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    Text(
                        text = if (language == "fa") {
                            if (isFavorite) {
                                "\u0630\u062e\u06cc\u0631\u0647\u200c\u0634\u062f\u0647 \u062f\u0631 \u0639\u0644\u0627\u0642\u0647\u200c\u0645\u0646\u062f\u06cc\u200c\u0647\u0627"
                            } else {
                                "\u0627\u0641\u0632\u0648\u062f\u0646 \u0628\u0647 \u0639\u0644\u0627\u0642\u0647\u200c\u0645\u0646\u062f\u06cc\u200c\u0647\u0627"
                            }
                        } else {
                            if (isFavorite) "Saved to Favorites" else "Add to Favorites"
                        },
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (item.fields.isNotEmpty()) {
            item {
                Text(
                    text = if (language == "fa") {
                        "\u0645\u0634\u062e\u0635\u0627\u062a"
                    } else {
                        "Specifications"
                    },
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            items(item.fields.entries.toList()) { field ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = localizeDotaFieldLabel(field.key, language),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )

                        Text(
                            text = localizeDotaFieldValue(field.value, language),
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (item.tags.isNotEmpty()) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (language == "fa") {
                            "\u0628\u0631\u0686\u0633\u0628\u200c\u0647\u0627"
                        } else {
                            "Tags"
                        },
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = item.tags.joinToString("  \u2022  ") { localizeDotaTag(it, language) },
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
@Composable
private fun PageHeader(
    title: String,
    language: String,
    onBack: () -> Unit,
    showFavorite: Boolean = false,
    isFavorite: Boolean = false,
    onFavoriteToggle: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )

        if (showFavorite) {
            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = "Favorite",
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error
        )
        IconButton(onClick = onRetry) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = "Retry"
            )
        }
    }
}

@Composable
private fun EmptyContent(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun com.zouviro.core.common.model.LocalizedText.localized(
    language: String
): String {
    return if (language == "fa") fa else en
}










private fun localizeDotaFieldLabel(value: String, language: String): String {
    if (language != "fa") return value.replaceFirstChar { it.uppercase() }

    return when (value.lowercase().trim()) {
        "type" -> "نوع"
        "category" -> "دسته‌بندی"
        "damage" -> "میزان آسیب"
        "range" -> "برد"
        "cooldown" -> "زمان بازیابی"
        "mana" -> "مانا"
        "cost" -> "هزینه"
        "duration" -> "مدت زمان"
        "components" -> "اجزای سازنده"
        "recipe" -> "دستور ساخت"
        "attack" -> "حمله"
        "defense" -> "دفاع"
        "attributes" -> "ویژگی‌ها"
        "movement" -> "حرکت"
        "attribute" -> "ویژگی اصلی"
        "attack_type" -> "نوع حمله"
        "roles" -> "نقش‌ها"
        "primary_attribute" -> "ویژگی اصلی"
        "attack range" -> "برد حمله"
        "health" -> "سلامتی"
        "mana cost" -> "هزینه مانا"
        "health regeneration" -> "بازیابی سلامتی"
        "mana regeneration" -> "بازیابی مانا"
        "armor" -> "زره"
        "attack speed" -> "سرعت حمله"
        "movement speed" -> "سرعت حرکت"
        else -> value.replaceFirstChar { it.uppercase() }
    }
}

private fun localizeDotaFieldValue(value: String, language: String): String {
    if (language != "fa") return value

    val translations = mapOf(
        "active" to "فعال",
        "passive" to "غیرفعال",
        "mobility" to "تحرک",
        "survivability" to "بقا",
        "defense" to "دفاع",
        "offense" to "تهاجمی",
        "movement" to "حرکت",
        "support" to "پشتیبانی",
        "utility" to "کاربردی",
        "neutral" to "خنثی",
        "consumable" to "مصرفی",
        "basic" to "پایه",
        "upgraded" to "ارتقایافته",
        "strength" to "قدرت",
        "str" to "قدرت",
        "agility" to "چابکی",
        "agi" to "چابکی",
        "intelligence" to "هوش",
        "int" to "هوش",
        "universal" to "همه‌جانبه",
        "melee" to "نزدیک‌زن",
        "ranged" to "دورزن",
        "carry" to "کری",
        "nuker" to "جادوگر آسیب‌زن",
        "disabler" to "ازکارانداز",
        "jungler" to "جنگل‌رو",
        "durable" to "مقاوم",
        "escape" to "فرار",
        "pusher" to "پیش‌برنده",
        "initiator" to "آغازگر",
        "hard support" to "پشتیبان اصلی",
        "soft support" to "پشتیبان فرعی"
    )

    return value.split(",").joinToString(", ") { part ->
        val key = part.trim().lowercase()
        translations[key] ?: part.trim()
    }
}

private fun localizeDotaTag(value: String, language: String): String {
    if (language != "fa") return value

    return when (value.lowercase().trim()) {
        "mobility" -> "تحرک"
        "active" -> "فعال"
        "passive" -> "غیرفعال"
        "core-item" -> "آیتم اصلی"
        "defense" -> "دفاع"
        "boots" -> "چکمه"
        "movement" -> "حرکت"
        "attributes" -> "ویژگی‌ها"
        "damage" -> "آسیب"
        "support" -> "پشتیبانی"
        "carry" -> "کری"
        "mid" -> "مید"
        "offlane" -> "آفلین"
        "jungle" -> "جنگل"
        "utility" -> "کاربردی"
        "str", "strength" -> "قدرت"
        "agi", "agility" -> "چابکی"
        "int", "intelligence" -> "هوش"
        "universal" -> "همه‌جانبه"
        "all" -> "همه‌جانبه"
        "melee" -> "نزدیک‌زن"
        "ranged" -> "دورزن"
        "nuker" -> "جادوگر آسیب‌زن"
        "disabler" -> "ازکارانداز"
        "jungler" -> "جنگل‌رو"
        "durable" -> "مقاوم"
        "escape" -> "فرار"
        "pusher" -> "پیش‌برنده"
        "initiator" -> "آغازگر"
        "hard support" -> "پشتیبان اصلی"
        "soft support" -> "پشتیبان فرعی"
        else -> value
    }
}

