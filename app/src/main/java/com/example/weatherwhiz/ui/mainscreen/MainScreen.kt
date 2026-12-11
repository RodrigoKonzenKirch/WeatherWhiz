package com.example.weatherwhiz.ui.mainscreen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.weatherwhiz.R
import com.example.weatherwhiz.ui.theme.WeatherWhizTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel = hiltViewModel()
) {
    val cities by viewModel.cities.collectAsState()
    val state = viewModel.quizState.collectAsStateWithLifecycle()
    val defaultCities = cities
    val wrongGuesses by viewModel.wrongGuesses.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.top_bar_weather_whiz), style = MaterialTheme.typography.titleLarge)
                },
                // Actions slot for the wrong guesses count
                actions = {
                    if (state.value is QuizState.Success) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            // Icon for the wrong guesses
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.top_bar_wrong_guesses),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "$wrongGuesses",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(modifier
            .padding(paddingValues)
            .fillMaxSize()) {
            when (state.value){
                is QuizState.Idle -> IdleView(
                    onStartQuizClicked = {
                        val tenRandomItemsList = defaultCities.shuffled().take(10)
                        viewModel.loadNewQuiz(tenRandomItemsList)
                    }
                )
                is QuizState.Loading -> LoadingView()
                is QuizState.Error -> ErrorView(
                    message = (state.value as QuizState.Error).message,
                    onRetryClicked = { viewModel.loadNewQuiz(defaultCities) }
                )
                is QuizState.Success -> SuccessView(
                    successState = state.value as QuizState.Success,
                    viewModel = viewModel
                )

                is QuizState.GameOver -> GameOverView(
                    finalScore = state.value as QuizState.GameOver,
                    onRestartClicked = {
                        viewModel.resetQuiz()
                    }
                )
            }
        }

    }
}


