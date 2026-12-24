package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.IfFilter
import com.example.data.model.JournalCatalog
import com.example.data.model.RelDateWindow
import com.example.data.model.StudyFilter
import com.example.ui.components.ImpactFactorBadge
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    relDateWindow: RelDateWindow,
    studyFilter: StudyFilter,
    ifFilter: IfFilter,
    selectedJournals: Set<String>,
    unreadOnly: Boolean,
    hideCorrespondence: Boolean,
    humanEvidenceOnly: Boolean = true,
    journalOncoScopeOnly: Boolean = false,
    expandJournalsByDefault: Boolean = false,
    onSelectRelDate: (RelDateWindow) -> Unit,
    onSelectStudyFilter: (StudyFilter) -> Unit,
    onSelectIfFilter: (IfFilter) -> Unit,
    onToggleJournal: (String) -> Unit,
    onSetJournalGroupSelected: (groupId: String, selectAll: Boolean) -> Unit = { _, _ -> },
    onClearJournals: () -> Unit,
    onToggleUnread: () -> Unit,
    onToggleHideCorrespondence: (Boolean) -> Unit,
    onToggleHumanEvidenceOnly: (Boolean) -> Unit = {},
    onToggleJournalOncoScope: (Boolean) -> Unit = {},
    onResetAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    var journalsExpanded by remember { mutableStateOf(expandJournalsByDefault || selectedJournals.isNotEmpty()) }
    var expandedGroupIds by remember {
        mutableStateOf(
            JournalCatalog.groups
                .filter { g -> g.journals.any { it.titleAbbrev in selectedJournals } }
                .map { it.id }
                .toSet(),
        )
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Digest Filters",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                    onClick = onResetAll,
                    modifier = Modifier.testTag("filter_sheet_reset"),
                ) {
                    Text("Reset")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PUBMED SYNC WINDOW (EDAT INDEX DATE)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    RelDateWindow.entries.forEachIndexed { idx, w ->
                        SegmentedButton(
                            selected = relDateWindow == w,
                            onClick = { onSelectRelDate(w) },
                            shape = SegmentedButtonDefaults.itemShape(idx, RelDateWindow.entries.size),
                            modifier = Modifier.testTag("reldate_${w.days}"),
                        ) {
                            Text(w.label, maxLines = 1)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "STUDY TYPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StudyFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = studyFilter == filter,
                            onClick = { onSelectStudyFilter(filter) },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("study_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "APPROX. IMPACT FACTOR (2024 JCR — TRIAGE ONLY)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IfFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = ifFilter == filter,
                            onClick = { onSelectIfFilter(filter) },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                            modifier = Modifier.testTag("if_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
                Text(
                    text = "Unlisted journals stay visible. Filtered client-side against cached abstracts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { journalsExpanded = !journalsExpanded }
                        .padding(vertical = 4.dp)
                        .testTag("toggle_journals_section"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedJournals.isEmpty()) {
                                "CURATED JOURNALS (${JournalCatalog.allJournals.size})"
                            } else {
                                "CURATED JOURNALS (${selectedJournals.size} SELECTED)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Expand a group to tick individual journals",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (selectedJournals.isNotEmpty()) {
                        TextButton(
                            onClick = onClearJournals,
                            modifier = Modifier.testTag("clear_journals_button"),
                        ) {
                            Text("Clear")
                        }
                    }
                    Icon(
                        imageVector = if (journalsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (journalsExpanded) "Collapse journals" else "Expand journals",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                AnimatedVisibility(visible = journalsExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        JournalCatalog.groups.forEach { group ->
                            val isGroupOpen = group.id in expandedGroupIds
                            val selectedInGroup = group.journals.count { it.titleAbbrev in selectedJournals }
                            val allSelected = selectedInGroup == group.journals.size

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedInGroup > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clickable {
                                                expandedGroupIds = if (isGroupOpen) {
                                                    expandedGroupIds - group.id
                                                } else {
                                                    expandedGroupIds + group.id
                                                }
                                            }
                                            .padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 6.dp)
                                            .testTag("journal_group_toggle_${group.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = group.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (selectedInGroup > 0) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            ) {
                                                Text(
                                                    text = if (selectedInGroup > 0) "$selectedInGroup/${group.journals.size}"
                                                    else "${group.journals.size}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selectedInGroup > 0) MaterialTheme.colorScheme.onPrimaryContainer
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = if (isGroupOpen) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                            contentDescription = if (isGroupOpen) "Collapse ${group.label}" else "Expand ${group.label}",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    AnimatedVisibility(visible = isGroupOpen) {
                                        Column {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp),
                                                horizontalArrangement = Arrangement.End,
                                            ) {
                                                TextButton(
                                                    onClick = { onSetJournalGroupSelected(group.id, !allSelected) },
                                                    modifier = Modifier.testTag("journal_group_select_all_${group.id}"),
                                                ) {
                                                    Text(if (allSelected) "Clear group" else "Select all")
                                                }
                                            }

                                            group.journals.forEach { journal ->
                                                val isChecked = journal.titleAbbrev in selectedJournals
                                                val tagId = journal.titleAbbrev.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_")
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 48.dp)
                                                        .clickable { onToggleJournal(journal.titleAbbrev) }
                                                        .padding(start = 6.dp, end = 12.dp, top = 2.dp, bottom = 2.dp)
                                                        .testTag("journal_row_$tagId"),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Checkbox(
                                                        checked = isChecked,
                                                        onCheckedChange = { onToggleJournal(journal.titleAbbrev) },
                                                        modifier = Modifier.testTag("journal_checkbox_$tagId"),
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = journal.displayName,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                        Text(
                                                            text = journal.titleAbbrev,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                    ImpactFactorBadge(impactFactor = journal.approxIf)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Unread only",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Hide papers you have already opened",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = unreadOnly,
                    onCheckedChange = { onToggleUnread() },
                    modifier = Modifier.testTag("sheet_unread_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Hide correspondence",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Suppress Letters, Comments, Editorials & Errata",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = hideCorrespondence,
                    onCheckedChange = onToggleHideCorrespondence,
                    modifier = Modifier.testTag("sheet_hide_corresp_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Human-only clinical evidence",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Excludes pure animal/cell-line studies. Keeps human trials with correlative data & unindexed ahead-of-print articles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = humanEvidenceOnly,
                    onCheckedChange = onToggleHumanEvidenceOnly,
                    modifier = Modifier.testTag("sheet_human_only_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Oncology-only in general journals",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Off shows full issues (NEJM, Lancet, JAMA, BMJ, Nat Med)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = journalOncoScopeOnly,
                    onCheckedChange = onToggleJournalOncoScope,
                    modifier = Modifier.testTag("sheet_journal_onco_scope_switch"),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("filter_sheet_done"),
            ) {
                Text("Apply Filters")
            }
        }
    }
}
