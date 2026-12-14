package com.example.weatherapp.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.R
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.viewmodels.WeatherAppViewModel
import kotlin.math.ceil
import kotlin.math.roundToInt


@Composable
fun WeatherForDay(
    theme: AppTheme,
    viewModel: WeatherAppViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val weatherInfo by viewModel.weatherDayList.collectAsStateWithLifecycle()
    val weatherDate by viewModel.weatherDayDate.collectAsStateWithLifecycle()
    val index by viewModel.weatherDayIndex.collectAsStateWithLifecycle()

    val backgroundImage = when (theme) {
        AppTheme.DAY -> {
            R.drawable.background_image_day}
        AppTheme.AFTERNOON -> {
            R.drawable.background_image_afternoon}
        else -> {
            R.drawable.background_image_night}
    }


    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { pd ->

        val maxTemp = weatherInfo.temperature_2m_max.getOrNull(index) ?: 0.0
        val minTemp = weatherInfo.temperature_2m_min.getOrNull(index) ?: 0.0
        val uv = weatherInfo.uv_index_max.getOrNull(index) ?: 0.0
        val precipitation =
            weatherInfo.precipitation_probability_max.getOrNull(index) ?: 0.0

        val sunrise = weatherInfo.sunrise.getOrNull(index)
            ?.substringAfter("T", missingDelimiterValue = "--:--")
            ?: "--:--"

        val sunset = weatherInfo.sunset.getOrNull(index)
            ?.substringAfter("T", missingDelimiterValue = "--:--")
            ?: "--:--"

        val moonrise = weatherInfo.moonrise.getOrNull(index)
            ?.substringAfter("T", missingDelimiterValue = "--:--")
            ?: "--:--"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .paint(
                    painter = painterResource(backgroundImage),
                    contentScale = ContentScale.Crop
                )
        ) {

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick, colors = IconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    disabledContainerColor = Color.White,
                    disabledContentColor = Color.White
                )) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(Modifier.padding(pd)) {
                    Text(
                        text = "Météo par jour",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = weatherDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main temperature card
            Card(
                modifier = Modifier.fillMaxWidth().shadow(5.dp, shape = RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),
                border = BorderStroke(2.dp, Color.White.copy(alpha = if (theme == AppTheme.NIGHT) 0.5f else 1f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = "Sunny",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.tertiary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Température",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "${maxTemp.roundToInt()}°",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold
                    )


                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TemperatureItem(
                            label = "Minimum",
                            temperature = minTemp,
                            icon = Icons.Default.AcUnit
                        )

                        TemperatureItem(
                            label = "Maximum",
                            temperature = maxTemp,
                            icon = Icons.Default.WbSunny
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    TemperatureRange(
                        minTemp = minTemp,
                        maxTemp = maxTemp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Weather details
            Text(
                text = "Détails",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WeatherInfoCard(
                    modifier = Modifier.weight(1f).shadow(5.dp, shape = RoundedCornerShape(20.dp)),
                    title = "Index UV",
                    value = ceil(uv).toInt().toString(),
                    subtitle = uvDescription(uv),
                    icon = Icons.Default.WbSunny,
                    color = Color(0xFFFFA726),
                    theme
                )

                WeatherInfoCard(
                    modifier = Modifier.weight(1f).shadow(5.dp, shape = RoundedCornerShape(20.dp)),
                    title = "Précipitation",
                    value = "${precipitation.roundToInt()}%",
                    subtitle = "Probabilité",
                    icon = Icons.Default.WaterDrop,
                    color = Color(0xFF42A5F5),
                    theme
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Soleil et Lune",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth().shadow(5.dp, shape = RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),
                border = BorderStroke(2.dp, Color.White.copy(alpha = if (theme == AppTheme.NIGHT) 0.5f else 1f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    SunMoonItem(
                        icon = Icons.Default.WbSunny,
                        title = "Levé du soleil",
                        time = sunrise,
                        tint = Color(0xFFFFA726)
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    SunMoonItem(
                        icon = Icons.Default.WbTwilight,
                        title = "Couché du soleil",
                        time = sunset,
                        tint = Color(0xFFFF7043)
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    SunMoonItem(
                        icon = Icons.Default.NightsStay,
                        title = "Levé de la lune",
                        time = moonrise,
                        tint = Color(0xFF7986CB)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}


@Composable
fun TemperatureItem(
    label: String,
    temperature: Double,
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "${temperature.roundToInt()}°",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@Composable
fun TemperatureRange(
    minTemp: Double,
    maxTemp: Double
) {
    val range = (maxTemp - minTemp).coerceAtLeast(0.0)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "${minTemp.roundToInt()}°",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                "${maxTemp.roundToInt()}°",
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF42A5F5),
                            Color(0xFF66BB6A),
                            Color(0xFFFFCA28),
                            Color(0xFFEF5350)
                        )
                    )
                )
        )
    }
}


@Composable
fun WeatherInfoCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    theme: AppTheme
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary
        ),
        border = BorderStroke(2.dp, Color.White.copy(alpha = if (theme == AppTheme.NIGHT) 0.5f else 1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@Composable
fun SunMoonItem(
    icon: ImageVector,
    title: String,
    time: String,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = time,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}


fun uvDescription(uv: Double): String {
    return when {
        uv < 3 -> "Bas"
        uv < 6 -> "Modérée"
        uv < 8 -> "Élevée"
        uv < 11 -> "Très élevée"
        else -> "Êxtreme"
    }
}
