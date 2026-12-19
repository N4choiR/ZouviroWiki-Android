package com.zouviro.dota2wiki.presentation.settings

import com.zouviro.dota2wiki.BuildConfig
import com.zouviro.core.ui.components.AppCard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AccentPreset(
    val name: String,
    val color: Int
)

private val accentPresets = listOf(
    AccentPreset("Gold", 0xFFE5AD45.toInt()),
    AccentPreset("Blue", 0xFF448AFF.toInt()),
    AccentPreset("Red", 0xFFEF5350.toInt()),
    AccentPreset("Green", 0xFF43A047.toInt())
)

@Composable
fun SettingsScreen(
    themeMode: String,
    accentColor: Int,
    onThemeModeChange: (String) -> Unit,
    onAccentColorChange: (Int) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit
) {
    var hexValue by remember { mutableStateOf("#C23B3A") }
    var hue by remember { mutableFloatStateOf(357f) }
    var saturation by remember { mutableFloatStateOf(0.69f) }

    LaunchedEffect(accentColor) {
        hexValue = String.format("#%06X", 0xFFFFFF and accentColor)

        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(accentColor, hsv)
        hue = hsv[0]
        saturation = hsv[1]
    }

    val customColor = Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf(hue, saturation, 1f)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = if (language == "fa") "تنظیمات" else "Settings",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (language == "fa") "تجربه کار با دانشنامه دوتا ۲ را شخصی‌سازی کنید" else "Personalize your Dota 2 Wiki experience",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }

        SettingsSection(
            title = if (language == "fa") "ظاهر برنامه" else "Appearance",
            subtitle = if (language == "fa") "تم دلخواه برنامه را انتخاب کنید" else "Choose your preferred app theme"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemeOption(
                    title = if (language == "fa") "تیره" else "Dark",
                    symbol = "\u263E",
                    selected = themeMode == "dark",
                    modifier = Modifier.weight(1f),
                    onClick = { onThemeModeChange("dark") }
                )

                ThemeOption(
                    title = if (language == "fa") "روشن" else "Light",
                    symbol = "\u2600",
                    selected = themeMode == "light",
                    modifier = Modifier.weight(1f),
                    onClick = { onThemeModeChange("light") }
                )
            }
        }

        SettingsSection(
            title = if (language == "fa") "رنگ اصلی" else "Accent Color",
            subtitle = if (language == "fa") "یک رنگ آماده انتخاب کنید" else "Choose a preset color"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                accentPresets.forEach { preset ->
                    AccentColorOption(
                        preset = preset,
                        selected = accentColor == preset.color,
                        language = language,
                        modifier = Modifier.weight(1f),
                        onClick = { onAccentColorChange(preset.color) }
                    )
                }
            }
        }

        SettingsSection(
            title = if (language == "fa") "رنگ دلخواه" else "Custom Color",
            subtitle = if (language == "fa") "رنگ اصلی دلخواه خود را بسازید" else "Create your own accent color"
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(customColor, CircleShape)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (language == "fa") "پیش‌نمایش رنگ" else "Color Preview",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = String.format(
                                "#%06X",
                                0xFFFFFF and android.graphics.Color.HSVToColor(
                                    floatArrayOf(hue, saturation, 1f)
                                )
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }

                    TextButton(
                        onClick = {
                            onAccentColorChange(
                                android.graphics.Color.HSVToColor(
                                    floatArrayOf(hue, saturation, 1f)
                                )
                            )
                        }
                    ) {
                        Text(if (language == "fa") "اعمال" else "Apply")
                    }
                }

                Text(
                    text = if (language == "fa") "فام" else "Hue",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )

                Slider(
                    value = hue,
                    onValueChange = { hue = it },
                    valueRange = 0f..360f
                )

                Text(
                    text = if (language == "fa") "اشباع رنگ" else "Saturation",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )

                Slider(
                    value = saturation,
                    onValueChange = { saturation = it },
                    valueRange = 0.1f..1f
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = hexValue,
                        onValueChange = { input ->
                            val normalized = input
                                .uppercase()
                                .filter { it in "0123456789ABCDEF#" }
                                .take(7)

                            hexValue = normalized
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text(if (language == "fa") "کد HEX رنگ" else "HEX Color") },
                        placeholder = { Text("#C23B3A") }
                    )

                    TextButton(
                        onClick = {
                            val parsed = runCatching {
                                android.graphics.Color.parseColor(
                                    if (hexValue.startsWith("#")) {
                                        hexValue
                                    } else {
                                        "#$hexValue"
                                    }
                                )
                            }.getOrNull()

                            if (parsed != null) {
                                onAccentColorChange(parsed)
                            }
                        }
                    ) {
                        Text(if (language == "fa") "اعمال" else "Apply")
                    }
                }
            }
        }

        SettingsSection(
            title = if (language == "fa") "زبان برنامه" else "Language",
            subtitle = if (language == "fa") "زبان موردنظر خود را انتخاب کنید" else "Choose your preferred language"
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("en" to "English", "fa" to "فارسی").forEach { (code, label) ->
                    val selected = language == code
                    Surface(
                        onClick = { onLanguageChange(code) },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
                        border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Text(
                            text = label,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        SettingsSection(
            title = if (language == "fa") "درباره زوویرو ویکی" else "About ZouviroWiki",
            subtitle = if (language == "fa") "تمام اطلاعات بازی در یک مکان" else "Your gaming knowledge, all in one place"
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (language == "fa") "زوویرو" else "ZOUVIRO",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                Text(
                    text = if (language == "fa") "زوویرو ویکی" else "ZouviroWiki",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (language == "fa") "یک ویکی ساده برای مشاهده اطلاعات بازی، سلاح‌ها، نقشه‌ها، رتبه‌ها و راهنماها." else "A clean and simple gaming wiki designed to help you explore game information, heroes, abilities, items and guides.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
                Text(
                    text = if (language == "fa") "به‌صورت آفلاین در دسترس است و برای مشاهده محتوا به حساب کاربری یا اینترنت نیاز ندارید." else "Available offline. No account or internet connection required to browse the content.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Text(
                    text = if (language == "fa") "نسخه ${BuildConfig.VERSION_NAME}" else "Version ${BuildConfig.VERSION_NAME}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Text(
                    text = if (language == "fa") "ساخته‌شده برای جامعه بازیکنان." else "Made for the gaming community.",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        SettingsSection(
            title = if (language == "fa") "راهنمای استفاده" else "How to Use",
            subtitle = if (language == "fa") "با امکانات زوویرو ویکی بیشتر آشنا شوید" else "Learn how to get the most out of ZouviroWiki"
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HelpStep(
                    number = "01",
                    title = if (language == "fa") "مرور محتوا" else "Explore Content",
                    description = if (language == "fa") "برای مشاهده سلاح‌ها، نقشه‌ها، رتبه‌ها و راهنماها وارد بخش کاوش شوید یا از منو استفاده کنید." else "Open Explore or use the menu to browse heroes, abilities, items and guides."
                )
                HelpStep(
                    number = "02",
                    title = if (language == "fa") "جستجو" else "Search",
                    description = if (language == "fa") "با نوار جستجوی صفحه خانه، محتوا را بر اساس نام، توضیحات یا برچسب پیدا کنید." else "Use the search bar on Home to quickly find content by name, description or tag."
                )
                HelpStep(
                    number = "03",
                    title = if (language == "fa") "مشاهده جزئیات" else "View Details",
                    description = if (language == "fa") "برای مشاهده اطلاعات و جزئیات، هرکدام از موارد را انتخاب کنید." else "Select any item to see its information and available details."
                )
                HelpStep(
                    number = "04",
                    title = if (language == "fa") "ذخیره علاقه‌مندی‌ها" else "Save Favorites",
                    description = if (language == "fa") "برای ذخیره هر مورد، آیکون علاقه‌مندی را انتخاب کنید. موارد ذخیره‌شده را در بخش علاقه‌مندی‌ها ببینید." else "Tap the favorite icon on an item to save it. Find your saved items in Favorites."
                )
                HelpStep(
                    number = "05",
                    title = if (language == "fa") "شخصی‌سازی ظاهر برنامه" else "Customize Appearance",
                    description = if (language == "fa") "از بخش تنظیمات، پوسته برنامه را تغییر دهید یا رنگ دلخواه خود را انتخاب کنید." else "Open Settings to change the theme or choose your own accent color."
                )
            }
        }
    }
}

@Composable
private fun HelpStep(
    number: String,
    title: String,
    description: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = number,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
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

        AppCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    symbol: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = symbol,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 25.sp
            )

            Text(
                text = title,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun AccentColorOption(
    preset: AccentPreset,
    selected: Boolean,
    language: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color(preset.color), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Text(
                    text = "\u2713",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = if (language == "fa") when (preset.name) {
                "Gold" -> "طلایی"
                "Blue" -> "آبی"
                "Red" -> "قرمز"
                "Green" -> "سبز"
                else -> preset.name
            } else preset.name,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp
        )
    }
}

