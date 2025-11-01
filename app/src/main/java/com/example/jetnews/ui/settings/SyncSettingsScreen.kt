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

package com.example.jetnews.ui.settings

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.jetnews.R
import com.example.jetnews.ui.MainActivity
import com.example.jetnews.ui.theme.JetnewsTheme
import com.example.jetnews.utils.AppPreferences
import com.example.jetnews.workers.WorkerUtils

/**
 * Settings screen for controlling background news synchronization.
 *
 * Demonstrates:
 * - UI for WorkManager control
 * - Manual sync triggering
 * - Enable/disable periodic sync
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncSettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var syncEnabled by remember { mutableStateOf(true) }
    var lastSyncMessage by remember { mutableStateOf(context.getString(R.string.settings_never_synced)) }

    // Language state
    var selectedLanguage by remember {
        mutableStateOf(AppPreferences.getLanguage(context))
    }
    var languageExpanded by remember { mutableStateOf(false) }

    // Country state
    var selectedCountry by remember {
        mutableStateOf(AppPreferences.getCountry(context))
    }
    var countryExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.cd_navigate_up)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Language selector
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_language),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ExposedDropdownMenuBox(
                        expanded = languageExpanded,
                        onExpandedChange = { languageExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = when (selectedLanguage) {
                                "en" -> stringResource(R.string.language_english)
                                "es" -> stringResource(R.string.language_spanish)
                                else -> selectedLanguage
                            },
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = languageExpanded,
                            onDismissRequest = { languageExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.language_english)) },
                                onClick = {
                                    selectedLanguage = "en"
                                    AppPreferences.setLanguage(context, "en")
                                    languageExpanded = false
                                    WorkerUtils.scheduleImmediateSync(context)
                                    // Recreate activity to apply language change
                                    (context as? MainActivity)?.recreate()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.language_spanish)) },
                                onClick = {
                                    selectedLanguage = "es"
                                    AppPreferences.setLanguage(context, "es")
                                    languageExpanded = false
                                    WorkerUtils.scheduleImmediateSync(context)
                                    // Recreate activity to apply language change
                                    (context as? MainActivity)?.recreate()
                                }
                            )
                        }
                    }
                }
            }

            // Country selector - HIDDEN: App now uses US news only for better availability
            // Users can still change UI language above
            /*
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_country),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ExposedDropdownMenuBox(
                        expanded = countryExpanded,
                        onExpandedChange = { countryExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = when (selectedCountry) {
                                "us" -> stringResource(R.string.country_usa)
                                "co" -> stringResource(R.string.country_colombia)
                                "mx" -> stringResource(R.string.country_mexico)
                                "ar" -> stringResource(R.string.country_argentina)
                                else -> selectedCountry
                            },
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = countryExpanded,
                            onDismissRequest = { countryExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.country_usa)) },
                                onClick = {
                                    selectedCountry = "us"
                                    AppPreferences.setCountry(context, "us")
                                    countryExpanded = false
                                    WorkerUtils.scheduleImmediateSync(context)
                                    lastSyncMessage = context.getString(R.string.settings_sync_triggered)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.country_colombia)) },
                                onClick = {
                                    selectedCountry = "co"
                                    AppPreferences.setCountry(context, "co")
                                    countryExpanded = false
                                    WorkerUtils.scheduleImmediateSync(context)
                                    lastSyncMessage = context.getString(R.string.settings_sync_triggered)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.country_mexico)) },
                                onClick = {
                                    selectedCountry = "mx"
                                    AppPreferences.setCountry(context, "mx")
                                    countryExpanded = false
                                    WorkerUtils.scheduleImmediateSync(context)
                                    lastSyncMessage = context.getString(R.string.settings_sync_triggered)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.country_argentina)) },
                                onClick = {
                                    selectedCountry = "ar"
                                    AppPreferences.setCountry(context, "ar")
                                    countryExpanded = false
                                    WorkerUtils.scheduleImmediateSync(context)
                                    lastSyncMessage = context.getString(R.string.settings_sync_triggered)
                                }
                            )
                        }
                    }
                }
            }
            */

            // Information card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_sync),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_sync_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Sync toggle
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_auto_sync),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = stringResource(R.string.settings_sync_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = syncEnabled,
                        onCheckedChange = { enabled ->
                            syncEnabled = enabled
                            if (enabled) {
                                WorkerUtils.schedulePeriodicNewsSync(context)
                                lastSyncMessage = context.getString(R.string.settings_sync_enabled)
                            } else {
                                WorkerUtils.cancelPeriodicNewsSync(context)
                                lastSyncMessage = context.getString(R.string.settings_sync_disabled)
                            }
                        }
                    )
                }
            }

            // Manual sync button
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.settings_manual_sync),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_sync_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            WorkerUtils.scheduleImmediateSync(context)
                            lastSyncMessage = context.getString(R.string.settings_sync_triggered)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.settings_sync_now))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = lastSyncMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Technical info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Technical Details",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Uses CoroutineWorker for async operations\n" +
                                "• Respects battery and network constraints\n" +
                                "• Shows notifications for new articles\n" +
                                "• Updates widget automatically\n" +
                                "• Retries on failure",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Preview("Sync Settings Screen")
@Preview("Sync Settings Screen (dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewSyncSettingsScreen() {
    JetnewsTheme {
        SyncSettingsRoute(onBack = {})
    }
}
