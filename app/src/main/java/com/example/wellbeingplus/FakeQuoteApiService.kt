package com.example.wellbeingplus.data.remote

class FakeQuoteApiService : QuoteApiService {
    override suspend fun getRandomQuote(): QuoteResponse {
        return QuoteResponse(
            content = "Small steps every day lead to big change.",
            author = "Wellbeing+"
        )
    }
}
