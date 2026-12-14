package com.example.braintease.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** The one shared Retrofit client. */
object RiddleApi {
    private const val BASE_URL = "https://riddles-api.vercel.app/"

    val service: RiddleApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(RiddleApiService::class.java)
    }
}
