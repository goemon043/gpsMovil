package com.univalle.gpstracker

import com.univalle.gpstracker.ApiResponse
import com.univalle.gpstracker.LocationData
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface ApiService {
    @POST("/api/location")
    suspend fun sendLocation(@Body location: LocationData): ApiResponse

    companion object {
        private const val BASE_URL = "https://gps-backend-1-9mn6.onrender.com"

        val instance: ApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}