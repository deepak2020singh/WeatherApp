package com.example.koin.data.repositoryIml

import com.example.koin.data.remote.model.WeatherResponse
import com.example.koin.domain.repository.WeatherRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class WeatherRepositoryImpl(private val client: HttpClient) : WeatherRepository {
    override suspend fun getWeather(lat: Double, lon: Double): WeatherResponse {
        return client.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", lat)
            parameter("longitude", lon)
            parameter("current", "temperature_2m,rain,weather_code,wind_direction_10m,wind_speed_10m,is_day")
            parameter("daily", "weather_code,sunrise,temperature_2m_max,daylight_duration,wind_speed_10m_max,wind_gusts_10m_max,rain_sum")
            parameter("timezone", "auto")
        }.body()
    }
}