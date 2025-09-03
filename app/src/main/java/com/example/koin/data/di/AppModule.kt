package com.example.koin.data.di

import android.util.Log
import com.example.koin.data.repositoryIml.WeatherRepositoryImpl
import com.example.koin.domain.repository.WeatherRepository
import com.example.koin.presentation.viewModel.WeatherViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module


val module = module {
    single { HttpClient(Android){
            install(ContentNegotiation){
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }

            install(Logging){
                logger = object : Logger {
                    override fun log(message: String) {
                        Log.v("Logger Ktor =>", message)
                    }
                }
                level = LogLevel.ALL
            }
        } }


    single<WeatherRepository>{
        WeatherRepositoryImpl(get())
    }
    viewModel{ WeatherViewModel(get()) }

}