@Composable
private fun IdleView(
    onStartQuizClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Cloud,
            contentDescription = stringResource(R.string.idle_screen_description_weather_whiz_logo),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.idle_screen_welcome_to_weather_whiz),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.idle_screen_explanation_message),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        // This button triggers the ViewModel to start fetching data
        Button(
            onClick = onStartQuizClicked,
            modifier = Modifier.fillMaxWidth(0.6f),
            contentPadding = PaddingValues(12.dp)
        ) {
            Text(stringResource(R.string.idle_screen_button_start_quiz), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun LoadingView(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                modifier = Modifier.size(50.dp),
                strokeWidth = 4.dp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.loading_screen_fetching_global_forecasts),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorView(
    message: String,
    onRetryClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = stringResource(R.string.error_screen_Icon_error),
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.error_screen_failed_to_load_error_message),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Details: $message",
            modifier = Modifier.testTag(stringResource(R.string.error_screen_test_tag_detailed_error_message)),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Button to retry the loading process
        Button(
            onClick = onRetryClicked,
            modifier = Modifier.fillMaxWidth(0.6f),
            contentPadding = PaddingValues(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text(stringResource(R.string.error_view_button_try_again), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun GameOverView(
    finalScore: QuizState.GameOver,
    onRestartClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wrongGuesses = finalScore.finalWrongGuesses
    val totalCities = finalScore.totalCities

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = stringResource(R.string.game_over_screen_icon),
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.game_over_quiz_complete_message),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        // --- Score Summary ---
        Text(
            text = "You successfully matched $totalCities cities.",
            modifier = Modifier.testTag(stringResource(R.string.game_over_screen_test_tag_score_summary)),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))

        val scoreMessage = if (wrongGuesses == 0) {
            stringResource(R.string.game_over_zero_wrong_guesses)
        } else {
            "Total wrong guesses: $wrongGuesses"
        }

        Text(
            text = scoreMessage,
            style = MaterialTheme.typography.headlineSmall,
            color = if (wrongGuesses == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        // --- Restart Button ---
        Button(
            onClick = onRestartClicked,
            modifier = Modifier.fillMaxWidth(0.7f),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(stringResource(R.string.game_over_screen_button_play_new_game), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SuccessView(
    modifier: Modifier = Modifier,
    successState: QuizState.Success,
    viewModel: MainScreenViewModel
) {
    val matchedIds by viewModel.matchedCityIds.collectAsStateWithLifecycle() // Collect the set of IDs

    SuccessView(
        successState = successState,
        matchedIds = matchedIds,
        getCityIdForName = viewModel::getCityIdForName,
        onCheckMatch = viewModel::checkMatch,
        modifier = modifier
    )
}

@Composable
private fun SuccessView(
    successState: QuizState.Success,
    matchedIds: Set<Int>,
    getCityIdForName: (String) -> Int?,
    onCheckMatch: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // State to track the user's current selection
    var selectedCityNameIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedWeatherCardIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    // Logic: Combine the two lists side-by-side
    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // --- LEFT COLUMN: City Names ---
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(successState.cityNames) { index, cityName ->
                val cityId = getCityIdForName(cityName)
                val isMatched = cityId != null && matchedIds.contains(cityId)

                CityNameCard(
                    cityName = cityName,
                    isSelected = index == selectedCityNameIndex,
                    isMatched = isMatched,
                    isEnable = !isMatched,
                    onClick = {
                        selectedCityNameIndex = index
                        // Check if a match is ready to be processed
                        if (selectedWeatherCardIndex != null) {
                            // Call ViewModel to check the match
                            onCheckMatch(selectedCityNameIndex!!, selectedWeatherCardIndex!!)
                            // Reset selection states after check
                            selectedCityNameIndex = null
                            selectedWeatherCardIndex = null
                        }
                    }
                )
            }
        }

        // --- RIGHT COLUMN: Weather Cards ---
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(successState.weatherCards) { index, weatherCard ->
                val isMatched = matchedIds.contains(weatherCard.cityId)

                WeatherCardComposable(
                    card = weatherCard,
                    isSelected = index == selectedWeatherCardIndex,
                    // Pass current match status for visual feedback (e.g., Green/Red border)
                    isMatched = isMatched,
                    isEnable = !isMatched,
                    onClick = {
                        selectedWeatherCardIndex = index
                        if (selectedCityNameIndex != null) {
                            onCheckMatch(selectedCityNameIndex!!, selectedWeatherCardIndex!!)
                            selectedCityNameIndex = null
                            selectedWeatherCardIndex = null
                        }
                    }
                )
            }
        }
    }

}

@Composable
private fun CityNameCard(
    cityName: String,
    isSelected: Boolean,
    isMatched: Boolean,
    isEnable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Define the color based on the state
    val backgroundColor = when {
        isMatched -> MaterialTheme.colorScheme.tertiaryContainer // Green/Success color
        isSelected -> MaterialTheme.colorScheme.primaryContainer // Highlight selected
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    // Define the border based on the state
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val borderWidth = if (isSelected) 3.dp else 1.dp

    Card(
        onClick = onClick,
        enabled = isEnable,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .border(borderWidth, borderColor, RoundedCornerShape(8.dp)),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = cityName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@Composable
private fun WeatherCardComposable(
    card: WeatherCard,
    isSelected: Boolean,
    isMatched: Boolean,
    isEnable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Define the colors and border based on state (same logic as CityNameCard)
    val backgroundColor = when {
        isMatched -> MaterialTheme.colorScheme.tertiaryContainer
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val borderWidth = if (isSelected) 3.dp else 1.dp

    Card(
        onClick = onClick,
        enabled = isEnable,
        modifier = modifier
            .fillMaxWidth()
            .border(borderWidth, borderColor, RoundedCornerShape(8.dp)),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- Icon and Temperature ---
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Data Transformation: Map WMO code to an Icon
                val weatherIcon = remember(card.weatherCode) { mapWmoCodeToIcon(card.weatherCode) }
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = null, // Content description for icon
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "${card.temperature}°C", // Assuming Celsius for display
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- Details (Humidity, Wind) ---
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = remember(card.weatherCode) { mapWmoCodeToDescription(card.weatherCode) },
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Humidity: ${card.humidity}%",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Wind: ${card.windSpeed} km/h",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

// Simplified mapping function (WMO codes are integers)
private fun mapWmoCodeToIcon(code: Int): ImageVector {
    return when (code) {
        in 0..1 -> Icons.Default.WbSunny // Clear sky
        in 2..3 -> Icons.Default.CloudQueue // Cloudy/Partly Cloudy
        in 51..67 -> Icons.Default.Thunderstorm // Rain/Drizzle
        in 71..75 -> Icons.Default.AcUnit // Snow/Hail
        else -> Icons.Default.CloudOff // Fallback
    }
}

// Simplified mapping function for the description
private fun mapWmoCodeToDescription(code: Int): String {
    return when (code) {
        0 -> "Clear Sky"
        1 -> "Mostly Clear"
        2 -> "Partly Cloudy"
        3 -> "Overcast"
        in 51..55 -> "Light Drizzle"
        in 61..65 -> "Moderate Rain"
        else -> "Weather Event"
    }
}

@Preview(showBackground = true, name = "Weather Card Default")
@Composable
private fun WeatherCardComposablePreview() {
    WeatherWhizTheme {
        WeatherCardComposable(
            card = WeatherCard(
                cityId = 1,
                temperature = 25.0,
                humidity = 60,
                windSpeed = 10.0,
                weatherCode = 0
            ),
            isSelected = true,
            isMatched = false,
            isEnable = true,
            onClick = {}
        )

    }
}

@Preview(showBackground = true, name = "City Name Card Default", heightDp = 100)
@Composable
private fun CityNameCardPreview() {
    WeatherWhizTheme {
        CityNameCard(
            cityName = "London",
            isSelected = false,
            isMatched = false,
            isEnable = true,
            onClick = {},
            modifier = Modifier
        )
    }
}

@Preview(showBackground = true, name = "Idle View")
@Composable
private fun IdleViewPreview() {
    WeatherWhizTheme {
        IdleView(
            onStartQuizClicked = {}
        )
    }
}

@Preview(showBackground = true, name = "Loading View", heightDp = 300)
@Composable
private fun LoadingViewPreview() {
    WeatherWhizTheme {
        LoadingView()
    }
}

@Preview(showBackground = true, name = "Error View")
@Composable
private fun ErrorViewPreview() {
    WeatherWhizTheme {
        ErrorView(
            message = "Unable to connect to the weather service. Please check your internet connection.",
            onRetryClicked = {}
        )
    }
}

@Preview(showBackground = true, name = "Game Over View")
@Composable
private fun GameOverViewPreview() {
    WeatherWhizTheme {
        GameOverView(
            finalScore = QuizState.GameOver(
                finalWrongGuesses = 2,
                totalCities = 10
            ),
            onRestartClicked = {}
        )
    }
}

@Preview(showBackground = true, name = "Success View")
@Composable
private fun SuccessViewPreview() {
    val cityIds = mapOf(
        "London" to 1,
        "Paris" to 2,
        "Tokyo" to 3,
        "Rio de Janeiro" to 4
    )
    WeatherWhizTheme {
        SuccessView(
            successState = QuizState.Success(
                cityNames = listOf("London", "Paris", "Tokyo", "Rio de Janeiro"),
                weatherCards = listOf(
                    WeatherCard(
                        cityId = 2,
                        temperature = 21.5,
                        weatherCode = 1,
                        humidity = 55,
                        windSpeed = 8.0
                    ),
                    WeatherCard(
                        cityId = 1,
                        temperature = 14.0,
                        weatherCode = 3,
                        humidity = 78,
                        windSpeed = 16.5
                    ),
                    WeatherCard(
                        cityId = 4,
                        temperature = 29.0,
                        weatherCode = 0,
                        humidity = 64,
                        windSpeed = 12.0
                    ),
                    WeatherCard(
                        cityId = 3,
                        temperature = 18.2,
                        weatherCode = 61,
                        humidity = 85,
                        windSpeed = 14.0
                    )
                )
            ),
            matchedIds = setOf(1),
            getCityIdForName = { cityIds[it] },
            onCheckMatch = { _, _ -> }
        )
    }
}