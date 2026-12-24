package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.ui.components.EvidenceBadge
import com.example.ui.components.ImpactFactorBadge
import com.example.ui.components.OpenAccessBadge
import com.example.ui.theme.LocalEditorialColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ArticleReaderScreen(
    article: ArticleEntity,
    topicName: String,
    fontScale: Float,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleRead: () -> Unit,
    onSaveNote: (String) -> Unit,
    onTapMeshTerm: (String) -> Unit,
    onRefreshArticle: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val editorial = LocalEditorialColors.current
    val domainColor = editorial.domainColor(article.topicSlug)

    var noteDraft by remember(article.pmid) { mutableStateOf(article.userNote) }
    LaunchedEffect(article.userNote, article.pmid) {
        noteDraft = article.userNote
    }

    val abstractSections = remember(article.abstractEncoded) { article.abstractSections }
    val meshTerms = remember(article.meshTermsCsv) { article.meshTerms }
    val bodySp = (16f * fontScale).sp
    val lineHeightSp = (26f * fontScale).sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
            navigationIcon = {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                }
            },
            title = {
                Text(
                    text = topicName.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = domainColor,
                )
            },
            actions = {
                IconButton(
                    onClick = onToggleRead,
                    modifier = Modifier.testTag("reader_toggle_read_button"),
                ) {
                    Icon(
                        imageVector = if (article.isRead) Icons.Outlined.CheckCircle else Icons.Outlined.MarkEmailUnread,
                        contentDescription = if (article.isRead) "Mark unread" else "Mark read",
                        tint = if (article.isRead) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("reader_bookmark_button"),
                ) {
                    Icon(
                        imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.action_bookmark),
                        tint = if (article.isBookmarked) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { shareText(context, article.formatAmaCitation(), article.title) },
                    modifier = Modifier.testTag("reader_share_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.action_share),
                    )
                }
            },
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    EvidenceBadge(tier = article.tier)
                    article.impactFactor?.let { ImpactFactorBadge(it) }
                    if (article.isOpenAccess) OpenAccessBadge()
                    if (article.isHumanIndexed || article.isPreclinicalOnly) {
                        Surface(
                            color = if (article.isHumanIndexed) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = if (article.isHumanIndexed) "HUMAN [MH]" else "PRECLINICAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (article.isHumanIndexed) MaterialTheme.colorScheme.onTertiaryContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "PMID ${article.pmid}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = (24f * fontScale.coerceAtMost(1.2f)).sp,
                        lineHeight = (31f * fontScale.coerceAtMost(1.2f)).sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )

                if (article.isCorrespondence) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Identified from PubMed PublicationType as correspondence (Letter, Comment, Editorial, or Erratum).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = article.journalTitle.ifBlank { article.journalIso },
                            style = MaterialTheme.typography.titleSmall,
                            color = domainColor,
                        )
                        Text(
                            text = buildString {
                                if (article.pubDateDisplay.isNotBlank()) append(article.pubDateDisplay)
                                if (article.volumeIssuePages.isNotBlank()) append("  •  ${article.volumeIssuePages}")
                                if (article.doi.isNotBlank()) append("  •  doi:${article.doi}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (article.authorsFormatted.isNotBlank()) {
                            Text(
                                text = article.authorsFormatted,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "VERBATIM ABSTRACT (PUBMED)",
                    style = MaterialTheme.typography.labelSmall,
                    color = domainColor,
                )

                if (abstractSections.isEmpty() && article.abstractPlain.isNotBlank()) {
                    Text(
                        text = article.abstractPlain,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = bodySp,
                            lineHeight = lineHeightSp,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                } else if (abstractSections.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "No abstract is indexed in PubMed for this record. This is common for short Comments, Editorials, Letters (such as 2–3 page Lancet/NEJM viewpoints), and newly indexed ahead-of-print articles.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = onRefreshArticle,
                                modifier = Modifier.testTag("refresh_article_abstract_button"),
                            ) {
                                Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Refresh from PubMed")
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        abstractSections.forEach { section ->
                            if (section.label.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .fillMaxHeight()
                                            .background(
                                                domainColor.copy(alpha = 0.65f),
                                                RoundedCornerShape(2.dp),
                                            ),
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = section.label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = domainColor,
                                        )
                                        Text(
                                            text = section.text,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = bodySp,
                                                lineHeight = lineHeightSp,
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = section.text,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = bodySp,
                                        lineHeight = lineHeightSp,
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }

                if (meshTerms.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "MESH KEYWORDS (TAP TO SEARCH OFFLINE)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            meshTerms.forEach { term ->
                                AssistChip(
                                    onClick = { onTapMeshTerm(term) },
                                    label = { Text(term, style = MaterialTheme.typography.labelMedium) },
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CLINICAL / CPD NOTE (STORED OFFLINE)",
                        style = MaterialTheme.typography.labelSmall,
                        color = domainColor,
                    )
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        placeholder = {
                            Text("Key takeaway, practice impact, NNT, or journal club question…")
                        },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reader_note_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(
                            onClick = { onSaveNote(noteDraft) },
                            enabled = noteDraft.trim() != article.userNote.trim(),
                            modifier = Modifier.testTag("save_note_button"),
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Save Note")
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "CITATION & FULL TEXT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { copyToClipboard(context, "AMA Citation", article.formatAmaCitation()) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_citation_button"),
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Copy AMA")
                        }
                        OutlinedButton(
                            onClick = { copyToClipboard(context, "PMID", article.pmid) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_pmid_button"),
                        ) {
                            Text("PMID ${article.pmid}")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { openUrl(context, article.pubMedUrl) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_pubmed_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("PubMed")
                        }

                        if (article.isOpenAccess) {
                            OutlinedButton(
                                onClick = { openUrl(context, article.pmcUrl) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_pmc_button"),
                            ) {
                                Text("Full Text (PMC)")
                            }
                        } else if (article.doiUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = { openUrl(context, article.doiUrl) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("open_doi_button"),
                            ) {
                                Text("Open DOI")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
}

private fun shareText(context: Context, text: String, subject: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share citation"))
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
        Toast.makeText(context, "No browser available to open link", Toast.LENGTH_SHORT).show()
    }
}
