package com.example.weatherapp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.api.GeocodingResponse
import com.example.weatherapp.api.GeocodingResults
import com.example.weatherapp.viewmodels.GeocodingAppViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SearchScreen(
    geocodingAppViewModel: GeocodingAppViewModel = viewModel(),
) {
    val coroutine = rememberCoroutineScope()

    val geocodingUiState by geocodingAppViewModel.items.collectAsState()
    Scaffold(
        modifier = Modifier.fillMaxWidth()
    ) { innerPadding ->
        LazyColumnGeocoding(geocodingUiState, Modifier.padding(innerPadding))
    }
}

@Composable
fun LazyColumnGeocoding(
    geocodingUiState: GeocodingResponse?,
    modifier: Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
    ) {
        items(geocodingUiState?.results ?: listOf()) { ville ->
            CardVilles(ville)
        }
    }
}

@Composable
fun CardVilles(
    ville: GeocodingResults
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardDefaults.elevatedShape,

    ) {
        Column (

        ) {
            Text(
                text = ville.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Row(

            ) {
                Text(
                    text = ville.admin1 + ", " + ville.country_code,
                    fontSize = 16.sp
                )
            }

        }

    }

}





@Preview(
    showSystemUi = true,
    showBackground = true
)
@Composable
fun previewSearchScreen() {
    SearchScreen()
}






