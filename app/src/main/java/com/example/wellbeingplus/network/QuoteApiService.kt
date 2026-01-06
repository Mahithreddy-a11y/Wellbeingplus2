package com.example.wellbeingplus.network

import retrofit2.http.GET

data class QuoteResponse(
    val content: String?,
    val author: String?
)

interface QuoteApiService {
    @GET("random")
    suspend fun getRandomQuote(): QuoteResponse
}