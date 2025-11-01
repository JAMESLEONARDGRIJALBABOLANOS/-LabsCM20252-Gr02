/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.jetnews.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Retrofit service for NewsAPI.org
 *
 * To use this service:
 * 1. Sign up at https://newsapi.org/
 * 2. Get your free API key
 * 3. Replace "YOUR_API_KEY_HERE" with your actual key
 */
interface NewsApiService {

    /**
     * Get top headlines from NewsAPI.
     *
     * @param category Category of news (e.g., "technology", "business", "sports", "entertainment", "general")
     * @param country Country code (e.g., "us", "co", "mx", "ar")
     * @param language Language code (e.g., "en", "es")
     * @param pageSize Number of results to return (max 100)
     * @param apiKey Your NewsAPI key
     */
    @GET("v2/top-headlines")
    suspend fun getTopHeadlines(
        @Query("category") category: String? = null,
        @Query("country") country: String = "us",
        @Query("language") language: String? = null,
        @Query("pageSize") pageSize: Int = 20,
        @Query("apiKey") apiKey: String
    ): NewsApiResponse

    /**
     * Search for articles by keyword.
     *
     * @param query Search query
     * @param sortBy Sort order: "relevancy", "popularity", or "publishedAt"
     * @param pageSize Number of results to return
     * @param apiKey Your NewsAPI key
     */
    @GET("v2/everything")
    suspend fun searchArticles(
        @Query("q") query: String,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("pageSize") pageSize: Int = 20,
        @Query("apiKey") apiKey: String
    ): NewsApiResponse

    companion object {
        private const val BASE_URL = "https://newsapi.org/"

        /**
         * Replace this with your actual NewsAPI key.
         * Get one for free at: https://newsapi.org/register
         */
        const val API_KEY = "101e04cbd67d401b977044d867708f7a"

        /**
         * Creates a configured instance of NewsApiService.
         */
        fun create(): NewsApiService {
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logger)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(NewsApiService::class.java)
        }
    }
}
