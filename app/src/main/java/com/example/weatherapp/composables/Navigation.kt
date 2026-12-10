package com.example.weatherapp.composables

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.screens.FavorisScreen
import com.example.weatherapp.screens.SearchScreen
import com.example.weatherapp.viewmodels.DatabaseViewModel
import com.example.weatherapp.viewmodels.WeatherAppViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Navigation(theme: AppTheme, viewModel: WeatherAppViewModel = viewModel(), databaseViewModel: DatabaseViewModel, navController : NavHostController = rememberNavController(), windowSize: WindowSizeClass) {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(
        startDestination = Screen.MAIN_MENU.name,
        navController = navController
    ) {
        composable(route = Screen.MAIN_MENU.name) {
            WeatherMainScreen(theme, navController = navController, viewModel = viewModel)
        }
        composable(route = Screen.WEATHER_DAY.name) {
           WeatherForDay(theme, viewModel = viewModel, onBackClick = {navController.popBackStack()})
        }
        composable(route = Screen.SEARCH.name) {
            SearchScreen(viewModel, navController = navController, databaseViewModel = databaseViewModel, windowSize = windowSize)
        }
        composable(route = Screen.FAVORIS.name) {
            FavorisScreen(viewModel = viewModel, navController = navController, databaseViewModel = databaseViewModel, windowSize = windowSize)
        }
        composable(route = Screen.PROFILE.name) {
            var userHasAccount by remember { mutableStateOf(false) }
            var loaded by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                userHasAccount = databaseViewModel.userHasAnAccount()
                loaded = true
            }

            if (loaded) {
                if (userHasAccount) ProfileScreen({navController.navigate(Screen.MAIN_MENU.name)}, databaseViewModel, theme, navController) else ProfileScreenCreate({navController.navigate(Screen.MAIN_MENU.name)}, databaseViewModel, theme, navController)
            }


        }
    }
}











enum class Screen {
    MAIN_MENU, WEATHER_DAY, SEARCH, FAVORIS, PROFILE
}