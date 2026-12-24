package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.TopicEntity
import com.example.data.model.TumourStreamCatalog
import com.example.data.preferences.ReaderSettings
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalEditorialColors

@Composable
fun TopicsSettingsScreen(
    topics: List<TopicEntity>,
    readerSettings: ReaderSettings,
    isSyncing: Boolean,
    estimatedCacheKb: Int,
    onSyncAll: () -> Unit,
    onSyncTopic: (TopicEntity) -> Unit,
    onOpenAudit: () -> Unit,
    onAddCustomTopic: (name: String, query: String, description: String) -> Unit,
    onDeleteCustomTopic: (TopicEntity) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetAutoSync: (Boolean) -> Unit,
    onSetUnreadOnlyDefault: (Boolean) -> Unit,
    onSetHideCorrespondence: (Boolean) -> Unit,
    onSetHumanEvidenceOnly: (Boolean) -> Unit = {},
    onSetJournalOncoScope: (Boolean) -> Unit = {},
    onPruneOldCache: () -> Unit,
    onClearUnbookmarked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddTopicDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("topics_settings_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Streams & Reader",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "10 solid-tumour & haematology streams (45 sub-streams) with human-first PubMed queries.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "quick_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onSyncAll,
                    enabled = !isSyncing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sync_all_topics_button"),
                ) {
                    Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(if (isSyncing) "Syncing…" else "Sync All")
                }
                OutlinedButton(
                    onClick = onOpenAudit,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_open_audit_button"),
                ) {
                    Icon(Icons.Outlined.Policy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Query Audit")
                }
            }
        }

        item(key = "reader_prefs") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Reading Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = readerSettings.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = AppThemeMode.entries.size,
                                ),
                                modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}"),
                            ) {
                                Text(mode.label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Abstract Font Size",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${(readerSettings.fontScale * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = readerSettings.fontScale,
                            onValueChange = onSetFontScale,
                            valueRange = 0.85f..1.35f,
                            steps = 4,
                            modifier = Modifier.testTag("font_scale_slider"),
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SettingToggleRow(
                        title = "Human-only clinical evidence",
                        subtitle = "Appends humans[MH] NOT (animals[MH] NOT humans[MH]); keeps unindexed ahead-of-print trials visible",
                        checked = readerSettings.humanEvidenceOnly,
                        onCheckedChange = onSetHumanEvidenceOnly,
                        testTag = "settings_human_only_switch",
                    )

                    SettingToggleRow(
                        title = "Oncology-only in general journals",
                        subtitle = "Restricts NEJM, Lancet, JAMA, BMJ & Nat Med to oncology hits when off full-issue mode",
                        checked = readerSettings.journalOncoScopeOnly,
                        onCheckedChange = onSetJournalOncoScope,
                        testTag = "settings_journal_onco_scope_switch",
                    )

                    SettingToggleRow(
                        title = "Hide correspondence",
                        subtitle = "Suppress Letters, Comments, Editorials & Errata in Digest",
                        checked = readerSettings.hideCorrespondence,
                        onCheckedChange = onSetHideCorrespondence,
                        testTag = "settings_hide_corresp_switch",
                    )

                    SettingToggleRow(
                        title = "Auto-sync on first launch",
                        subtitle = "Fetches recent abstracts when online and cache is empty",
                        checked = readerSettings.autoSyncOnLaunch,
                        onCheckedChange = onSetAutoSync,
                        testTag = "auto_sync_switch",
                    )

                    SettingToggleRow(
                        title = "Show unread only by default",
                        subtitle = "Focus Digest on new literature you haven't opened yet",
                        checked = readerSettings.unreadOnlyDefault,
                        onCheckedChange = onSetUnreadOnlyDefault,
                        testTag = "unread_default_switch",
                    )
                }
            }
        }

        item(key = "topics_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tumour Streams",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedButton(
                    onClick = { showAddTopicDialog = true },
                    modifier = Modifier.testTag("add_topic_button"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Custom")
                }
            }
        }

        items(topics, key = { it.slug }) { topic ->
            TopicCard(
                topic = topic,
                isSyncing = isSyncing,
                onSync = { onSyncTopic(topic) },
                onDelete = if (!topic.isBuiltIn) ({ onDeleteCustomTopic(topic) }) else null,
            )
        }

        item(key = "cache_controls") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Offline Cache Maintenance",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (estimatedCacheKb >= 1024) {
                                String.format("%.1f MB", estimatedCacheKb / 1024f)
                            } else {
                                "$estimatedCacheKb KB"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = "Bookmarked papers, read-log dates, and personal clinical notes are always preserved when pruning.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPruneOldCache,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prune_cache_button"),
                        ) {
                            Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Prune >30d")
                        }
                        OutlinedButton(
                            onClick = onClearUnbookmarked,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("clear_unbookmarked_button"),
                        ) {
                            Text("Clear Unsaved")
                        }
                    }
                }
            }
        }

        item(key = "attribution") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Verbatim-Only & Query Attribution",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Abstracts are displayed verbatim from NCBI PubMed E-utilities with zero AI summarization. Oncology Brigest v1.0 covers 10 solid-tumour & haematology streams (45 sub-streams) with parenthesised MeSH/tiab queries, UK/US spelling variants, Phase I–III trial tags, and toggleable human-only filtering. Personal CPD tool — not clinical decision support.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (showAddTopicDialog) {
        AddCustomTopicDialog(
            onDismiss = { showAddTopicDialog = false },
            onAdd = { name, query, description ->
                onAddCustomTopic(name, query, description)
                showAddTopicDialog = false
            },
        )
    }
}

@Composable
private fun TopicCard(
    topic: TopicEntity,
    isSyncing: Boolean,
    onSync: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val editorial = LocalEditorialColors.current
    val accent = editorial.domainColor(topic.slug)
    val spec = TumourStreamCatalog.bySlug(topic.slug)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = topic.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (spec != null) {
                        Surface(
                            color = accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(5.dp),
                        ) {
                            Text(
                                text = "${spec.substreams.size} SUB • ${spec.code}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = topic.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
                Text(
                    text = if (topic.lastSyncedAt > 0L) {
                        "Synced ${formatRelativeTime(topic.lastSyncedAt)}  •  ${topic.lastSyncCount} fetched"
                    } else {
                        spec?.source ?: "Custom query — ready to sync"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }

            IconButton(
                onClick = onSync,
                enabled = !isSyncing,
                modifier = Modifier.testTag("sync_topic_${topic.slug}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Sync,
                    contentDescription = "Sync ${topic.name}",
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_topic_${topic.slug}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete ${topic.name}",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun AddCustomTopicDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, query: String, description: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New PubMed Topic") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Parenthesise any OR-union preceding AND (PubMed evaluates strictly left-to-right).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Stream name") },
                    placeholder = { Text("e.g., ctDNA MRD") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_topic_name_input"),
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("PubMed query") },
                    placeholder = { Text("e.g., (\"ctDNA\" OR \"circulating tumor DNA\") AND \"minimal residual disease\"") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_topic_query_input"),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short description (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, query, description) },
                enabled = name.isNotBlank() && query.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_topic_button"),
            ) {
                Text("Add & Sync")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
