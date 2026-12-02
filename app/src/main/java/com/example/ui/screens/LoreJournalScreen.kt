package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.local.ChapterProgressEntity
import com.example.domain.MansionCatalog
import com.example.ui.theme.CandlelightGold
import com.example.ui.theme.EctoplasmTeal
import com.example.ui.theme.IronBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PaleAmber
import com.example.ui.theme.ShadowManor
import com.example.ui.theme.VelvetPlum

@Composable
fun LoreJournalScreen(
    allProgress: List<ChapterProgressEntity>,
    modifier: Modifier = Modifier
) {
    val unlockedChapterIds = allProgress.filter { it.unlocked }.map { it.chapterId }.toSet() + 1

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoStories,
                    contentDescription = null,
                    tint = CandlelightGold,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "BLACKWOOD GRIMOIRE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Haunting character backstories & literary horror inspirations",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(MansionCatalog.chapters, key = { it.id }) { chapter ->
            val unlocked = chapter.id in unlockedChapterIds
            Card(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ShadowManor),
                border = BorderStroke(1.dp, IronBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = chapter.sceneDrawable),
                            contentDescription = chapter.title,
                            contentScale = ContentScale.Crop,
                            alpha = if (unlocked) 0.9f else 0.2f,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = PaleAmber
                            )
                            Text(
                                text = chapter.characterName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = chapter.literaryInspiration,
                                style = MaterialTheme.typography.labelSmall,
                                color = EctoplasmTeal
                            )
                        }
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Sealed chapter lore",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = VelvetPlum.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, IronBorder.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = if (unlocked) {
                                chapter.characterBackstory
                            } else {
                                "Escape Wing ${chapter.id - 1} to unseal ${chapter.characterName}'s dossier."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
