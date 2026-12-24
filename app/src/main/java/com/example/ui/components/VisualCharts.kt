package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ArticleEntity
import com.example.data.model.EvidenceTier
import com.example.ui.theme.LocalEditorialColors

@Composable
fun DomainProgressRingChip(
    code: String,
    label: String,
    accent: Color,
    totalCount: Int,
    readCount: Int,
    isSelected: Boolean,
    isCore: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = if (totalCount > 0) (readCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f
    val unreadCount = (totalCount - readCount).coerceAtLeast(0)
    val trackColor = accent.copy(alpha = 0.2f)
    val bgColor = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
    val borderColor = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = modifier
            .width(86.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("domain_ring_${code.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                Canvas(modifier = Modifier.size(40.dp)) {
                    val stroke = 3.5.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    if (progress > 0f) {
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                }
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = when {
                    totalCount == 0 -> if (isCore) "CORE" else "SPEC"
                    unreadCount == 0 -> "ALL READ"
                    else -> "$unreadCount new"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (unreadCount > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun EvidenceMixBar(
    articles: List<ArticleEntity>,
    modifier: Modifier = Modifier,
) {
    if (articles.isEmpty()) return
    val editorial = LocalEditorialColors.current

    val counts = mapOf(
        EvidenceTier.GUIDELINE to articles.count { it.tier == EvidenceTier.GUIDELINE },
        EvidenceTier.META_ANALYSIS to articles.count { it.tier == EvidenceTier.META_ANALYSIS },
        EvidenceTier.SYSTEMATIC_REVIEW to articles.count { it.tier == EvidenceTier.SYSTEMATIC_REVIEW },
        EvidenceTier.PHASE_III to articles.count { it.tier == EvidenceTier.PHASE_III || it.tier == EvidenceTier.RCT },
        EvidenceTier.PHASE_II to articles.count { it.tier == EvidenceTier.PHASE_II || it.tier == EvidenceTier.PHASE_I },
        EvidenceTier.REVIEW to articles.count { it.tier == EvidenceTier.REVIEW },
        EvidenceTier.STUDY to articles.count { it.tier == EvidenceTier.STUDY },
        EvidenceTier.CORRESPONDENCE to articles.count { it.tier == EvidenceTier.CORRESPONDENCE },
    )

    val segments = listOf(
        Triple("Guide", counts[EvidenceTier.GUIDELINE] ?: 0, editorial.guidelineInk),
        Triple("Meta", counts[EvidenceTier.META_ANALYSIS] ?: 0, editorial.metaAnalysisInk),
        Triple("SysRev", counts[EvidenceTier.SYSTEMATIC_REVIEW] ?: 0, editorial.sysReviewInk),
        Triple("PhIII/RCT", counts[EvidenceTier.PHASE_III] ?: 0, editorial.rctInk),
        Triple("PhI–II", counts[EvidenceTier.PHASE_II] ?: 0, editorial.phase12Ink),
        Triple("Review", counts[EvidenceTier.REVIEW] ?: 0, editorial.reviewInk),
        Triple("Study", counts[EvidenceTier.STUDY] ?: 0, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        Triple("Corresp.", counts[EvidenceTier.CORRESPONDENCE] ?: 0, MaterialTheme.colorScheme.outline),
    ).filter { it.second > 0 }

    val total = articles.size.toFloat()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "EVIDENCE MIX",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${articles.size} shown",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
            ) {
                var x = 0f
                val gap = 2.dp.toPx()
                segments.forEachIndexed { idx, seg ->
                    val fraction = seg.second / total
                    val segWidth = (size.width * fraction) - (if (idx < segments.lastIndex) gap else 0f)
                    if (segWidth > 0f) {
                        drawRoundRect(
                            color = seg.third,
                            topLeft = Offset(x, 0f),
                            size = Size(segWidth, size.height),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                        x += segWidth + gap
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                segments.take(5).forEach { seg ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Canvas(modifier = Modifier.size(7.dp)) {
                            drawCircle(color = seg.third)
                        }
                        Text(
                            text = "${seg.second} ${seg.first}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ImpactFactorBadge(
    impactFactor: Float,
    modifier: Modifier = Modifier,
) {
    val editorial = LocalEditorialColors.current
    val (bg, ink) = when {
        impactFactor >= 40f -> editorial.ifCrownBg to editorial.ifCrownInk
        impactFactor >= 20f -> editorial.rctBg to editorial.rctInk
        impactFactor >= 10f -> editorial.reviewBg to editorial.reviewInk
        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val text = if (impactFactor >= 100f) "IF ${impactFactor.toInt()}" else String.format("IF %.1f", impactFactor)

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ink,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}
