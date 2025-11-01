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

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.jetnews.R
import com.example.jetnews.data.network.ArticleDto
import com.example.jetnews.model.Metadata
import com.example.jetnews.model.Paragraph
import com.example.jetnews.model.ParagraphType
import com.example.jetnews.model.Post
import com.example.jetnews.model.PostAuthor
import com.example.jetnews.model.Publication
import java.security.MessageDigest

/**
 * Room entity for storing news articles locally.
 *
 * This entity stores articles fetched from NewsAPI in a local SQLite database.
 */
@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "content")
    val content: String?,

    @ColumnInfo(name = "author")
    val author: String?,

    @ColumnInfo(name = "source_name")
    val sourceName: String?,

    @ColumnInfo(name = "url")
    val url: String,

    @ColumnInfo(name = "image_url")
    val imageUrl: String?,

    @ColumnInfo(name = "published_at")
    val publishedAt: String,

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Converts ArticleDto (from API) to ArticleEntity (for Room).
 */
fun ArticleDto.toEntity(): ArticleEntity? {
    // Skip articles without required fields
    if (title.isNullOrBlank() || url.isNullOrBlank()) return null

    // Generate a unique ID from the URL
    val id = generateArticleId(url)

    return ArticleEntity(
        id = id,
        title = title,
        description = description,
        content = content,
        author = author,
        sourceName = source?.name,
        url = url,
        imageUrl = urlToImage,
        publishedAt = publishedAt ?: "",
        isFavorite = false
    )
}

/**
 * Converts ArticleEntity to Post (domain model).
 */
fun ArticleEntity.toPost(): Post {
    // Create paragraphs from content
    val paragraphs = mutableListOf<Paragraph>()

    // Add description as subtitle paragraph
    if (!description.isNullOrBlank()) {
        paragraphs.add(
            Paragraph(
                type = ParagraphType.Subhead,
                text = description
            )
        )
    }

    // Add content split into paragraphs
    if (!content.isNullOrBlank()) {
        content.split("\n\n").forEach { paragraph ->
            if (paragraph.isNotBlank()) {
                paragraphs.add(
                    Paragraph(
                        type = ParagraphType.Text,
                        text = paragraph.trim()
                    )
                )
            }
        }
    }

    // Extract read time from content length (approx 200 words per minute)
    val wordCount = (content?.split(" ")?.size ?: 100)
    val readTimeMinutes = maxOf(1, wordCount / 200)

    return Post(
        id = id,
        title = title,
        subtitle = description,
        url = url,
        publication = if (sourceName != null) {
            Publication(name = sourceName, logoUrl = "")
        } else null,
        metadata = Metadata(
            author = PostAuthor(name = author ?: "Unknown", url = null),
            date = formatPublishedDate(publishedAt),
            readTimeMinutes = readTimeMinutes
        ),
        paragraphs = paragraphs,
        imageId = R.drawable.post_1, // Default image
        imageThumbId = R.drawable.post_1_thumb,
        imageUrl = imageUrl // Use remote image from NewsAPI
    )
}

/**
 * Generates a unique ID for an article based on its URL.
 */
private fun generateArticleId(url: String): String {
    val bytes = MessageDigest.getInstance("MD5").digest(url.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }.take(16)
}

/**
 * Formats the published date string for display.
 */
private fun formatPublishedDate(publishedAt: String): String {
    return try {
        // NewsAPI returns ISO 8601 format: "2023-01-01T12:00:00Z"
        // Extract date part
        publishedAt.substring(0, 10)
    } catch (e: Exception) {
        "Unknown date"
    }
}
