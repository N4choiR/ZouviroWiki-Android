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
import org.json.JSONArray
import org.json.JSONObject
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

        if (item.category.equals("guides", ignoreCase = true) && item.guideSections.isNotEmpty()) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item.guideSections.forEachIndexed { index, section ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${index + 1}. ${section.title.localized(language)}",
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = section.content.localized(language),
                                    modifier = Modifier.padding(16.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    lineHeight = 24.sp
                                )
                            }
                        }
                    }
                }
            }
        }
        val loreText = if (language == "fa") {
            item.loreFa?.takeIf { it.isNotBlank() } ?: item.fields["lore"]
        } else {
            item.fields["lore_en"]?.takeIf { it.isNotBlank() }
        }

        if (!loreText.isNullOrBlank()) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (language == "fa") "پیشینه آیتم" else "Lore",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = loreText,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        lineHeight = 23.sp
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

            items(item.fields.entries.filter { it.key !in setOf("lore", "lore_en") }) { field ->
                val attributes = if (field.key == "attributes") {
                    parseDotaAbilityAttributes(field.value)
                } else {
                    emptyList()
                }

                if (attributes.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        attributes.forEach { attribute ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val attributeHeader = if (language == "fa") {
                                        localizeAbilityAttributeHeader(attribute.headerFa, language)
                                    } else {
                                        attribute.headerEn
                                    }

                                    if (!attributeHeader.isNullOrBlank()) {
                                        Text(
                                            text = attributeHeader,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Text(
                                        text = attribute.value,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else {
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
                                text = if (language == "fa") item.fieldLabels[field.key] ?: localizeDotaFieldLabel(field.key, language) else localizeDotaFieldLabel(field.key, language),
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
        "difficulty" -> "سطح دشواری"
        "topic" -> "موضوع"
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
        "beginner" to "مبتدی",
        "intermediate" to "متوسط",
        "advanced" to "پیشرفته",
        "basics" to "مبانی",
        "roles" to "نقش‌ها",
        "items" to "آیتم‌ها",
        "gameplay" to "گیم‌پلی",
        "farming" to "فارم کردن",
        "abilities" to "توانایی‌ها",
        "map control" to "کنترل نقشه",
        "combat" to "نبرد",
        "objectives" to "اهداف",
        "strategy" to "استراتژی",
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
        "beginner" -> "مبتدی"
        "basics" -> "مبانی"
        "farming" -> "فارم کردن"
        "last-hits" -> "ضربه نهایی"
        "denies" -> "دنی کردن"
        "creeps" -> "کریپ‌ها"
        "early-game" -> "اوایل بازی"
        "mid-game" -> "میانه بازی"
        "late-game" -> "اواخر بازی"
        "talents" -> "استعدادها"
        "skills" -> "مهارت‌ها"
        "heroes" -> "قهرمان‌ها"
        "map" -> "نقشه"
        "vision" -> "دید نقشه"
        "wards" -> "واردها"
        "awareness" -> "آگاهی محیطی"
        "teamfight" -> "نبرد تیمی"
        "teamwork" -> "کار تیمی"
        "positioning" -> "جای‌گیری"
        "objectives" -> "اهداف"
        "towers" -> "برج‌ها"
        "roshan" -> "روشان"
        "map-control" -> "کنترل نقشه"
        "decision-making" -> "تصمیم‌گیری"
        "game-sense" -> "درک بازی"
        "advanced" -> "پیشرفته"
        "intermediate" -> "متوسط"
        "strategy" -> "استراتژی"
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



/**
 * Converts mixed Persian/English Dota ability attribute headers to Persian.
 * This is intentionally applied only to visible attribute labels; raw IDs and values stay unchanged.
 */
private fun localizeAbilityAttributeHeader(value: String, language: String): String {
    if (language != "fa") return value

    val words = mapOf(
        "pct" to "درصد",
        "percentage" to "درصد",
        "movement" to "حرکت",
        "move" to "حرکت",
        "speed" to "سرعت",
        "attack" to "حمله",
        "damage" to "آسیب",
        "dmg" to "آسیب",
        "bonus" to "اضافی",
        "extra" to "اضافی",
        "additional" to "اضافی",
        "duration" to "مدت",
        "time" to "زمان",
        "cooldown" to "زمان بازیابی",
        "mana" to "مانا",
        "health" to "سلامتی",
        "restore" to "بازیابی",
        "restoration" to "بازیابی",
        "regen" to "بازیابی",
        "regeneration" to "بازیابی",
        "armor" to "زره",
        "range" to "برد",
        "radius" to "شعاع",
        "area" to "محدوده",
        "target" to "هدف",
        "enemy" to "دشمن",
        "enemies" to "دشمنان",
        "ally" to "متحد",
        "allied" to "متحد",
        "allies" to "متحدان",
        "hero" to "قهرمان",
        "heroes" to "قهرمانان",
        "unit" to "واحد",
        "units" to "واحدها",
        "creep" to "کریپ",
        "creeps" to "کریپ‌ها",
        "stun" to "گیج‌کردن",
        "stunned" to "گیج‌شده",
        "slow" to "کاهش سرعت",
        "root" to "ریشه‌دارکردن",
        "silence" to "سکوت",
        "silenced" to "ساکت‌شده",
        "debuff" to "اثر منفی",
        "buff" to "اثر مثبت",
        "duration" to "مدت",
        "chance" to "احتمال",
        "threshold" to "آستانه",
        "minimum" to "حداقل",
        "maximum" to "حداکثر",
        "min" to "حداقل",
        "max" to "حداکثر",
        "count" to "تعداد",
        "number" to "تعداد",
        "amount" to "مقدار",
        "total" to "مجموع",
        "bonus" to "اضافی",
        "base" to "پایه",
        "per" to "به‌ازای هر",
        "each" to "هر",
        "every" to "هر",
        "level" to "سطح",
        "stack" to "انباشته",
        "stacks" to "انباشته‌ها",
        "charge" to "شارژ",
        "charges" to "شارژها",
        "cast" to "اجرا",
        "channel" to "کانال‌سازی",
        "delay" to "تأخیر",
        "travel" to "حرکت",
        "distance" to "فاصله",
        "width" to "عرض",
        "height" to "ارتفاع",
        "angle" to "زاویه",
        "vision" to "دید",
        "day" to "روز",
        "night" to "شب",
        "duration" to "مدت",
        "impact" to "برخورد",
        "hit" to "ضربه",
        "hits" to "ضربه‌ها",
        "attack_speed" to "سرعت حمله",
        "projectile" to "پرتابه",
        "projectiles" to "پرتابه‌ها",
        "pierce" to "عبور از",
        "piercing" to "نفوذکننده",
        "knockback" to "پس‌زدن",
        "pull" to "کشیدن",
        "push" to "راندن",
        "jump" to "پرش",
        "leap" to "جهش",
        "land" to "فرود",
        "landing" to "فرود",
        "bounce" to "جهش",
        "search" to "جست‌وجو",
        "radius" to "شعاع",
        "aura" to "هاله",
        "vision" to "دید",
        "sight" to "دید",
        "debuff" to "اثر منفی",
        "buff" to "اثر مثبت",
        "steal" to "سرقت",
        "stolen" to "سرقت‌شده",
        "lifesteal" to "سرقت سلامتی",
        "mana_steal" to "سرقت مانا",
        "int" to "هوش",
        "str" to "قدرت",
        "agi" to "چابکی",
        "strength" to "قدرت",
        "agility" to "چابکی",
        "intelligence" to "هوش",
        "vector" to "برداری",
        "direction" to "جهت",
        "forward" to "روبه‌جلو",
        "back" to "عقب",
        "return" to "بازگشت",
        "on" to "هنگام",
        "from" to "از",
        "to" to "به",
        "as" to "به‌عنوان",
        "for" to "برای",
        "by" to "توسط",
        "with" to "با",
        "without" to "بدون",
        "of" to "ِ",
        "and" to "و",
        "or" to "یا",
        "all" to "همه",
        "current" to "فعلی",
        "active" to "فعال",
        "beginner" to "مبتدی",
        "intermediate" to "متوسط",
        "advanced" to "پیشرفته",
        "basics" to "مبانی",
        "roles" to "نقش‌ها",
        "items" to "آیتم‌ها",
        "gameplay" to "گیم‌پلی",
        "farming" to "فارم کردن",
        "abilities" to "توانایی‌ها",
        "map control" to "کنترل نقشه",
        "combat" to "نبرد",
        "objectives" to "اهداف",
        "strategy" to "استراتژی",
        "created" to "ایجادشده",
        "create" to "ایجاد",
        "apply" to "اعمال",
        "model" to "مدل",
        "scale" to "مقیاس",
        "size" to "اندازه",
        "formation" to "شکل‌گیری",
        "wall" to "دیوار",
        "puddle" to "گودال",
        "fire" to "آتش",
        "ice" to "یخ",
        "frost" to "سرما",
        "burn" to "سوزاندن",
        "burning" to "سوزان",
        "explosion" to "انفجار",
        "blast" to "موج انفجار",
        "wave" to "موج",
        "pulse" to "ضربان",
        "strike" to "ضربه",
        "bolt" to "صاعقه",
        "storm" to "طوفان",
        "spirit" to "روح",
        "spirits" to "ارواح",
        "skeleton" to "اسکلت",
        "zombie" to "زامبی",
        "wolf" to "گرگ",
        "wolves" to "گرگ‌ها",
        "summon" to "احضار",
        "summoned" to "احضارشده",
        "illusion" to "توهم",
        "illusions" to "توهم‌ها",
        "talent" to "استعداد",
        "talents" to "استعدادها",
        "damage_type" to "نوع آسیب",
        "physical" to "فیزیکی",
        "magical" to "جادویی",
        "pure" to "خالص",
        "resistance" to "مقاومت",
        "resist" to "مقاومت",
        "reduction" to "کاهش",
        "increase" to "افزایش",
        "decrease" to "کاهش",
        "bonus_damage" to "آسیب اضافی",
        "penalty" to "جریمه",
        "duration_pct" to "درصد مدت",
        "threshold" to "آستانه",
        "travel_speed" to "سرعت حرکت",
        "cast_range" to "برد اجرا",
        "attack_range" to "برد حمله",
        "knockback_duration" to "مدت پس‌زدن",
        "disarm" to "خلع سلاح",
        "root_duration" to "مدت ریشه‌دارشدن",
        "silence_duration" to "مدت سکوت",
        "quas" to "کواس",
        "wex" to "وکس",
        "exort" to "اگزورت",
        "invoke" to "اینوک",
        "io" to "آیو",
        "pct" to "درصد",
        "z" to "محور Z",
        "n" to "تعداد"
    )

    val tokenRegex = Regex("[A-Za-z][A-Za-z0-9_]*")
    val translated = tokenRegex.replace(value) { match ->
        val token = match.value
        words[token.lowercase()] ?: token
    }

    return translated
        .replace(Regex("\\s+"), " ")
        .replace(Regex("\\s*:\\s*"), ": ")
        .replace(Regex("\\s+([،؛:.])"), "$1")
        .trim()
}

private data class DotaAbilityAttribute(
    val headerFa: String,
    val headerEn: String?,
    val value: String
)

private fun parseDotaAbilityAttributes(json: String): List<DotaAbilityAttribute> {
    return try {
        val array = JSONArray(json)

        buildList {
            for (index in 0 until array.length()) {
                val attribute = array.optJSONObject(index) ?: continue
                val header = attribute.optString("header").trim().trimEnd(':')
                val headerEn = attribute.optString("header_en")
                    .trim()
                    .trimEnd(':')
                    .takeIf { it.isNotBlank() }

                val rawValue = attribute.opt("value")

                val value = when {
                    rawValue == null || rawValue == JSONObject.NULL -> ""
                    rawValue is JSONArray -> {
                        (0 until rawValue.length())
                            .mapNotNull { valueIndex ->
                                val item = rawValue.opt(valueIndex)
                                if (item == null || item == JSONObject.NULL) {
                                    null
                                } else {
                                    item.toString().trim()
                                }
                            }
                            .joinToString(" / ")
                    }
                    else -> rawValue.toString().trim()
                }

                if (header.isNotBlank() && value.isNotBlank()) {
                    add(DotaAbilityAttribute(header, headerEn, value))
                }
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}







