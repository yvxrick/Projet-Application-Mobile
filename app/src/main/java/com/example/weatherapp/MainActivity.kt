package com.example.weatherapp

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.api.MeteoResponse
import com.example.weatherapp.data.WeatherEmojisDescription
import com.example.weatherapp.ui.theme.WeatherAppTheme
import com.example.weatherapp.viewmodels.WeatherAppViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                main()
            }
        }
    }
}

@Composable
fun main(viewModel: WeatherAppViewModel = viewModel()) {
    val weatherInfo by viewModel.items.collectAsStateWithLifecycle()
    val appLoading by viewModel.loading.collectAsStateWithLifecycle()

    if (!appLoading && weatherInfo.current != null && weatherInfo.daily != null) {
        val tempature = weatherInfo.current!!.temperature_2m
        val windSpeed = weatherInfo.current!!.wind_speed_10m
        val apparentTempature = weatherInfo.current!!.apparent_temperature
        val relativeHumidity = weatherInfo.current!!.relative_humidity_2m

        val emojiTempature = viewModel.getTemperatureEmojiDescription(tempature)

        Scaffold(
            topBar = { WeatherMainMenuTopBar({}) }
        ) { pd ->
            val x = pd
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(1)
                ) {
                    items(1) {
                        WeatherOverview(
                            emojiTempature,
                            tempature,
                            "Montréal",
                        )

                    }

                }
                WeatherCurrentInformation(relativeHumidity, windSpeed, apparentTempature)
            }
        }
    }

}

@Composable
fun WeatherOverview(
    emojiDescription: WeatherEmojisDescription,
    tempature: Double,
    location: String,
) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(location)
        Spacer(Modifier.height(5.dp))
        Text(emojiDescription.emoji, fontSize = 128.sp)
        Text(
            "$tempature°C",
            Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 48.sp
        )
        Text(emojiDescription.description)
    }
}

@Composable
fun WeatherCurrentInformation(humidity: Double, windSpeed: Double, apparentTempature: Double) {
    Row(Modifier.background(Color(0xddf5f5dc))) {
        Column() {
            Text(humidity.toInt().toString() + "%")
            Text("Humidité")
        }
        Spacer(Modifier.width(10.dp))
        Column() {
            Text(windSpeed.toInt().toString() + "km/h")
            Text("Vitesse vent")
        }
        Column() {
            Text(apparentTempature.toInt().toString() + "°C")
            Text("Ressenti")
        }
    }
}

@Composable
fun WeatherMainMenuTopBar(onSearchClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xddf9f4f6))
            .padding(top = 40.dp, end = 10.dp)
            .height(50.dp)
    ) {
        Text(
            text = "Météo",
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(0.5f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displaySmall,
        )

        Card(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable { onSearchClick() }
                .clip(RoundedCornerShape(16.dp))
        ) {
            Text(
                "🔍︎",
                fontSize = 32.sp
            )
        }
    }
}
