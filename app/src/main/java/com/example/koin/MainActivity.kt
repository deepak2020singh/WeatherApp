package com.example.koin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraIndoor
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Window
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.koin.data.remote.model.WeatherResponse
import com.example.koin.presentation.theme.KoinTheme
import com.example.koin.presentation.viewModel.WeatherUiState
import com.example.koin.presentation.viewModel.WeatherViewModel
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Locale


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KoinTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
                    WeatherScreen(paddingValues)
                }
            }
        }
    }
}


@Composable
fun WeatherScreen(paddingValues: PaddingValues, viewModel: WeatherViewModel = koinViewModel()) {
    val state = viewModel.uiState.collectAsState().value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        when (state) {
            is WeatherUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            is WeatherUiState.Error -> {
                Text(
                    text = "Error: ${state.message}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            is WeatherUiState.Success -> {
                WeatherContent(data = state.data)
            }
        }
    }
}

@Composable
fun WeatherContent(data: WeatherResponse) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CurrentWeatherCard(data)
        }
        item {
            Text(
                text = "Daily Forecast",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        itemsIndexed(data.daily.time) { index, time ->
            DailyForecastCard(
                time = time,
                weatherCode = data.daily.weatherCode[index],
                maxTemp = data.daily.temperature2mMax[index],
                tempUnit = data.dailyUnits.temperature2mMax,
                daylightDuration = data.daily.daylightDuration[index],
                daylightUnit = data.dailyUnits.daylightDuration,
                windSpeed = data.daily.windSpeed10mMax[index],
                windUnit = data.dailyUnits.windSpeed10mMax,
                windGusts = data.daily.windGusts10mMax[index],
                gustsUnit = data.dailyUnits.windGusts10mMax,
                rainSum = data.daily.rainSum[index],
                rainUnit = data.dailyUnits.rainSum,
                sunrise = data.daily.sunrise[index]
            )
        }
    }
}

@Composable
fun CurrentWeatherCard(data: WeatherResponse) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Current Weather in ${data.timezone}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${data.current.temperature2m} ${data.currentUnits.temperature2m}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = getWeatherDescription(data.current.weatherCode),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    painter = painterResource(
                        id = getWeatherIcon(
                            data.current.weatherCode,
                            data.current.isDay
                        )
                    ),
                    contentDescription = "Weather Icon",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherDetailItem(
                    label = "Rain",
                    value = "${data.current.rain} ${data.currentUnits.rain}",
                    icon = Icons.Default.CameraIndoor
                )
                WeatherDetailItem(
                    label = "Wind",
                    value = "${data.current.windSpeed10m} ${data.currentUnits.windSpeed10m}",
                    icon = Icons.Default.Window
                )
                WeatherDetailItem(
                    label = "Direction",
                    value = "${data.current.windDirection10m}°",
                    icon = Icons.Default.CompassCalibration
                )
            }
        }
    }
}

@Composable
fun DailyForecastCard(
    time: String,
    weatherCode: Int,
    maxTemp: Double,
    tempUnit: String,
    daylightDuration: Double,
    daylightUnit: String,
    windSpeed: Double,
    windUnit: String,
    windGusts: Double,
    gustsUnit: String,
    rainSum: Double,
    rainUnit: String,
    sunrise: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = formatDate(time),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = getWeatherDescription(weatherCode),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Daylight: $daylightDuration $daylightUnit",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Max: $maxTemp $tempUnit",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Rain: $rainSum $rainUnit",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Wind: $windSpeed $windUnit",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Gusts: $windGusts $gustsUnit",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Sunrise: ${formatTime(sunrise)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(
                painter = painterResource(id = getWeatherIcon(weatherCode, 1)),
                contentDescription = "Weather Icon",
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun WeatherDetailItem(label: String, value: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.secondary
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

fun formatDate(date: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val parsedDate = inputFormat.parse(date)
        outputFormat.format(parsedDate)
    } catch (e: Exception) {
        date
    }
}

fun formatTime(time: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val parsedTime = inputFormat.parse(time)
        outputFormat.format(parsedTime)
    } catch (e: Exception) {
        time
    }
}

fun getWeatherIcon(weatherCode: Int, isDay: Int): Int {
    // Map weather codes to drawable resources (you need to add these to res/drawable)
    // Example mappings (replace with actual drawable resources)
    return when (weatherCode) {
        0 -> if (isDay == 1) R.drawable.sun else R.drawable.night_mode
        1, 2, 3 -> if (isDay == 1) R.drawable.sun_partially_covered_by_a_cloud else R.drawable.night_mode
        45, 48 -> R.drawable.fog
        51, 53, 55, 56, 57 -> R.drawable.heavy_rain
        61, 63, 65, 66, 67 -> R.drawable.rainy
        71, 73, 75, 77 -> R.drawable.snowy
        80, 81, 82 -> R.drawable.shower
        85, 86 -> R.drawable.fog
        95, 96, 99 -> R.drawable.thunderstrom_17058862
        else -> R.drawable.anonymous_8666054
    }
}

fun getWeatherDescription(code: Int): String {
    return when (code) {
        0 -> "Clear sky"
        1, 2, 3 -> "Mainly clear, partly cloudy, and overcast"
        45, 48 -> "Fog and depositing rime fog"
        51, 53, 55 -> "Drizzle: Light, moderate, and dense intensity"
        56, 57 -> "Freezing Drizzle: Light and dense intensity"
        61, 63, 65 -> "Rain: Slight, moderate and heavy intensity"
        66, 67 -> "Freezing Rain: Light and heavy intensity"
        71, 73, 75 -> "Snow fall: Slight, moderate, and heavy intensity"
        77 -> "Snow grains"
        80, 81, 82 -> "Rain showers: Slight, moderate, and violent"
        85, 86 -> "Snow showers slight and heavy"
        95 -> "Thunderstorm: Slight or moderate"
        96, 99 -> "Thunderstorm with slight and heavy hail"
        else -> "Unknown"
    }
}