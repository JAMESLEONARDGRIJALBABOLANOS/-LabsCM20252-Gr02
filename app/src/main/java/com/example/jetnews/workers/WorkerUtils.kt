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
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Utility object for configuring and managing WorkManager tasks.
 *
 * Demonstrates:
 * - PeriodicWorkRequest configuration
 * - Work constraints (network, battery)
 * - Work scheduling with ExistingPeriodicWorkPolicy
 */
object WorkerUtils {

    /**
     * Default sync interval in hours.
     * For testing, you can change this to minutes using TimeUnit.MINUTES
     */
    private const val SYNC_INTERVAL_HOURS = 3L

    /**
     * Schedules periodic news synchronization work.
     *
     * This sets up a PeriodicWorkRequest that:
     * - Runs every [SYNC_INTERVAL_HOURS] hours
     * - Only executes when network is available (WiFi or cellular)
     * - Only executes when device is not in battery saver mode
     * - Replaces any existing sync work
     *
     * @param context Application context
     */
    fun schedulePeriodicNewsSync(context: Context) {
        // Define constraints for when the work should run
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED) // Requires any network connection
            .setRequiresBatteryNotLow(true) // Won't run if battery is low
            .build()

        // Create a periodic work request
        val syncWorkRequest = PeriodicWorkRequestBuilder<SyncNewsWorker>(
            repeatInterval = SYNC_INTERVAL_HOURS,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .addTag(SyncNewsWorker.WORK_NAME)
            .build()

        // Enqueue the work, replacing any existing periodic sync work
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            SyncNewsWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // Keep existing work if already scheduled
            syncWorkRequest
        )
    }

    /**
     * Cancels the periodic news synchronization work.
     *
     * @param context Application context
     */
    fun cancelPeriodicNewsSync(context: Context) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(SyncNewsWorker.WORK_NAME)
    }

    /**
     * Schedules an immediate one-time sync (useful for manual refresh).
     *
     * @param context Application context
     */
    fun scheduleImmediateSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncWorkRequest = androidx.work.OneTimeWorkRequestBuilder<SyncNewsWorker>()
            .setConstraints(constraints)
            .addTag("immediate_sync")
            .build()

        WorkManager.getInstance(context).enqueue(syncWorkRequest)
    }
}
