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

package com.example.jetnews.workers

import android.content.Context
import android.util.Log
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.jetnews.JetnewsApplication
import com.example.jetnews.data.database.JetnewsDatabase
import com.example.jetnews.data.database.toEntity
import com.example.jetnews.data.network.NewsApiService
import com.example.jetnews.glance.ui.JetnewsGlanceAppWidget
import com.example.jetnews.utils.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * CoroutineWorker that synchronizes news articles from NewsAPI in the background.
 *
 * This worker:
 * - Fetches the latest articles from NewsAPI using Retrofit
 * - Saves them to Room database
 * - Compares with previously seen articles
 * - Shows a notification if new articles are found
 * - Updates the Glance app widget with fresh content
 *
 * Demonstrates:
 * - CoroutineWorker usage
 * - Retrofit API consumption with suspend functions
 * - Room database operations
 * - Background data synchronization
 * - Notification handling
 * - Widget updates from background
 */
class SyncNewsWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "SyncNewsWorker"
        const val WORK_NAME = "sync_news_periodic_work"
        private const val PREFS_NAME = "jetnews_sync_prefs"
        private const val KEY_LAST_ARTICLE_COUNT = "last_article_count"
    }

    override suspend fun doWork(): androidx.work.ListenableWorker.Result {
        Log.d(TAG, "Starting news sync work...")

        return withContext(Dispatchers.IO) {
            try {
                // Get database instance
                val database = JetnewsDatabase.getDatabase(applicationContext)
                val articleDao = database.articleDao()

                // Get previous article count
                val prefs = applicationContext.getSharedPreferences(
                    PREFS_NAME,
                    Context.MODE_PRIVATE
                )
                val lastCount = prefs.getInt(KEY_LAST_ARTICLE_COUNT, 0)

                // Create NewsAPI service
                val newsApiService = NewsApiService.create()

                // Use fixed country (US) for better news availability
                // Language is not specified to get English news by default
                val country = "us"

                // Fetch articles from NewsAPI
                Log.d(TAG, "Fetching articles from NewsAPI (country=$country)...")
                val response = newsApiService.getTopHeadlines(
                    category = "technology",
                    country = country,
                    language = null, // Let API use default language for US
                    pageSize = 100, // Increased for more variety
                    apiKey = NewsApiService.API_KEY
                )

                if (response.status == "ok") {
                    Log.d(TAG, "API responded with ${response.articles.size} articles")

                    // Convert DTOs to entities and filter out nulls
                    val articles = response.articles
                        .mapNotNull { it.toEntity() }

                    if (articles.isNotEmpty()) {
                        // Save to database
                        Log.d(TAG, "Saving ${articles.size} articles to database...")
                        articleDao.insertArticles(articles)

                        // Get current article count
                        val currentCount = articleDao.getArticleCount()
                        val newArticlesCount = currentCount - lastCount

                        if (newArticlesCount > 0) {
                            Log.d(TAG, "Found $newArticlesCount new articles")

                            // Show notification for new articles
                            NotificationHelper.showNewArticlesNotification(
                                applicationContext,
                                newArticlesCount
                            )
                        } else {
                            Log.d(TAG, "No new articles found")
                        }

                        // Save current count for next sync
                        prefs.edit()
                            .putInt(KEY_LAST_ARTICLE_COUNT, currentCount)
                            .apply()

                        // Update the Glance widget with fresh data
                        Log.d(TAG, "Updating widget...")
                        JetnewsGlanceAppWidget().updateAll(applicationContext)

                        Log.d(TAG, "Sync completed successfully")
                        androidx.work.ListenableWorker.Result.success()
                    } else {
                        Log.w(TAG, "No valid articles to save")
                        androidx.work.ListenableWorker.Result.success()
                    }
                } else {
                    Log.e(TAG, "API returned error status: ${response.status}")
                    NotificationHelper.showSyncErrorNotification(
                        applicationContext,
                        "API error: ${response.status}"
                    )
                    androidx.work.ListenableWorker.Result.retry()
                }
            } catch (e: retrofit2.HttpException) {
                Log.e(TAG, "HTTP error during sync", e)
                val errorMessage = when (e.code()) {
                    401 -> "Invalid API key. Please check NewsApiService.API_KEY"
                    429 -> "Rate limit exceeded. Please wait before retrying"
                    else -> "HTTP error ${e.code()}"
                }
                NotificationHelper.showSyncErrorNotification(
                    applicationContext,
                    errorMessage
                )
                androidx.work.ListenableWorker.Result.retry()
            } catch (e: java.net.UnknownHostException) {
                Log.e(TAG, "Network unavailable", e)
                NotificationHelper.showSyncErrorNotification(
                    applicationContext,
                    "No internet connection"
                )
                androidx.work.ListenableWorker.Result.retry()
            } catch (e: Exception) {
                Log.e(TAG, "Sync work failed with exception", e)
                NotificationHelper.showSyncErrorNotification(
                    applicationContext,
                    "Sync error: ${e.localizedMessage}"
                )
                androidx.work.ListenableWorker.Result.failure()
            }
        }
    }
}
