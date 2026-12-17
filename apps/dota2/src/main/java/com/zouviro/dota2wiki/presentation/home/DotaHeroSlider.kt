package com.zouviro.dota2wiki.presentation.home

import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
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
        "images/slider/dota-slide-1.jpg",
        "ENTER THE BATTLE",
        "وارد میدان نبرد شوید",
        "Discover the world of Dota 2",
        "جهان شگفت‌انگیز دوتا ۲ را کشف کنید"
    ),
    DotaSlide(
        "images/slider/dota-slide-2.jpg",
        "LEGENDARY HEROES",
        "قهرمانان افسانه‌ای",
        "Every hero has a story",
        "هر قهرمان داستانی برای گفتن دارد"
    ),
    DotaSlide(
        "images/slider/dota-slide-3.jpg",
        "UNLEASH YOUR POWER",
        "قدرت خود را آزاد کنید",
        "Master abilities and strategies",
        "مهارت‌ها و استراتژی‌ها را فرا بگیرید"
    ),
    DotaSlide(
        "images/slider/dota-slide-4.jpg",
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
    var currentIndex by remember { mutableIntStateOf(0) }
    var dragAmount by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(currentIndex) {
        delay(6000)
        currentIndex = (currentIndex + 1) % dotaSlides.size
    }

    val slide = dotaSlides[currentIndex]

    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        key1 = slide.image
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(slide.image).use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF25191B))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, amount ->
                            dragAmount += amount
                        },
                        onDragEnd = {
                            if (dragAmount < -40f) {
                                currentIndex = (currentIndex + 1) % dotaSlides.size
                            } else if (dragAmount > 40f) {
                                currentIndex =
                                    (currentIndex - 1 + dotaSlides.size) % dotaSlides.size
                            }
                            dragAmount = 0f
                        },
                        onDragCancel = {
                            dragAmount = 0f
                        }
                    )
                }
        ) {
            Crossfade(
                targetState = bitmap,
                animationSpec = tween(700),
                label = "Dota slider image"
            ) { image ->
                if (image != null) {
                    Image(
                        bitmap = image,
                        contentDescription = slide.titleEn,
                        modifier = Modifier.fillMaxWidth().height(190.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF51272B),
                                        Color(0xFF171719),
                                        Color(0xFF302020)
                                    )
                                )
                            )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xDD090909)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = if (isFa) slide.titleFa else slide.titleEn,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (isFa) slide.subtitleFa else slide.subtitleEn,
                    color = Color(0xFFE2D5D5),
                    fontSize = 11.sp
                )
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
                        .padding(horizontal = 3.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == currentIndex) Color(0xFFC23B3A)
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        )
                        .then(
                            if (index == currentIndex) {
                                Modifier
                                    .fillMaxWidth(0.045f)
                                    .height(6.dp)
                            } else {
                                Modifier
                                    .padding(0.dp)
                                    .height(6.dp)
                                    .fillMaxWidth(0.018f)
                            }
                        )
                )
            }
        }
    }
}
