package com.example.koin.domain.repository

import com.example.koin.data.remote.model.WeatherResponse

// Repository Interface - WeatherRepository.kt
interface WeatherRepository {
    suspend fun getWeather(lat: Double, lon: Double): WeatherResponse
}