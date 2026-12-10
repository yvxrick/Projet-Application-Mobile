package com.example.weatherapp

import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.weatherapp.composables.Navigation
import com.example.weatherapp.composables.WeatherMainScreen
import com.example.weatherapp.data.AppDatabase
import com.example.weatherapp.data.AppTheme
import com.example.weatherapp.data.AppViewModelFactory
import com.example.weatherapp.viewmodels.DatabaseViewModel
import org.junit.After

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule

enum class Screen {
    MAIN_MENU, WEATHER_DAY, SEARCH, FAVORIS
}

@RunWith(AndroidJUnit4::class)
class TestsNavigationsWeatherApp {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController
    private lateinit var databaseViewModel: DatabaseViewModel
    private lateinit var database: AppDatabase

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    @Before
    fun setupWeatherAppNavHost() {
        val context = composeTestRule.activity
        //création d'une fausse base de données qui ne modifie pas la vrai et ferme a la fin des tests
        database = Room.inMemoryDatabaseBuilder<AppDatabase>(
            context
        )
            .allowMainThreadQueries()
            .build()


        val userDao = database.userDAO()
        val weatherFavoritesDao = database.weatherFavoritesDAO()


        val factory = AppViewModelFactory(
            userDao,
            weatherFavoritesDao
        )


        databaseViewModel = ViewModelProvider(
            composeTestRule.activity,
            factory
        )[DatabaseViewModel::class.java]


        // dit au test que l'écran est d'une grandeur de width de type expanded
        val windowSize = WindowSizeClass.calculateFromSize(
            DpSize(1280.dp, 800.dp)
        )

        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            Navigation(AppTheme.DAY, viewModel(), navController = navController, databaseViewModel = databaseViewModel, windowSize = windowSize)
        }
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    fun NavController.assertCurrentRouteName(expectedRouteName: String) {
        assertEquals(
            expectedRouteName,
            navController.currentBackStackEntry?.destination?.route
        )
    }

    // TEST NAVIGATION

    @Test
    fun weatherNavHost_clicSurRecherche_naviguerVersSearch() {
        composeTestRule.waitUntil(10_000) { //attend que on reçois les données de l'API et que la page soit loaded pendant max 10 sec
            composeTestRule.onAllNodesWithTag("search_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("search_button").performClick()
        navController.assertCurrentRouteName(Screen.SEARCH.name)
    }


    @Test
    fun weatherNavHost_clicSurBackDeRecherche_navigerDeRetourAMain() {
        weatherNavHost_clicSurRecherche_naviguerVersSearch()
        composeTestRule.waitUntil(10_000) {
            composeTestRule.onAllNodesWithTag("back_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("back_button").performClick()
        navController.assertCurrentRouteName(Screen.MAIN_MENU.name)
    }

    @Test
    fun weatherNavHost_clicSurFavoris_navigerVersFavoris() {
        composeTestRule.waitUntil(10_000) {
            composeTestRule.onAllNodesWithTag("favoris_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("favoris_button").performClick()
        navController.assertCurrentRouteName(Screen.FAVORIS.name)
    }


}