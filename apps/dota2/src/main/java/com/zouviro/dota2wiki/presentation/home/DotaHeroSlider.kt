package com.zouviro.dota2wiki.presentation.home

import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private data class DotaSlide(
    val image: String,
    val titleEn: String,
    val titleFa: String,
    val subtitleEn: String,
    val subtitleFa: String
)

private val dotaSlides = listOf(
    DotaSlide(
        "images/slider/dota-slide-1.webp",
        "ENTER THE BATTLE",
        "وارد میدان نبرد شوید",
        "Discover the world of Dota 2",
        "جهان شگفت‌انگیز دوتا ۲ را کشف کنید"
    ),
    DotaSlide(
        "images/slider/dota-slide-2.webp",
        "LEGENDARY HEROES",
        "قهرمانان افسانه‌ای",
        "Every hero has a story",
        "هر قهرمان داستانی برای گفتن دارد"
    ),
    DotaSlide(
        "images/slider/dota-slide-3.webp",
        "UNLEASH YOUR POWER",
        "قدرت خود را آزاد کنید",
        "Master abilities and strategies",
        "مهارت‌ها و استراتژی‌ها را فرا بگیرید"
    ),
    DotaSlide(
        "images/slider/dota-slide-4.webp",
        "FIGHT FOR GLORY",
        "برای افتخار بجنگید",
        "Your journey starts here",
        "ماجراجویی شما از اینجا آغاز می‌شود"
    )
)

@Composable
fun DotaHeroSlider(
    language: String = "en",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isFa = language == "fa"

    var currentSlide by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(6000)
            currentSlide = (currentSlide + 1) % dotaSlides.size
        }
    }

    val zoom by animateFloatAsState(
        targetValue = 1.045f,
        animationSpec = tween(6000),
        label = "dotaHeroZoom"
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                                currentSlide =
                                    (currentSlide + 1) % dotaSlides.size
                            } else if (dragDistance > 45f) {
                                currentSlide =
                                    (currentSlide - 1 + dotaSlides.size) % dotaSlides.size
                            }
                        }
                    )
                }
        ) {
            Crossfade(
                targetState = currentSlide,
                animationSpec = tween(700),
                label = "dotaHeroCrossfade"
            ) { index ->
                val slide = dotaSlides[index]

                val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
                    initialValue = null,
                    key1 = slide.image
                ) {
                    value = withContext(Dispatchers.IO) {
                        runCatching {
                            context.assets.open(slide.image).use {
                                BitmapFactory.decodeStream(it)?.asImageBitmap()
                            }
                        }.getOrNull()
                    }
                }

                if (bitmap != null) {
                    Image(
                        bitmap = bitmap!!,
                        contentDescription = slide.titleEn,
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
                        text = if (isFa) "دانشنامه دوتا ۲" else "DOTA 2",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    Text(
                        text = if (isFa) slide.titleFa else slide.titleEn,
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = if (isFa) slide.subtitleFa else slide.subtitleEn,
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
            dotaSlides.indices.forEach { index ->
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
                        .clickable {
                            currentSlide = index
                        }
                )
            }
        }
    }
}
