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

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room database for Jetnews application.
 *
 * This database stores articles fetched from NewsAPI locally,
 * enabling offline access and faster loading times.
 *
 * Demonstrates:
 * - Room database setup
 * - Entity and DAO integration
 * - Singleton pattern for database instance
 */
@Database(
    entities = [ArticleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class JetnewsDatabase : RoomDatabase() {

    /**
     * Provides access to article operations.
     */
    abstract fun articleDao(): ArticleDao

    companion object {
        @Volatile
        private var INSTANCE: JetnewsDatabase? = null

        /**
         * Gets the singleton database instance.
         * Creates it if it doesn't exist.
         */
        fun getDatabase(context: Context): JetnewsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JetnewsDatabase::class.java,
                    "jetnews_database"
                )
                    .fallbackToDestructiveMigration() // For development - removes all data on schema change
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
