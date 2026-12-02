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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.remote.LeaderboardEntry
import com.example.domain.GameDifficulty
import com.example.ui.UiState
import com.example.ui.theme.CandlelightGold
import com.example.ui.theme.CryptSlate
import com.example.ui.theme.EctoplasmTeal
import com.example.ui.theme.IronBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PaleAmber
import com.example.ui.theme.ShadowManor
import com.example.ui.theme.VelvetPlum

@Composable
fun LeaderboardScreen(
    state: UiState<List<LeaderboardEntry>>,
    selectedDifficulty: GameDifficulty,
    currentUserId: String,
    modifier: Modifier = Modifier
) {
    var boardDifficulty by remember(selectedDifficulty) { mutableStateOf(selectedDifficulty) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = CandlelightGold,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "GLOBAL RANKINGS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Fastest escaped investigators worldwide",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameDifficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = boardDifficulty == diff,
                        onClick = { boardDifficulty = diff },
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
                            .testTag("leaderboard_filter_${diff.name}")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (state) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CandlelightGold)
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            is UiState.Success -> {
                val ranked = remember(state.data, boardDifficulty) {
                    state.data
                        .filter { it.difficulty == boardDifficulty.name }
                        .sortedWith(
                            compareByDescending<LeaderboardEntry> { it.chaptersCompleted }
                                .thenBy { it.totalTimeSeconds }
                                .thenBy { it.hintsUsed }
                        )
                }

                if (ranked.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.HourglassEmpty,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No ${boardDifficulty.displayName} escapes recorded yet.",
                                style = MaterialTheme.typography.titleMedium,
                                color = PaleAmber,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Complete any wing on ${boardDifficulty.displayName} difficulty to claim #1 on the global board.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(ranked, key = { _, item -> item.id.ifBlank { item.userId } }) { index, entry ->
                            val isSelf = entry.userId == currentUserId
                            LeaderboardRow(rank = index + 1, entry = entry, isSelf = isSelf)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    entry: LeaderboardEntry,
    isSelf: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelf) CryptSlate else ShadowManor
        ),
        border = BorderStroke(
            width = if (isSelf) 1.5.dp else 1.dp,
            color = if (isSelf) CandlelightGold else IronBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = when (rank) {
                    1 -> CandlelightGold
                    2 -> PaleAmber.copy(alpha = 0.78f)
                    3 -> EctoplasmTeal.copy(alpha = 0.8f)
                    else -> VelvetPlum
                },
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (rank <= 3) ObsidianVoid else PaleAmber
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSelf) "${entry.playerName} (You)" else entry.playerName,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSelf) PaleAmber else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.chaptersCompleted}/5 Wings • ${entry.hintsUsed} Hints",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                color = ObsidianVoid.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, IronBorder)
            ) {
                Text(
                    text = formatDuration(entry.totalTimeSeconds),
                    style = MaterialTheme.typography.labelLarge,
                    color = EctoplasmTeal,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
