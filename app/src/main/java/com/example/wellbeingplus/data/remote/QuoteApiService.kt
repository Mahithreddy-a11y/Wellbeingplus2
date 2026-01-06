package com.example.wellbeingplus.data.remote

interface QuoteApiService {
    suspend fun getRandomQuote(): QuoteResponse
}
