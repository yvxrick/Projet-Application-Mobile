package com.example.weatherapp

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.weatherapp.composables.Navigation
import com.example.weatherapp.composables.WeatherMainScreen
import com.example.weatherapp.data.AppTheme

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule

enum class Screen {
    MAIN_MENU, WEATHER_DAY, SEARCH
}

class TestsNavigationsWeatherApp {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController

    @Before
    fun setupWeatherAppNavHost() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            Navigation(AppTheme.DAY, viewModel(), navController = navController)
        }
    }

    fun NavController.assertCurrentRouteName(expectedRouteName: String) {
        assertEquals(
            expectedRouteName,
            navController.currentBackStackEntry?.destination?.route
        )
    }

    @Test
    fun weatherNavHost_clicSurRecherche_naviguerVersSearch() {
        composeTestRule.waitUntil(10_000) {
            composeTestRule.onAllNodesWithTag("search_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("🔍︎").performClick()
        navController.assertCurrentRouteName(Screen.SEARCH.name)
    }

    /*
    @Test
    fun weatherNavHost_vefifierPasCardsRechercheOnSearchScreen() {
        weatherNavHost_clicSurRecherche_naviguerVersSearch()
        val card = composeTestRule.activity.getString(R.string.card_recherche)
    }
    */ 

}