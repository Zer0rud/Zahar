package com.example.zahar

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class WeatherResponse(
    val current_weather: CurrentWeather
)

data class CurrentWeather(
    val temperature: Double,
    val windspeed: Double
)

interface EcoApiService {
    @GET("v1/forecast?latitude=55.75&longitude=37.61&current_weather=true")
    suspend fun getEcoWeather(): WeatherResponse

    companion object {
        fun create(): EcoApiService {
            return Retrofit.Builder()
                .baseUrl("https://open-meteo.com")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(EcoApiService::class.java)
        }
    }
}
