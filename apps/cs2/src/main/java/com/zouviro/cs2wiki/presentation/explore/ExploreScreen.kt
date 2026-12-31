package com.zouviro.cs2wiki.presentation.explore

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zouviro.core.common.model.GameContent
import com.zouviro.core.ui.components.GameImage
import com.zouviro.core.ui.components.AppCard
import com.zouviro.core.ui.components.AppPageTitle

@Composable
fun ExploreScreen(
    language: String,
    viewModel: ExploreViewModel,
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
                    title = if (language == "fa") when (state.selectedCategory) { "weapon" -> "سلاح‌ها"; "equipment" -> "تجهیزات"; "knifes" -> "چاقوها"; "map" -> "نقشه‌ها"; "rank" -> "رتبه‌ها"; "guide" -> "راهنماها"; else -> "کاوش" } else state.categories.firstOrNull { it.id == state.selectedCategory }?.title ?: "Explore",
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
    categories: List<ExploreCategoryUiModel>,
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
                title = if (language == "fa") "کاوش" else "Explore",
                subtitle = if (language == "fa") "دانشنامه کانتر استرایک ۲ را مرور کنید" else "Browse the Counter-Strike 2 encyclopedia"
            )
        }

        if (isLoading) {
            item {
                LoadingContent()
            }
        } else if (error != null) {
            item {
                ErrorContent(
                    language = language,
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
                    language = language,
                    category = category,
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
    language: String,
    category: ExploreCategoryUiModel,
    onClick: () -> Unit
) {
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
                    text = if (language == "fa") when (category.id) { "weapon" -> "سلاح‌ها"; "equipment" -> "تجهیزات"; "knifes" -> "چاقوها"; "map" -> "نقشه‌ها"; "rank" -> "رتبه‌ها"; "guide" -> "راهنماها"; else -> category.title } else category.title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (language == "fa") when (category.id) { "weapon" -> "تفنگ‌ها، تپانچه‌ها و تجهیزات"; "knifes" -> "انواع چاقوهای کانتر استرایک ۲"; "equipment" -> "نارنجک‌ها و تجهیزات تاکتیکی"; "map" -> "آشنایی با میدان‌های نبرد رقابتی"; "rank" -> "سیستم رتبه‌بندی رقابتی"; "guide" -> "نکته‌ها و آموزش‌های بازیکنان"; else -> category.description } else category.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )

                Text(
                    text = if (language == "fa") "${category.itemCount} مورد" else "${category.itemCount} items",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = if (language == "fa") "باز کردن دسته‌بندی" else "Open ${category.title}",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ContentList(
    language: String,
    title: String,
    items: List<GameContent>,
    favoriteIds: Set<String>,
    isLoading: Boolean,
    error: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (GameContent) -> Unit,
    onFavoriteToggle: (String) -> Unit
) {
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
                language = language,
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
                        language = language,
                        item = item,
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
    language: String,
    item: GameContent,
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
                contentDescription = if (language == "fa") item.title.fa.ifBlank { item.title.en } else item.title.en,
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
                    text = if (language == "fa") item.title.fa.ifBlank { item.title.en } else item.title.en,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (language == "fa") item.description.fa.ifBlank { item.description.en } else item.description.en,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 3
                )
            }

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
                        if (language == "fa") "حذف از علاقه‌مندی‌ها" else "Remove from favorites"
                    } else {
                        if (language == "fa") "افزودن به علاقه‌مندی‌ها" else "Add to favorites"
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
    language: String,
    item: GameContent,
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
                title = if (language == "fa") item.title.fa.ifBlank { item.title.en } else item.title.en,
                onBack = onBack
            )
        }

        if (!item.image.isNullOrBlank()) {
            item {
                GameImage(
                    imagePath = item.image,
                    contentDescription = if (language == "fa") item.title.fa.ifBlank { item.title.en } else item.title.en,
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
                    text = if (language == "fa") item.description.fa.ifBlank { item.description.en } else item.description.en,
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
                                if (language == "fa") "حذف از علاقه‌مندی‌ها" else "Remove from favorites"
                            } else {
                                if (language == "fa") "افزودن به علاقه‌مندی‌ها" else "Add to favorites"
                            },
                            tint = if (isFavorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    Text(
                        text = when (language) {
                            "fa" -> if (isFavorite) "\u0630\u062e\u06cc\u0631\u0647\u200c\u0634\u062f\u0647 \u062f\u0631 \u0639\u0644\u0627\u0642\u0647\u200c\u0645\u0646\u062f\u06cc\u200c\u0647\u0627" else "\u0627\u0641\u0632\u0648\u062f\u0646 \u0628\u0647 \u0639\u0644\u0627\u0642\u0647\u200c\u0645\u0646\u062f\u06cc\u200c\u0647\u0627"
                            else -> if (isFavorite) "Saved to Favorites" else "Add to Favorites"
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
                    text = if (language == "fa") "مشخصات" else "Specifications",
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
                            text = localizedFieldName(field.key, language).let {
                                it.uppercase()
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )

                        Text(
                            text = localizedFieldValue(field.value, language),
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
                        text = if (language == "fa") "برچسب‌ها" else "Tags",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = item.tags.joinToString("  \u2022  ") { localizedTag(it, language) },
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
    language: String,
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 12.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (language == "fa") "بازگشت" else "Back",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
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
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ErrorContent(
    language: String,
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (language == "fa") "بارگذاری محتوای بازی ناموفق بود" else message,
            color = MaterialTheme.colorScheme.error,
            fontSize = 13.sp
        )

        IconButton(onClick = onRetry) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = if (language == "fa") "تلاش دوباره" else "Retry",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}


private fun localizedFieldName(key: String, language: String): String {
    if (language != "fa") return key.replaceFirstChar { it.uppercase() }

    return when (key) {
        "type" -> "نوع"
        "side" -> "جناح"
        "fireMode" -> "حالت شلیک"
        "magazine" -> "ظرفیت خشاب"
        "sites" -> "سایت‌ها"
        "difficulty" -> "درجه سختی"
        "tier" -> "رده"
        "level" -> "سطح"
        "mode" -> "حالت بازی"
        "topic" -> "موضوع"
        "steps" -> "مراحل"
        else -> key
    }
}

private fun localizedFieldValue(value: String, language: String): String {
    if (language != "fa") return value

    return when (value) {
        "Rifle" -> "تفنگ"
        "Sniper Rifle" -> "تفنگ تک‌تیرانداز"
        "Pistol" -> "تپانچه"
        "SMG" -> "مسلسل دستی"
        "Shotgun" -> "شات‌گان"
        "Heavy Machine Gun" -> "مسلسل سنگین"
        "Knife" -> "چاقو"
        "Melee" -> "نزدیک‌برد"
        "Terrorist" -> "تروریست"
        "Counter-Terrorist" -> "ضدتروریست"
        "Both" -> "هر دو جناح"
        "Automatic" -> "تمام‌خودکار"
        "Semi-automatic" -> "نیمه‌خودکار"
        "Bolt-action" -> "گلنگدنی"
        "Pump-action" -> "پمپی"
        "Automatic / 3-round Burst" -> "تمام‌خودکار / رگبار سه‌تیر"
        "8 rounds" -> "۸ تیر"
        "10 rounds" -> "۱۰ تیر"
        "13 rounds" -> "۱۳ تیر"
        "15 rounds" -> "۱۵ تیر"
        "18 rounds" -> "۱۸ تیر"
        "25 rounds" -> "۲۵ تیر"
        "35 rounds" -> "۳۵ تیر"
        "64 rounds" -> "۶۴ تیر"
        "100 rounds" -> "۱۰۰ تیر"
        "150 rounds" -> "۱۵۰ تیر"
        "Semi-automatic / Burst" -> "نیمه‌خودکار / رگباری"
        "12 rounds" -> "۱۲ گلوله"
        "20 rounds" -> "۲۰ گلوله"
        "30 rounds" -> "۳۰ گلوله"
        "5 rounds" -> "۵ گلوله"
        "50 rounds" -> "۵۰ گلوله"
        "7 rounds" -> "۷ گلوله"
        "Defusal" -> "خنثی‌سازی بمب"
        "Hostage Rescue" -> "نجات گروگان"
        "Hostage areas" -> "مناطق گروگان‌ها"
        "Arms Race" -> "رقابت تسلیحاتی"
        "N/A" -> "نامشخص"
        "A and B" -> "سایت A و B"
        "Beginner friendly" -> "مناسب مبتدی‌ها"
        "Beginner" -> "مبتدی"
        "Intermediate" -> "متوسط"
        "Advanced" -> "پیشرفته"
        "Silver" -> "نقره‌ای"
        "Gold Nova" -> "نوا طلایی"
        "Master Guardian" -> "نگهبان ارشد"
        "Distinguished Master Guardian" -> "نگهبان ارشد ممتاز"
        "Legendary Eagle" -> "عقاب افسانه‌ای"
        "Supreme" -> "سوپریم"
        "Global Elite" -> "نخبه جهانی"
        "Master" -> "استاد"
        "Elite" -> "نخبه"
        "Master First Class" -> "استاد درجه یک"
        "Highest" -> "بالاترین"
        "Competitive" -> "رقابتی"
        "Basics" -> "مبانی"
        "Aim" -> "نشانه‌گیری"
        "Economy" -> "اقتصاد"
        "Movement" -> "حرکت"
        "Utility" -> "تجهیزات کمکی"
        "Grenade" -> "نارنجک"
        "Armor" -> "زره"
        "Electroshock Weapon" -> "سلاح شوک الکتریکی"
        "Objective" -> "هدف مأموریت"
        "1" -> "۱"
        "2" -> "۲"
        "3" -> "۳"
        "4" -> "۴"
        "Understand objectives; learn team roles; practice basic movement." -> "اهداف بازی را بشناس؛ نقش اعضای تیم را یاد بگیر؛ حرکت‌های پایه را تمرین کن."
        "Keep crosshair at head level; pre-aim common angles; practice controlled bursts." -> "نشانه‌گیر را هم‌سطح سر نگه دار؛ زاویه‌های رایج را از پیش هدف بگیر؛ رگبارهای کنترل‌شده را تمرین کن."
        "Practice directional movement; release movement keys; counter-strafe; fire accurately." -> "حرکت در جهت‌های مختلف را تمرین کن؛ کلیدهای حرکت را رها کن؛ با حرکت مخالف متوقف شو؛ دقیق شلیک کن."
        "Check team money; discuss purchases; save when needed; buy together." -> "پول تیم را بررسی کن؛ درباره خریدها هماهنگ شو؛ در صورت نیاز پول را ذخیره کن؛ با هم خرید کنید."
        "Learn grenade types; practice safe throws; coordinate utility with teammates." -> "انواع نارنجک‌ها را بشناس؛ پرتاب ایمن را تمرین کن؛ استفاده از تجهیزات کمکی را با هم‌تیمی‌ها هماهنگ کن."
        else -> value
    }
}
private fun localizedTag(tag: String, language: String): String {
    if (language != "fa") return tag

    return when (tag) {
        "aim" -> "نشانه‌گیری"
        "grenade" -> "نارنجک"
        "explosive" -> "انفجاری"
        "flash" -> "فلش"
        "smoke" -> "دودزا"
        "fire" -> "آتش‌زا"
        "decoy" -> "فریب‌دهنده"
        "armor" -> "زره"
        "protection" -> "محافظت"
        "helmet" -> "کلاه"
        "equipment" -> "تجهیزات"
        "defuse" -> "خنثی‌سازی"
        "taser" -> "شوکر"
        "melee-range" -> "فاصله نزدیک"
        "objective" -> "هدف مأموریت"
        "bomb" -> "بمب"
        "basics" -> "مبانی"
        "beginner" -> "مبتدی"
        "buying" -> "خرید تجهیزات"
        "counter-strafing" -> "حرکت ضدلغزش"
        "crosshair" -> "نشانگر هدف"
        "economy" -> "اقتصاد"
        "grenades" -> "نارنجک‌ها"
        "movement" -> "حرکت"
        "strategy" -> "استراتژی"
        "automatic" -> "تمام‌خودکار"
        "bolt-action" -> "گلنگدنی"
        "both" -> "هر دو جناح"
        "machine-gun" -> "مسلسل"
        "shotgun" -> "شات‌گان"
        "weapon" -> "سلاح"
        "burst" -> "رگباری"
        "counter-terrorist" -> "ضدتروریست"
        "high-damage" -> "آسیب بالا"
        "knife" -> "چاقو"
        "melee" -> "سلاح سرد"
        "large-magazine" -> "خشاب بزرگ"
        "long-range" -> "برد بلند"
        "pistol" -> "تپانچه"
        "rifle" -> "تفنگ"
        "semi-automatic" -> "نیمه‌خودکار"
        "silenced" -> "صداخفه‌کن‌دار"
        "smg" -> "مسلسل دستی"
        "sniper" -> "تک‌تیرانداز"
        "terrorist" -> "تروریست"
        "classic" -> "کلاسیک"
        "defusal" -> "خنثی‌سازی بمب"
        "mid-control" -> "کنترل میانه"
        "tactical" -> "تاکتیکی"
        "utility" -> "تجهیزات کمکی"
        "vertical" -> "عمودی"
        "competitive" -> "رقابتی"
        "angles" -> "زوایای درگیری"
        "hostage" -> "گروگان‌گیری"
        "indoor" -> "محیط داخلی"
        "outdoor" -> "محیط بیرونی"
        "close-range" -> "برد نزدیک"
        "compact" -> "کوچک و فشرده"
        "waterways" -> "مسیرهای آبی"
        "airport" -> "فرودگاه"
        "jungle" -> "جنگلی"
        "arms-race" -> "رقابت تسلیحاتی"
        "eagle" -> "عقاب"
        "global-elite" -> "نخبه جهانی"
        "gold-nova" -> "نوا طلایی"
        "master-guardian" -> "نگهبان ارشد"
        "rank" -> "رتبه"
        "silver" -> "نقره‌ای"
        "supreme" -> "سوپریم"
        else -> tag
    }
}
