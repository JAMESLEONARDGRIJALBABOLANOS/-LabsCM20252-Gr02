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

package com.example.jetnews.data.posts.impl

import android.util.Log
import com.example.jetnews.data.Result
import com.example.jetnews.data.database.ArticleDao
import com.example.jetnews.data.database.toPost
import com.example.jetnews.data.posts.PostsRepository
import com.example.jetnews.model.Post
import com.example.jetnews.model.PostsFeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementation of PostsRepository that uses Room database as data source.
 *
 * This repository:
 * - Reads articles from local Room database
 * - Provides reactive updates via Flow
 * - Manages favorite articles
 * - Works offline-first (data comes from local DB, synced by Worker)
 *
 * Demonstrates:
 * - Repository pattern with Room
 * - Flow transformations
 * - Coroutines with Dispatchers.IO
 * - Offline-first architecture
 */
class RoomPostsRepository(
    private val articleDao: ArticleDao
) : PostsRepository {

    // Keep track of favorite article IDs
    private val favoriteIds = mutableSetOf<String>()

    init {
        // Initialize favorites from database
        // This will be updated reactively via observeFavorites()
    }

    override suspend fun getPost(postId: String?): Result<Post> {
        return withContext(Dispatchers.IO) {
            try {
                if (postId == null) {
                    return@withContext Result.Error(IllegalArgumentException("Post ID is null"))
                }

                val article = articleDao.getArticleById(postId)
                if (article != null) {
                    Result.Success(article.toPost())
                } else {
                    Result.Error(IllegalArgumentException("Post not found: $postId"))
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun getPostsFeed(): Result<PostsFeed> {
        return withContext(Dispatchers.IO) {
            try {
                val articles = articleDao.getAllArticles()

                if (articles.isEmpty()) {
                    // Return empty feed with helpful message
                    return@withContext Result.Success(
                        PostsFeed(
                            highlightedPost = null,
                            recommendedPosts = emptyList(),
                            popularPosts = emptyList(),
                            recentPosts = emptyList()
                        )
                    )
                }

                // Convert articles to posts
                val posts = articles.map { it.toPost() }

                // Organize posts into feed sections
                val highlightedPost = posts.firstOrNull()
                val recommendedPosts = posts.take(5)
                val popularPosts = posts.drop(5).take(5)
                val recentPosts = posts.drop(10)

                Result.Success(
                    PostsFeed(
                        highlightedPost = highlightedPost,
                        recommendedPosts = recommendedPosts,
                        popularPosts = popularPosts,
                        recentPosts = recentPosts
                    )
                )
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override fun observeFavorites(): Flow<Set<String>> {
        return articleDao.getFavoriteArticleIdsFlow()
            .map { ids ->
                favoriteIds.clear()
                favoriteIds.addAll(ids)
                ids.toSet()
            }
    }

    override fun observePostsFeed(): Flow<PostsFeed?> {
        return articleDao.getAllArticlesFlow()
            .map { articles ->
                if (articles.isEmpty()) {
                    null
                } else {
                    val posts = articles.map { it.toPost() }

                    PostsFeed(
                        highlightedPost = posts.firstOrNull(),
                        recommendedPosts = posts.take(5),
                        popularPosts = posts.drop(5).take(5),
                        recentPosts = posts.drop(10)
                    )
                }
            }
    }

    override suspend fun toggleFavorite(postId: String) {
        withContext(Dispatchers.IO) {
            try {
                articleDao.toggleFavorite(postId)

                // Update local cache
                if (favoriteIds.contains(postId)) {
                    favoriteIds.remove(postId)
                } else {
                    favoriteIds.add(postId)
                }
            } catch (e: Exception) {
                // Log error or handle it
                e.printStackTrace()
            }
        }
    }

    override suspend fun searchPosts(query: String): Result<List<Post>> {
        return withContext(Dispatchers.IO) {
            try {
                Log.d("RoomPostsRepository", "searchPosts called with query: '$query'")
                if (query.isBlank()) {
                    val articles = articleDao.getAllArticles()
                    Log.d("RoomPostsRepository", "Blank query - returning all ${articles.size} articles")
                    Result.Success(articles.map { it.toPost() })
                } else {
                    val articles = articleDao.searchArticles(query)
                    Log.d("RoomPostsRepository", "Search found ${articles.size} articles for query '$query'")
                    Result.Success(articles.map { it.toPost() })
                }
            } catch (e: Exception) {
                Log.e("RoomPostsRepository", "Error searching posts", e)
                Result.Error(e)
            }
        }
    }

    override suspend fun getFavoritePosts(): Result<List<Post>> {
        return withContext(Dispatchers.IO) {
            try {
                val favoriteArticles = articleDao.getFavoriteArticlesFlow()
                Result.Success(emptyList()) // Placeholder - use flow instead
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override fun observeFavoritePosts(): Flow<List<Post>> {
        return articleDao.getFavoriteArticlesFlow()
            .map { articles -> articles.map { it.toPost() } }
    }
}
