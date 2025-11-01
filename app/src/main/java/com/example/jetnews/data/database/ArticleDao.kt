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

package com.example.jetnews.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for articles.
 *
 * Demonstrates various Room query patterns:
 * - Suspend functions for one-time queries
 * - Flow for reactive queries
 * - Insert with conflict strategy
 * - Update operations
 */
@Dao
interface ArticleDao {

    /**
     * Get all articles ordered by published date (newest first).
     * Returns a Flow for reactive updates.
     */
    @Query("SELECT * FROM articles ORDER BY published_at DESC")
    fun getAllArticlesFlow(): Flow<List<ArticleEntity>>

    /**
     * Get all articles as a one-time query.
     */
    @Query("SELECT * FROM articles ORDER BY published_at DESC")
    suspend fun getAllArticles(): List<ArticleEntity>

    /**
     * Get a specific article by ID.
     */
    @Query("SELECT * FROM articles WHERE id = :articleId")
    suspend fun getArticleById(articleId: String): ArticleEntity?

    /**
     * Get favorite articles.
     * Returns a Flow for reactive updates.
     */
    @Query("SELECT * FROM articles WHERE is_favorite = 1 ORDER BY published_at DESC")
    fun getFavoriteArticlesFlow(): Flow<List<ArticleEntity>>

    /**
     * Get IDs of favorite articles.
     */
    @Query("SELECT id FROM articles WHERE is_favorite = 1")
    fun getFavoriteArticleIdsFlow(): Flow<List<String>>

    /**
     * Insert multiple articles.
     * REPLACE strategy will update existing articles with same ID.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    /**
     * Insert a single article.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: ArticleEntity)

    /**
     * Update an article.
     */
    @Update
    suspend fun updateArticle(article: ArticleEntity)

    /**
     * Toggle favorite status for an article.
     */
    @Query("UPDATE articles SET is_favorite = NOT is_favorite WHERE id = :articleId")
    suspend fun toggleFavorite(articleId: String)

    /**
     * Delete all articles.
     * Useful for refresh operations.
     */
    @Query("DELETE FROM articles")
    suspend fun deleteAllArticles()

    /**
     * Delete old articles (older than specified timestamp).
     */
    @Query("DELETE FROM articles WHERE created_at < :timestamp AND is_favorite = 0")
    suspend fun deleteOldArticles(timestamp: Long)

    /**
     * Get count of articles.
     */
    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getArticleCount(): Int

    /**
     * Search articles by title or description.
     */
    @Query("""
        SELECT * FROM articles
        WHERE title LIKE '%' || :query || '%'
        OR description LIKE '%' || :query || '%'
        OR source_name LIKE '%' || :query || '%'
        ORDER BY published_at DESC
    """)
    suspend fun searchArticles(query: String): List<ArticleEntity>

    /**
     * Search articles reactively.
     */
    @Query("""
        SELECT * FROM articles
        WHERE title LIKE '%' || :query || '%'
        OR description LIKE '%' || :query || '%'
        OR source_name LIKE '%' || :query || '%'
        ORDER BY published_at DESC
    """)
    fun searchArticlesFlow(query: String): Flow<List<ArticleEntity>>
}
