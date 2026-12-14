package com.example.braintease.network

import kotlinx.serialization.Serializable
import retrofit2.http.GET

/** Matches the JSON: {"riddle": "...", "answer": "..."} */
@Serializable
data class RiddleDto(val riddle: String, val answer: String)

/** Retrofit writes the code behind this interface. */
interface RiddleApiService {
    @GET("random")
    suspend fun getRandomRiddle(): RiddleDto
}
