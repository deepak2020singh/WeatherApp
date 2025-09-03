package com.example.koin.data.remote.model

// Data Models - WeatherResponse.kt
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val elevation: Double,
    @SerialName("generationtime_ms")
    val generationTimeMs: Double,
    @SerialName("utc_offset_seconds")
    val utcOffsetSeconds: Int,
    val timezone: String,
    @SerialName("timezone_abbreviation")
    val timezoneAbbreviation: String,
    val current: CurrentWeather,
    @SerialName("current_units")
    val currentUnits: CurrentUnits,
    val daily: DailyWeather,
    @SerialName("daily_units")
    val dailyUnits: DailyUnits
)

@Serializable
data class CurrentWeather(
    val time: String,
    @SerialName("temperature_2m")
    val temperature2m: Double,
    val rain: Double,
    @SerialName("weather_code")
    val weatherCode: Int,
    @SerialName("wind_direction_10m")
    val windDirection10m: Int,
    @SerialName("wind_speed_10m")
    val windSpeed10m: Double,
    @SerialName("is_day")
    val isDay: Int
)

@Serializable
data class CurrentUnits(
    val time: String,
    @SerialName("temperature_2m")
    val temperature2m: String,
    val rain: String,
    @SerialName("weather_code")
    val weatherCode: String,
    @SerialName("wind_direction_10m")
    val windDirection10m: String,
    @SerialName("wind_speed_10m")
    val windSpeed10m: String,
    @SerialName("is_day")
    val isDay: String
)

@Serializable
data class DailyWeather(
    val time: List<String>,
    @SerialName("weather_code")
    val weatherCode: List<Int>,
    val sunrise: List<String>,
    @SerialName("temperature_2m_max")
    val temperature2mMax: List<Double>,
    @SerialName("daylight_duration")
    val daylightDuration: List<Double>,
    @SerialName("wind_speed_10m_max")
    val windSpeed10mMax: List<Double>,
    @SerialName("wind_gusts_10m_max")
    val windGusts10mMax: List<Double>,
    @SerialName("rain_sum")
    val rainSum: List<Double>
)

@Serializable
data class DailyUnits(
    val time: String,
    @SerialName("weather_code")
    val weatherCode: String,
    val sunrise: String,
    @SerialName("temperature_2m_max")
    val temperature2mMax: String,
    @SerialName("daylight_duration")
    val daylightDuration: String,
    @SerialName("wind_speed_10m_max")
    val windSpeed10mMax: String,
    @SerialName("wind_gusts_10m_max")
    val windGusts10mMax: String,
    @SerialName("rain_sum")
    val rainSum: String
)