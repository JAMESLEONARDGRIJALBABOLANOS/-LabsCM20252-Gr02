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

package com.example.jetnews.data.interests.impl

import android.content.Context
import android.util.Log
import com.example.jetnews.data.Result
import com.example.jetnews.data.interests.InterestArticle
import com.example.jetnews.data.interests.InterestSection
import com.example.jetnews.data.interests.InterestsRepository
import com.example.jetnews.data.interests.TopicSelection
import com.example.jetnews.data.network.NewsApiService
import com.example.jetnews.utils.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Implementation of InterestsRepository that uses NewsAPI to fetch articles
 * from different categories: Culture (entertainment), Politics (general news), and Sports.
 */
class NewsApiInterestsRepository(
    private val context: Context
) : InterestsRepository {

    private val newsApiService = NewsApiService.create()

    // State flows for selected items
    private val selectedTopics = MutableStateFlow<Set<TopicSelection>>(emptySet())
    private val selectedPeople = MutableStateFlow<Set<String>>(emptySet())
    private val selectedPublications = MutableStateFlow<Set<String>>(emptySet())

    companion object {
        private const val TAG = "NewsApiInterests"
    }

    /**
     * Get Culture articles (entertainment category from NewsAPI)
     */
    override suspend fun getTopics(): Result<List<InterestSection>> {
        return try {
            // Fixed to US for better news availability
            val country = "us"

            Log.d(TAG, "Fetching Culture/Entertainment articles (country=$country)")

            val response = newsApiService.getTopHeadlines(
                category = "entertainment",
                country = country,
                language = null, // Let API decide based on country
                pageSize = 100, // Increased for more variety
                apiKey = NewsApiService.API_KEY
            )

            Log.d(TAG, "Culture API status: ${response.status}, totalResults: ${response.totalResults}")

            if (response.status == "ok") {
                Log.d(TAG, "Culture API returned ${response.articles.size} articles")

                // Group articles by source
                val articlesBySource = response.articles
                    .filter { it.source?.name != null && it.title != null }
                    .groupBy { it.source?.name ?: "Unknown" }
                    .map { (source, articles) ->
                        InterestSection(
                            title = source,
                            interests = articles.mapNotNull { it.title }
                        )
                    }

                Log.d(TAG, "Culture: Grouped into ${articlesBySource.size} sections")
                Result.Success(articlesBySource)
            } else {
                Log.e(TAG, "Culture API error: ${response.status}")
                Result.Error(Exception("API error: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Culture fetch failed", e)
            Result.Error(e)
        }
    }

    /**
     * Get Politics articles (general category from NewsAPI)
     */
    override suspend fun getPeople(): Result<List<String>> {
        return try {
            // Fixed to US for better news availability
            val country = "us"

            Log.d(TAG, "Fetching Politics/General articles (country=$country)")

            val response = newsApiService.getTopHeadlines(
                category = null, // General category - no specific category
                country = country,
                language = null,
                pageSize = 100, // Increased for more variety
                apiKey = NewsApiService.API_KEY
            )

            Log.d(TAG, "Politics API status: ${response.status}, totalResults: ${response.totalResults}")

            if (response.status == "ok") {
                val articleTitles = response.articles
                    .mapNotNull { it.title }
                    .filter { it.isNotBlank() }

                Log.d(TAG, "Politics: Found ${articleTitles.size} articles")
                Result.Success(articleTitles)
            } else {
                Log.e(TAG, "Politics API error: ${response.status}")
                Result.Error(Exception("API error: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Politics fetch failed", e)
            Result.Error(e)
        }
    }

    /**
     * Get Sports articles (sports category from NewsAPI)
     */
    override suspend fun getPublications(): Result<List<String>> {
        return try {
            // Fixed to US for better news availability
            val country = "us"

            Log.d(TAG, "Fetching Sports articles (country=$country)")

            val response = newsApiService.getTopHeadlines(
                category = "sports",
                country = country,
                language = null,
                pageSize = 100, // Increased for more variety
                apiKey = NewsApiService.API_KEY
            )

            Log.d(TAG, "Sports API status: ${response.status}, totalResults: ${response.totalResults}")

            if (response.status == "ok") {
                val articleTitles = response.articles
                    .mapNotNull { it.title }
                    .filter { it.isNotBlank() }

                Log.d(TAG, "Sports: Found ${articleTitles.size} articles")
                Result.Success(articleTitles)
            } else {
                Log.e(TAG, "Sports API error: ${response.status}")
                Result.Error(Exception("API error: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sports fetch failed", e)
            Result.Error(e)
        }
    }

    /**
     * Get Culture/Entertainment articles with full details for clickable cards.
     */
    override suspend fun getCultureArticles(): Result<List<InterestArticle>> {
        return try {
            // Fixed to US for better news availability
            val country = "us"

            Log.d(TAG, "Fetching Culture articles with details (country=$country)")

            val response = newsApiService.getTopHeadlines(
                category = "entertainment",
                country = country,
                language = null,
                pageSize = 100, // Increased for more variety
                apiKey = NewsApiService.API_KEY
            )

            if (response.status == "ok") {
                val articles = response.articles
                    .filter { it.title != null && it.url != null }
                    .map { article ->
                        InterestArticle(
                            title = article.title ?: "",
                            description = article.description,
                            url = article.url ?: "",
                            imageUrl = article.urlToImage,
                            source = article.source?.name ?: "Unknown",
                            publishedAt = article.publishedAt
                        )
                    }

                Log.d(TAG, "Culture: Returning ${articles.size} detailed articles")
                Result.Success(articles)
            } else {
                Log.e(TAG, "Culture API error: ${response.status}")
                Result.Error(Exception("API error: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Culture detailed fetch failed", e)
            Result.Error(e)
        }
    }

    /**
     * Get Politics/General articles with full details for clickable cards.
     */
    override suspend fun getPoliticsArticles(): Result<List<InterestArticle>> {
        return try {
            // Fixed to US for better news availability
            val country = "us"

            Log.d(TAG, "Fetching Politics articles with details (country=$country)")

            val response = newsApiService.getTopHeadlines(
                category = null,
                country = country,
                language = null,
                pageSize = 100, // Increased for more variety
                apiKey = NewsApiService.API_KEY
            )

            if (response.status == "ok") {
                val articles = response.articles
                    .filter { it.title != null && it.url != null }
                    .map { article ->
                        InterestArticle(
                            title = article.title ?: "",
                            description = article.description,
                            url = article.url ?: "",
                            imageUrl = article.urlToImage,
                            source = article.source?.name ?: "Unknown",
                            publishedAt = article.publishedAt
                        )
                    }

                Log.d(TAG, "Politics: Returning ${articles.size} detailed articles")
                Result.Success(articles)
            } else {
                Log.e(TAG, "Politics API error: ${response.status}")
                Result.Error(Exception("API error: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Politics detailed fetch failed", e)
            Result.Error(e)
        }
    }

    /**
     * Get Sports articles with full details for clickable cards.
     */
    override suspend fun getSportsArticles(): Result<List<InterestArticle>> {
        return try {
            // Fixed to US for better news availability
            val country = "us"

            Log.d(TAG, "Fetching Sports articles with details (country=$country)")

            val response = newsApiService.getTopHeadlines(
                category = "sports",
                country = country,
                language = null,
                pageSize = 100, // Increased for more variety
                apiKey = NewsApiService.API_KEY
            )

            if (response.status == "ok") {
                val articles = response.articles
                    .filter { it.title != null && it.url != null }
                    .map { article ->
                        InterestArticle(
                            title = article.title ?: "",
                            description = article.description,
                            url = article.url ?: "",
                            imageUrl = article.urlToImage,
                            source = article.source?.name ?: "Unknown",
                            publishedAt = article.publishedAt
                        )
                    }

                Log.d(TAG, "Sports: Returning ${articles.size} detailed articles")
                Result.Success(articles)
            } else {
                Log.e(TAG, "Sports API error: ${response.status}")
                Result.Error(Exception("API error: ${response.status}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sports detailed fetch failed", e)
            Result.Error(e)
        }
    }

    override suspend fun toggleTopicSelection(topic: TopicSelection) {
        selectedTopics.value = selectedTopics.value.let { current ->
            if (current.contains(topic)) current - topic
            else current + topic
        }
    }

    override suspend fun togglePersonSelected(person: String) {
        selectedPeople.value = selectedPeople.value.let { current ->
            if (current.contains(person)) current - person
            else current + person
        }
    }

    override suspend fun togglePublicationSelected(publication: String) {
        selectedPublications.value = selectedPublications.value.let { current ->
            if (current.contains(publication)) current - publication
            else current + publication
        }
    }

    override fun observeTopicsSelected(): Flow<Set<TopicSelection>> = selectedTopics

    override fun observePeopleSelected(): Flow<Set<String>> = selectedPeople

    override fun observePublicationSelected(): Flow<Set<String>> = selectedPublications
}
