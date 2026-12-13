package com.example.weatherapp.composables

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.weatherapp.R
import com.example.weatherapp.api.MeteoResponse
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.data.WeatherEmojisDescription
import com.example.weatherapp.viewmodels.DatabaseViewModel
import com.example.weatherapp.viewmodels.WeatherAppViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@SuppressLint("CoroutineCreationDuringComposition")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherMainScreen(
    theme: AppTheme,
    viewModel: WeatherAppViewModel,
    navController: NavController,
    windowSize: WindowSizeClass,
    databaseViewModel: DatabaseViewModel
) {

    val locationName by viewModel.location.collectAsStateWithLifecycle()
    val weatherInfo by viewModel.items.collectAsStateWithLifecycle()
    val appLoading by viewModel.loading.collectAsStateWithLifecycle()
    val coroutine = rememberCoroutineScope()
    var lastLocationLoaded by remember { mutableStateOf(false) }
    val backgroundImage = when (theme) {
        AppTheme.DAY -> {
            R.drawable.background_image_day
        }

        AppTheme.AFTERNOON -> {
            R.drawable.background_image_afternoon
        }

        else -> {
            R.drawable.background_image_night
        }
    }


    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!appLoading && weatherInfo.current != null && weatherInfo.daily != null) {
            val tempature = weatherInfo.current!!.temperature_2m
            val windSpeed = weatherInfo.current!!.wind_speed_10m
            val apparentTempature = weatherInfo.current!!.apparent_temperature
            val relativeHumidity = weatherInfo.current!!.relative_humidity_2m

            val emojiTempature =
                viewModel.getTemperatureEmojiDescription(tempature)

            Scaffold(
                topBar = {
                    WeatherMainMenuTopBar(
                        { navController.navigate(Screen.SEARCH.name) },
                        { navController.navigate(Screen.FAVORIS.name) },
                        renderBackButton = false,
                        { navController.popBackStack() }, {navController.navigate(Screen.PROFILE.name)},
                        databaseViewModel)
                }
            ) { pd ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .paint(
                            painter = painterResource(backgroundImage),
                            contentScale = ContentScale.Crop
                        ),

                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LazyColumn {
                        items(1) {
                            Column(
                                Modifier
                                    .fillMaxSize()
                                    .padding(pd),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (windowSize.widthSizeClass == WindowWidthSizeClass.Expanded) {
                                    Spacer(modifier = Modifier.testTag("oui_Expended"))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            WeatherOverview(
                                                emojiTempature,
                                                tempature,
                                                locationName,
                                                true
                                            )
                                        }

                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            WeatherCurrentInformation(
                                                relativeHumidity,
                                                windSpeed,
                                                apparentTempature,
                                                true
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.testTag("non_Expended"))
                                    WeatherOverview(
                                        emojiTempature,
                                        tempature,
                                        locationName,
                                        false
                                    )

                                    WeatherCurrentInformation(
                                        relativeHumidity,
                                        windSpeed,
                                        apparentTempature,
                                        false
                                    )
                                }

                                Spacer(Modifier.height(20.dp))

                                WeatherSevenDayForecast(
                                    weatherInfo,
                                    onDayClick = { navController.navigate(Screen.WEATHER_DAY.name) },
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        } else {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun WeatherOverview(
    emojiDescription: WeatherEmojisDescription,
    tempature: Double,
    location: String,
    isExpended: Boolean
) {
    var dp = 0.dp
    if (isExpended) {
        dp = 30.dp
    }
    Column(
        modifier = Modifier.padding(dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            location,
            fontSize = 22.sp,
            color = Color.White
        )

        Spacer(Modifier.height(5.dp))

        Text(
            emojiDescription.emoji,
            fontSize = 128.sp,
            color = Color.White
        )

        Text(
            "${tempature.toInt()}°C",
            Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 48.sp,
            color = Color.White
        )

        Text(
            emojiDescription.description,
            color = Color.White
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherSevenDayForecast(
    weatherInfo: MeteoResponse,
    viewModel: WeatherAppViewModel,
    onDayClick: () -> Unit
) {
    Column(
        Modifier
            .padding(start = 30.dp, end = 30.dp, top = 15.dp, bottom = 15.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                BorderStroke(
                    2.dp,
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .background(MaterialTheme.colorScheme.secondary)
    ) {
        Text(
            "7 jours de météo",
            Modifier
                .alpha(0.8f)
                .padding(top = 5.dp, start = 10.dp),
            color = MaterialTheme.colorScheme.onSurface
        )

        for (i in 0..6) {
            val temp_min = weatherInfo.daily!!.temperature_2m_min[i]
            val temp_max = weatherInfo.daily!!.temperature_2m_max[i]
            val time = weatherInfo.daily!!.time[i]

            val dayOfWeek =
                if (i != 0) {
                    LocalDate.parse(time)
                        .dayOfWeek
                        .getDisplayName(TextStyle.FULL, Locale.FRENCH)
                        .replaceFirstChar { it.uppercase() }
                } else {
                    "Aujourd'hui"
                }

            Row(
                Modifier
                    .clickable {
                        viewModel.setWeatherDayListAndDate(weatherInfo.daily, time, i);
                        onDayClick();
                    }
                    .fillMaxWidth()
                    .padding(start = 10.dp)
            ) {
                Text(
                    dayOfWeek,
                    Modifier.weight(2f),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    viewModel.getTemperatureEmojiDescription(temp_min).emoji,
                    Modifier.weight(1f)
                )

                Text(
                    "min: ${temp_min.toInt()}℃",
                    Modifier.weight(2f),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    "max: ${temp_max.toInt()}℃",
                    Modifier.weight(2f),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            HorizontalDivider(
                Modifier.padding(start = 10.dp, end = 15.dp),
                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
fun WeatherCurrentInformation(
    humidity: Double,
    windSpeed: Double,
    apparentTempature: Double,
    isExpended: Boolean
) {
    Column(
        Modifier
            .padding(start = 30.dp, end = 30.dp, top = 15.dp, bottom = 15.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                BorderStroke(
                    2.dp,
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .background(MaterialTheme.colorScheme.secondary)
    ) {
        if (isExpended) {
            Column(
                Modifier
                    .background(MaterialTheme.colorScheme.secondary)
                    .padding(45.dp, 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Maintenant",
                    Modifier
                        .padding(top = 5.dp, start = 10.dp)
                        .alpha(0.8f),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.humidity_icon),
                        contentDescription = null,
                        Modifier.size(32.dp)
                    )

                    Text(
                        "Humidité",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        "${humidity.toInt()}%",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }


                HorizontalDivider(
                    modifier = Modifier
                        .width(100.dp)
                        .alpha(0.5f),
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.tertiary
                )


                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.wind_icon),
                        contentDescription = null,
                        Modifier.size(32.dp)
                    )

                    Text(
                        "Vent",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        windSpeed.toInt().toString() + "km/h",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }


                HorizontalDivider(
                    modifier = Modifier
                        .width(70.dp)
                        .alpha(0.5f),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.tertiary
                )


                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.feelslike_icon),
                        contentDescription = null,
                        Modifier.size(32.dp)
                    )

                    Text(
                        "Ressenti",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        apparentTempature.toInt().toString() + "°C",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } else {
            Text(
                "Maintenant",
                Modifier
                    .padding(top = 5.dp, start = 10.dp)
                    .alpha(0.8f),
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                Modifier
                    .background(MaterialTheme.colorScheme.secondary)
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.humidity_icon),
                        contentDescription = null,
                        Modifier.size(32.dp)
                    )

                    Text(
                        "Humidité",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        "${humidity.toInt()}%",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }


                VerticalDivider(
                    modifier = Modifier
                        .height(70.dp)
                        .alpha(0.5f),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.tertiary
                )



                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.wind_icon),
                        contentDescription = null,
                        Modifier.size(32.dp)
                    )

                    Text(
                        "Vent",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        windSpeed.toInt().toString() + "km/h",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }


                VerticalDivider(
                    modifier = Modifier
                        .height(70.dp)
                        .alpha(0.5f),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.tertiary
                )


                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.feelslike_icon),
                        contentDescription = null,
                        Modifier.size(32.dp)
                    )

                    Text(
                        "Ressenti",
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        apparentTempature.toInt().toString() + "°C",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherMainMenuTopBar(
    onSearchClick: () -> Unit,
    onFavorisClick: () -> Unit,
    renderBackButton: Boolean,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    databaseViewModel: DatabaseViewModel
) {
    val user by databaseViewModel.user.collectAsStateWithLifecycle()
    var imageUri by remember { mutableStateOf(if (user.profile_pic_path.isNotBlank()) user.profile_pic_path.toUri() else null) }
    val img = rememberAsyncImagePainter(
        model = imageUri,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary)
            .padding(top = 40.dp, end = 10.dp)
            .height(50.dp)
    ) {

        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
        ) {
            if (renderBackButton) {
                IconButton(
                    onClick = onBackClick, colors = IconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        disabledContainerColor = Color.White,
                        disabledContentColor = Color.White
                    ),
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
            else {
                Spacer(Modifier.width(10.dp))
                IconButton(onClick = {onProfileClick()}, colors = IconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    disabledContainerColor = Color.White,
                    disabledContentColor = Color.White
                )) {
                    if (user.profile_pic_path.isNotBlank()) {
                        Box(Modifier.paint(painter = img, contentScale = ContentScale.Crop)
                        ){

                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null
                        )
                    }
                }
            }
        }
        Text(
            text = "Météo",
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(0.5f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
        ) {
            IconButton(
                onClick = { onFavorisClick() },
                Modifier.testTag("favoris_button"),
                colors = IconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    disabledContainerColor = Color.White,
                    disabledContentColor = Color.White
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null
                )
            }

            IconButton(
                onClick = { onSearchClick() },
                Modifier.testTag("search_button"),
                colors = IconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    disabledContainerColor = Color.White,
                    disabledContentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null

                )
            }
        }

    }
}
