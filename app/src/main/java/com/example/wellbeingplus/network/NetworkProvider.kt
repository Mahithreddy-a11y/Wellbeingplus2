package com.example.wellbeingplus.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkProvider {

    // Replace this with a real quote API base URL later
    private const val BASE_URL = "https://example.com/api/"

    val quoteApi: QuoteApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuoteApiService::class.java)
    }
}