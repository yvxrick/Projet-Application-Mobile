
package com.example.weatherapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.example.weatherapp.data.AppTheme

// Morning / Sunrise
private val AfternoonColorScheme = lightColorScheme(
    primary = MorningPrimary,
    secondary = MorningSecondary,
    tertiary = MorningAccent,

    background = MorningPrimary,
    surface = MorningSecondary,

    onPrimary = MorningAccent,
    onSecondary = MorningAccent,
    onTertiary = MorningPrimary,
    onBackground = MorningAccent,
    onSurface = MorningAccent
)

// Daytime
private val DayColorScheme = lightColorScheme(
    primary = DayPrimary,
    secondary = DaySecondary,
    tertiary = DayAccent,

    background = DayPrimary,
    surface = DaySecondary,

    onPrimary = DayAccent,
    onSecondary = DayAccent,
    onTertiary = DaySecondary,
    onBackground = DayAccent,
    onSurface = DayAccent
)

// Nighttime
private val NightColorScheme = darkColorScheme(
    primary = NightPrimary,
    secondary = NightSecondary,
    tertiary = NightAccent,

    background = NightPrimary,
    surface = NightSecondary,

    onPrimary = NightAccent,
    onSecondary = NightAccent,
    onTertiary = NightPrimary,
    onBackground = NightAccent,
    onSurface = NightAccent
)

@Composable
fun WeatherAppTheme(
    colorScheme: AppTheme = AppTheme.AFTERNOON,
    content: @Composable () -> Unit
) {
    val colors = when (colorScheme) {
        AppTheme.AFTERNOON -> AfternoonColorScheme
        AppTheme.NIGHT -> NightColorScheme
        else -> DayColorScheme
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
