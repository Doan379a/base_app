package com.example.base_ads.data.repository

import android.util.Log
import com.example.base_ads.BuildConfig
import com.example.base_ads.data.model.Article
import com.example.base_ads.data.model.toDomain
import com.example.base_ads.data.remote.NewsApiService
import javax.inject.Inject

class NewsRepository @Inject constructor(private val apiService: NewsApiService) {
    val apiKey = BuildConfig.NEWS_API_KEY

    suspend fun fetchBitcoinArticles(): List<Article> {
        val response = apiService.getBitcoinArticles(apiKey = apiKey, language = "en")
        Log.d("Check_1", "fetchBitcoinArticles:$response ")
        return response.articles.map { it.toDomain() }
    }
}