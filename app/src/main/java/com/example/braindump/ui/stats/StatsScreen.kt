package com.example.braindump.ui.stats

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.dump.tagColor
import com.example.braindump.ui.theme.*

@Composable
fun StatsScreen(
    onNavigateBack:     () -> Unit,
    onNavigateToPaywall: () -> Unit = {},
    viewModel: StatsViewModel = hiltViewModel()
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val isPro by viewModel.isPro.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().background(Background)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
            }
            Text(
                "estatísticas", color = TextPrimary, fontSize = 18.sp,
                fontWeight = FontWeight.Medium, fontFamily = DmSans,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        HorizontalDivider(color = Border, thickness = 1.dp)

        LazyColumn(
            modifier            = Modifier.fillMaxSize(),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ── Streak card (free) ────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface, RoundedCornerShape(14.dp))
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🔥", fontSize = 28.sp)
                        Column {
                            Text(
                                "${stats.currentStreak}",
                                color = Accent,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = DmSans
                            )
                            Text(
                                "dia${if (stats.currentStreak != 1) "s" else ""} seguidos",
                                color = TextTertiary,
                                fontSize = 12.sp,
                                fontFamily = DmSans
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("hoje", color = Accent, fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold, fontFamily = DmSans)
                        Text("${stats.todayNotes} nota${if (stats.todayNotes != 1) "s" else ""}",
                            color = TextTertiary, fontSize = 12.sp, fontFamily = DmSans)
                    }
                }
            }

            // ── Cards de métricas ─────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("notas", stats.totalNotes.toString(), Modifier.weight(1f))
                    StatCard("áudios", stats.audioNotes.toString(), Modifier.weight(1f))
                    StatCard("transcritas", stats.transcribed.toString(), Modifier.weight(1f))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("pastas", stats.folders.toString(), Modifier.weight(1f))
                    StatCard("fixadas", stats.pinned.toString(), Modifier.weight(1f))
                    StatCard(
                        "palavras/nota",
                        if (stats.avgWords > 0) "~${stats.avgWords.toInt()}" else "0",
                        Modifier.weight(1f)
                    )
                }
            }

            // ── Últimos 7 dias ────────────────────────────────────────────────
            item {
                SectionLabel("últimos 7 dias")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val maxVal = (stats.weeklyActivity.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    stats.weeklyActivity.forEach { (day, count) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(day, color = TextTertiary, fontSize = 11.sp,
                                fontFamily = DmSans, modifier = Modifier.width(32.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(count.toFloat() / maxVal)
                                        .clip(CircleShape)
                                        .background(Accent)
                                )
                            }
                            Text(count.toString(), color = TextSecondary,
                                fontSize = 11.sp, fontFamily = DmSans,
                                modifier = Modifier.width(20.dp))
                        }
                    }
                }
            }

            // ── Atividade mensal — Pro ────────────────────────────────────────
            item {
                SectionLabel("atividade mensal")
                if (!isPro) {
                    // Paywall teaser
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(14.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Lock, null, tint = Accent, modifier = Modifier.size(24.dp))
                            Text("recurso Pro", color = Accent, fontSize = 13.sp, fontFamily = DmSans,
                                fontWeight = FontWeight.Medium)
                            Text("veja sua evolução mês a mês",
                                color = TextTertiary, fontSize = 12.sp, fontFamily = DmSans)
                            TextButton(onClick = onNavigateToPaywall) {
                                Text("assinar US\$ 1/mês", color = Accent, fontFamily = DmSans)
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val maxMonth = (stats.monthlyActivity.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                        stats.monthlyActivity.forEach { (month, count) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(month, color = TextTertiary, fontSize = 11.sp,
                                    fontFamily = DmSans, modifier = Modifier.width(36.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(count.toFloat() / maxMonth)
                                            .clip(CircleShape)
                                            .background(Accent.copy(alpha = 0.8f))
                                    )
                                }
                                Text(count.toString(), color = TextSecondary,
                                    fontSize = 11.sp, fontFamily = DmSans,
                                    modifier = Modifier.width(20.dp))
                            }
                        }

                        if (stats.longestNote > 0) {
                            HorizontalDivider(color = Border, thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("nota mais longa", color = TextTertiary,
                                    fontSize = 12.sp, fontFamily = DmSans)
                                Text("${stats.longestNote} palavras", color = TextSecondary,
                                    fontSize = 12.sp, fontFamily = DmSans)
                            }
                        }
                    }
                }
            }

            // ── Tags mais usadas ──────────────────────────────────────────────
            if (stats.topTags.isNotEmpty()) {
                item {
                    SectionLabel("tags mais usadas")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val maxTag = (stats.topTags.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                        stats.topTags.take(6).forEach { (tag, count) ->
                            val color = tagColor(tag)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(tag, color = color, fontSize = 12.sp,
                                    fontFamily = DmSans,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(color.copy(alpha = 0.12f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .width(70.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(count.toFloat() / maxTag)
                                            .clip(CircleShape)
                                            .background(color.copy(alpha = 0.7f))
                                    )
                                }
                                Text(count.toString(), color = TextSecondary,
                                    fontSize = 11.sp, fontFamily = DmSans,
                                    modifier = Modifier.width(20.dp))
                            }
                        }
                    }
                }
            }

            // ── Notas por pasta ───────────────────────────────────────────────
            if (stats.notesByFolder.isNotEmpty()) {
                item {
                    SectionLabel("por pasta")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val maxF = (stats.notesByFolder.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                        stats.notesByFolder.forEach { (name, count) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(name, color = TextSecondary, fontSize = 12.sp,
                                    fontFamily = DmSans, modifier = Modifier.width(80.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(count.toFloat() / maxF)
                                            .clip(CircleShape)
                                            .background(Accent.copy(alpha = 0.5f))
                                    )
                                }
                                Text(count.toString(), color = TextSecondary,
                                    fontSize = 11.sp, fontFamily = DmSans,
                                    modifier = Modifier.width(20.dp))
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Surface, RoundedCornerShape(12.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Accent, fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold, fontFamily = DmSans)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans,
        modifier = Modifier.padding(bottom = 6.dp))
}
