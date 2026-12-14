package com.example.weatherapp.composables

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.draw.clip
import com.example.weatherapp.R
import com.example.weatherapp.data.AppTheme

@Composable
fun WeatherSkeletonScreen(
    theme: AppTheme,
    windowSize: WindowSizeClass
) {
    val transition = rememberInfiniteTransition(label = "shimmer")

    val shimmerOffset by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        ),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 300f, 300f)
    )

    val backgroundImage = when (theme) {
        AppTheme.DAY -> R.drawable.background_image_day
        AppTheme.AFTERNOON -> R.drawable.background_image_afternoon
        else -> R.drawable.background_image_night
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondary)
                    .padding(top = 40.dp, start = 10.dp, end = 10.dp)
                    .height(50.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SkeletonBlock(
                    shimmerBrush,
                    Modifier.size(40.dp),
                    CircleShape
                )

                SkeletonBlock(
                    shimmerBrush,
                    Modifier
                        .width(100.dp)
                        .height(35.dp),
                    RoundedCornerShape(8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(
                        shimmerBrush,
                        Modifier.size(40.dp),
                        CircleShape
                    )
                    SkeletonBlock(
                        shimmerBrush,
                        Modifier.size(40.dp),
                        CircleShape
                    )
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .paint(
                    painter = painterResource(backgroundImage),
                    contentScale = ContentScale.Crop
                )
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(25.dp))

            if (windowSize.widthSizeClass == WindowWidthSizeClass.Expanded) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.weight(1f)) {
                        WeatherOverviewSkeleton(shimmerBrush)
                    }

                    Box(Modifier.weight(1f)) {
                        WeatherInformationSkeleton(
                            shimmerBrush,
                            expanded = true
                        )
                    }
                }

            } else {

                WeatherOverviewSkeleton(shimmerBrush)

                WeatherInformationSkeleton(
                    shimmerBrush,
                    expanded = false
                )
            }

            Spacer(Modifier.height(20.dp))

            WeatherForecastSkeleton(shimmerBrush)

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SkeletonBlock(
    brush: Brush,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(8.dp)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
private fun WeatherOverviewSkeleton(brush: Brush) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SkeletonBlock(
            brush,
            Modifier
                .width(145.dp)
                .height(25.dp)
        )

        Spacer(Modifier.height(15.dp))

        SkeletonBlock(
            brush,
            Modifier.size(125.dp),
            CircleShape
        )

        Spacer(Modifier.height(12.dp))

        SkeletonBlock(
            brush,
            Modifier
                .width(125.dp)
                .height(55.dp)
        )

        Spacer(Modifier.height(10.dp))

        SkeletonBlock(
            brush,
            Modifier
                .width(170.dp)
                .height(20.dp)
        )
    }
}

@Composable
private fun WeatherInformationSkeleton(
    brush: Brush,
    expanded: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 15.dp)
            .border(
                2.dp,
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                RoundedCornerShape(12.dp)
            )
            .background(
                MaterialTheme.colorScheme.secondary,
                RoundedCornerShape(12.dp)
            )
            .padding(15.dp)
    ) {
        SkeletonBlock(
            brush,
            Modifier
                .width(100.dp)
                .height(18.dp)
        )

        Spacer(Modifier.height(20.dp))

        if (expanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                repeat(3) {
                    WeatherMetricSkeleton(brush)
                    if (it != 2) {
                        Spacer(Modifier.height(15.dp))
                        SkeletonBlock(
                            brush,
                            Modifier
                                .width(100.dp)
                                .height(2.dp)
                        )
                        Spacer(Modifier.height(15.dp))
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) {
                    WeatherMetricSkeleton(brush)
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricSkeleton(brush: Brush) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SkeletonBlock(
            brush,
            Modifier.size(32.dp),
            CircleShape
        )

        Spacer(Modifier.height(8.dp))

        SkeletonBlock(
            brush,
            Modifier
                .width(65.dp)
                .height(15.dp)
        )

        Spacer(Modifier.height(6.dp))

        SkeletonBlock(
            brush,
            Modifier
                .width(45.dp)
                .height(15.dp)
        )
    }
}

@Composable
private fun WeatherForecastSkeleton(brush: Brush) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .border(
                2.dp,
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                RoundedCornerShape(12.dp)
            )
            .background(
                MaterialTheme.colorScheme.secondary,
                RoundedCornerShape(12.dp)
            )
            .padding(10.dp)
    ) {
        SkeletonBlock(
            brush,
            Modifier
                .width(150.dp)
                .height(20.dp)
        )

        Spacer(Modifier.height(15.dp))

        repeat(7) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SkeletonBlock(
                    brush,
                    Modifier
                        .weight(2f)
                        .height(17.dp)
                )

                Spacer(Modifier.width(10.dp))

                SkeletonBlock(
                    brush,
                    Modifier
                        .weight(1f)
                        .height(25.dp),
                    CircleShape
                )

                Spacer(Modifier.width(10.dp))

                SkeletonBlock(
                    brush,
                    Modifier
                        .weight(2f)
                        .height(17.dp)
                )

                Spacer(Modifier.width(10.dp))

                SkeletonBlock(
                    brush,
                    Modifier
                        .weight(2f)
                        .height(17.dp)
                )
            }

            if (it != 6) {
                Spacer(Modifier.height(3.dp))
            }
        }
    }
}
