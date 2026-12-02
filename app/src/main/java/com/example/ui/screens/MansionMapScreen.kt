package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChapterProgressEntity
import com.example.domain.GameDifficulty
import com.example.domain.MansionCatalog
import com.example.domain.MansionChapter
import com.example.ui.ManorHubState
import com.example.ui.SyncStatus
import com.example.ui.theme.CandlelightGold
import com.example.ui.theme.CryptSlate
import com.example.ui.theme.EctoplasmTeal
import com.example.ui.theme.IronBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PaleAmber
import com.example.ui.theme.ShadowManor
import com.example.ui.theme.VelvetPlum

@Composable
fun MansionMapScreen(
    hubState: ManorHubState,
    syncStatus: SyncStatus,
    playerName: String,
    onSelectDifficulty: (GameDifficulty) -> Unit,
    onSyncNow: () -> Unit,
    onOpenChapter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val progressByChapter = hubState.progressList.associateBy { it.chapterId }
    val completedCount = hubState.progressList.count { it.completed }
    val starsEarned = hubState.progressList.sumOf { it.stars }
    val maxStars = MansionCatalog.chapters.size * 3

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Card(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ShadowManor),
                border = BorderStroke(1.dp, IronBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_manor_hero),
                        contentDescription = "Blackwood Manor estate at midnight",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.25f),
                                        ObsidianVoid.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, IronBorder)
                        ) {
                            Text(
                                text = "Investigator: ${playerName.take(22)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PaleAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.82f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, IronBorder)
                        ) {
                            IconButton(
                                onClick = onSyncNow,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sync_cloud_button")
                            ) {
                                if (syncStatus.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = PaleAmber
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (hubState.lastSyncedEpochMs > 0L) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                                        contentDescription = "Sync progress with cloud",
                                        tint = EctoplasmTeal
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "BLACKWOOD MANOR",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$completedCount / ${MansionCatalog.chapters.size} Wings Escaped  •  $starsEarned / $maxStars Stars",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaleAmber
                        )
                    }
                }
            }
        }

        if (syncStatus.message != null) {
            item {
                Surface(
                    color = if (syncStatus.isError) MaterialTheme.colorScheme.tertiaryContainer else VelvetPlum,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, IronBorder),
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = syncStatus.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "DIFFICULTY SETTING",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GameDifficulty.entries.forEach { diff ->
                        val selected = diff == hubState.difficulty
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDifficulty(diff) },
                            label = {
                                Text(
                                    text = diff.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CryptSlate,
                                selectedLabelColor = PaleAmber
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("difficulty_chip_${diff.name}")
                        )
                    }
                }
                Text(
                    text = hubState.difficulty.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        items(MansionCatalog.chapters, key = { it.id }) { chapter ->
            val prog = progressByChapter[chapter.id]
            val unlocked = prog?.unlocked ?: (chapter.id == 1)
            ChapterWingCard(
                chapter = chapter,
                progress = prog,
                unlocked = unlocked,
                onClick = { if (unlocked) onOpenChapter(chapter.id) }
            )
        }
    }
}

@Composable
private fun ChapterWingCard(
    chapter: MansionChapter,
    progress: ChapterProgressEntity?,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    val completed = progress?.completed == true
    val stars = progress?.stars ?: 0

    Card(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("chapter_card_${chapter.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) ShadowManor else ObsidianVoid.copy(alpha = 0.85f)
        ),
        border = BorderStroke(
            width = if (completed) 1.5.dp else 1.dp,
            color = when {
                completed -> CandlelightGold.copy(alpha = 0.65f)
                unlocked -> IronBorder
                else -> IronBorder.copy(alpha = 0.4f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = chapter.sceneDrawable),
                    contentDescription = chapter.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = if (unlocked) 0.92f else 0.25f
                )
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianVoid.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked wing",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.subtitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) PaleAmber else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = chapter.literaryInspiration,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        for (s in 1..3) {
                            Icon(
                                imageVector = if (s <= stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = null,
                                tint = if (s <= stars) CandlelightGold else IronBorder,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (completed && (progress?.bestTimeSeconds ?: 0L) > 0L) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatDuration(progress!!.bestTimeSeconds),
                                style = MaterialTheme.typography.labelSmall,
                                color = EctoplasmTeal
                            )
                        }
                    }

                    if (unlocked) {
                        Button(
                            onClick = onClick,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (completed) "Replay" else "Enter",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

fun formatDuration(totalSeconds: Long): String {
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return "%02d:%02d".format(mins, secs)
}
