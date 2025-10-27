package com.example.base_ads.data.remote

import com.example.base_ads.data.model.NewsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

// Service
interface NewsApiService {
    @GET("v2/everything")
    suspend fun getBitcoinArticles(
        @Query("q") query: String = "ethereum",
        @Query("language") language: String? = "en",
        @Query("apiKey") apiKey: String
    ): NewsResponseDto
}

