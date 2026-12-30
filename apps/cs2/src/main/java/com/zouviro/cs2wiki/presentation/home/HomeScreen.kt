package com.zouviro.cs2wiki.presentation.home

import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zouviro.core.common.model.GameContent
import com.zouviro.cs2wiki.presentation.explore.ExploreViewModel








private data class WikiCategory(
    val title: String,
    val subtitle: String,
    val symbol: String
)

private data class FeaturedItem(
    val title: String,
    val category: String,
    val description: String,
    val symbol: String,
    val content: GameContent
)

private val categories = listOf(
    WikiCategory("Weapons", "Weapons & equipment", "⚔"),
    WikiCategory("Maps", "Explore battlefields", "⌖"),
    WikiCategory("Ranks", "Competitive ranking", "★"),
    WikiCategory("Guides", "Tips & strategies", "▤")
)

@Composable
fun HomeScreen(viewModel: ExploreViewModel, language: String, onItemClick: (GameContent) -> Unit) {
    val exploreState by viewModel.uiState.collectAsState()
    val searchQuery = exploreState.searchQuery
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val filteredItems = remember(exploreState.allContent, selectedCategory, language) {
        exploreState.allContent
            .filter { item ->
                selectedCategory == "All" ||
                    (selectedCategory == "Weapons" && item.category.equals("weapon", true)) ||
                    (selectedCategory == "Maps" && item.category.equals("map", true)) ||
                    (selectedCategory == "Ranks" && item.category.equals("rank", true)) ||
                    (selectedCategory == "Guides" && item.category.equals("guide", true))
            }
            .take(6)
            .map { item ->
                FeaturedItem(
                    title = if (language == "fa") item.title.fa.ifBlank { item.title.en } else item.title.en.ifBlank { item.title.fa },
                    category = if (language == "fa") when (item.category.lowercase()) { "weapon" -> "سلاح‌ها"; "map" -> "نقشه‌ها"; "rank" -> "رتبه‌ها"; "guide" -> "راهنماها"; else -> item.category.uppercase() } else item.category.uppercase(),
                    description = if (language == "fa") item.description.fa.ifBlank { item.description.en } else item.description.en.ifBlank { item.description.fa },
                    symbol = when (item.category.lowercase()) {
                        "weapon" -> "W"
                        "map" -> "M"
                        "rank" -> "R"
                        "guide" -> "G"
                        else -> "CS"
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
            HeroSlider(language)
        }

        item {
            SearchSection(
                language = language,
                query = searchQuery,
                onQueryChange = viewModel::searchContent
            )
        }

        if (searchQuery.isBlank()) item {
            CategorySection(
                language = language,
                selectedCategory = selectedCategory,
                onCategorySelected = {
                    selectedCategory = it
                }
            )
        }

        if (searchQuery.isBlank()) item {
            FeaturedSection(
                language = language,
                items = filteredItems,
                onItemClick = onItemClick,
                onViewAll = {
                    selectedCategory = "All"
                    viewModel.searchContent("")
                }
            )
        }

        if (searchQuery.isNotBlank()) {
            item {
                SearchResultsSection(
                    language = language,
                    items = exploreState.searchResults,
                    isSearching = exploreState.isSearching,
                    error = exploreState.searchError,
                    onItemClick = onItemClick
                )
            }
        }
    }
}


private data class HeroSlide(
    val image: String,
    val title: String,
    val subtitle: String
)

private val heroSlides = listOf(
    HeroSlide("dust2.webp", "DUST II", "THE CLASSIC BATTLEFIELD"),
    HeroSlide("mirage.webp", "MIRAGE", "MASTER THE DESERT MAP"),
    HeroSlide("inferno.webp", "INFERNO", "FIGHT THROUGH THE STREETS"),
    HeroSlide("ancient.webp", "ANCIENT", "EXPLORE THE ANCIENT RUINS"),
    HeroSlide("nuke.webp", "NUKE", "CONTROL THE FACILITY")
)

@Composable
private fun HeroSlider(language: String) {
    var currentSlide by rememberSaveable { mutableStateOf(0) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            delay(6000)
            currentSlide = (currentSlide + 1) % heroSlides.size
        }
    }

    val zoom by androidx.compose.animation.core.animateFloatAsState(
        targetValue = 1.045f,
        animationSpec = tween(6000),
        label = "heroZoom"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(22.dp))
                .pointerInput(currentSlide) {
                    var dragDistance = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, amount ->
                            dragDistance += amount
                        },
                        onDragEnd = {
                            if (dragDistance < -45f) {
                                currentSlide = (currentSlide + 1) % heroSlides.size
                            } else if (dragDistance > 45f) {
                                currentSlide =
                                    (currentSlide - 1 + heroSlides.size) % heroSlides.size
                            }
                        }
                    )
                }
        ) {
            Crossfade(
                targetState = currentSlide,
                animationSpec = tween(700),
                label = "heroCrossfade"
            ) { index ->
                val slide = heroSlides[index]
                val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
                    initialValue = null,
                    key1 = slide.image
                ) {
                    value = withContext(Dispatchers.IO) {
                        runCatching {
                            context.assets.open("images/maps/${slide.image}").use {
                                BitmapFactory.decodeStream(it)?.asImageBitmap()
                            }
                        }.getOrNull()
                    }
                }

                if (bitmap != null) {
                    Image(
                        bitmap = bitmap!!,
                        contentDescription = slide.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = zoom
                                scaleY = zoom
                            }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.78f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (language == "fa") "کانتر استرایک 2" else "COUNTER-STRIKE 2",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = if (language == "fa") when (slide.title) { "DUST II" -> "داست ۲"; "MIRAGE" -> "میراژ"; "INFERNO" -> "اینفرنو"; "ANCIENT" -> "انشنت"; "NUKE" -> "نوک"; else -> slide.title } else slide.title,
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (language == "fa") when (slide.title) { "DUST II" -> "میدان نبرد کلاسیک"; "MIRAGE" -> "تسلط بر نقشه بیابانی"; "INFERNO" -> "نبرد در خیابان‌ها"; "ANCIENT" -> "کاوش در ویرانه‌های باستانی"; "NUKE" -> "کنترل تأسیسات"; else -> slide.subtitle } else slide.subtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            heroSlides.indices.forEach { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(
                            width = if (index == currentSlide) 20.dp else 6.dp,
                            height = 6.dp
                        )
                        .clip(CircleShape)
                        .background(
                            if (index == currentSlide) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .clickable { currentSlide = index }
                )
            }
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
            text = if (language == "fa") "نتایج جستجو" else "Search Results",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        when {
            isSearching -> Text(if (language == "fa") "در حال جستجو..." else "Searching...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            error != null -> Text(if (language == "fa") "خطایی در جستجو رخ داد." else error, color = MaterialTheme.colorScheme.error)
            items.isEmpty() -> Text(if (language == "fa") "محتوای منطبقی پیدا نشد." else "No matching content found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> items.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onItemClick(item) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (language == "fa") when (item.category.lowercase()) { "weapon" -> "سلاح‌ها"; "map" -> "نقشه‌ها"; "rank" -> "رتبه‌ها"; "guide" -> "راهنماها"; else -> item.category.uppercase() } else item.category.uppercase(),
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (language == "fa") item.title.fa.ifBlank { item.title.en } else item.title.en.ifBlank { item.title.fa },
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (language == "fa") item.description.fa.ifBlank { item.description.en } else item.description.en.ifBlank { item.description.fa },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.tags.isNotEmpty()) {
                            Text(
                                text = item.tags.joinToString("  •  ") { tag ->
                                    if (language == "fa") when (tag.lowercase()) {
                                        "aim" -> "نشانه‌گیری"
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
                                        "burst" -> "رگباری"
                                        "counter-terrorist" -> "ضدتروریست"
                                        "high-damage" -> "آسیب بالا"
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
                                    } else tag
                                },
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
private fun HomeHeader(language: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = if (language == "fa") "کانتر استرایک 2" else "COUNTER-STRIKE 2",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )

            Text(
                text = if (language == "fa") "دانشنامه جامعه بازیکنان" else "COMMUNITY WIKI",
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
                text = "CS",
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
                    text = if (language == "fa") "دانشنامه کانتر استرایک 2" else "THE COUNTER-STRIKE 2 WIKI",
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
                text = if (language == "fa") "خوش آمدی، بازیکن!" else "Welcome, Player!",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (language == "fa") "هر چیزی که باید درباره کانتر استرایک 2 بدانید." else "Everything you need to know about Counter-Strike 2.",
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
            placeholder = {
                Text(
                    text = if (language == "fa") "جستجوی سلاح‌ها، نقشه‌ها، رتبه‌ها..." else "Search weapons, maps, ranks...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Text(
                    text = "⌕",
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
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = if (language == "fa") "کاوش در کانتر استرایک 2" else "Explore CS2",
            subtitle = if (language == "fa") "دانشنامه بازی را مرور کنید" else "Browse the game encyclopedia"
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.chunked(2).forEach { rowCategories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowCategories.forEach { category ->
                        CategoryCard(
                            language = language,
                            category = category,
                            selected = selectedCategory == category.title,
                            onClick = {
                                onCategorySelected(
                                    if (selectedCategory == category.title) {
                                        "All"
                                    } else {
                                        category.title
                                    }
                                )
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
    category: WikiCategory,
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
                    text = if (language == "fa") when (category.title) { "Weapons" -> "سلاح‌ها"; "Maps" -> "نقشه‌ها"; "Ranks" -> "رتبه‌ها"; "Guides" -> "راهنماها"; else -> category.title } else category.title,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (language == "fa") when (category.title) { "Weapons" -> "سلاح‌ها و تجهیزات"; "Maps" -> "میدان‌های نبرد را کاوش کنید"; "Ranks" -> "رتبه‌بندی رقابتی"; "Guides" -> "نکات و استراتژی‌ها"; else -> category.subtitle } else category.subtitle,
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
    items: List<FeaturedItem>,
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
                    text = if (language == "fa") "محتوای منتخب" else "Featured Content",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (language == "fa") "موضوعات محبوب را کشف کنید" else "Discover popular topics",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }

            Text(
                text = if (language == "fa") "مشاهده همه" else "VIEW ALL",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onViewAll)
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
                    text = if (language == "fa") "محتوای منطبقی پیدا نشد." else "No matching content found.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            items.forEach { item ->
                FeaturedCard(item, onClick = { onItemClick(item.content) })
            }
        }
    }
}

@Composable
private fun FeaturedCard(item: FeaturedItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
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
                    .then(if (item.content.category.equals("weapon", true) || item.content.category.equals("rank", true)) Modifier.width(112.dp).height(64.dp) else Modifier.size(76.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val context = LocalContext.current
                val imageBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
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
                text = "›",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 25.sp
            )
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
