package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.domain.GameDifficulty
import com.example.domain.MansionCatalog
import com.example.domain.PuzzleMechanism
import com.example.ui.ManorViewModel
import com.example.ui.components.AstralConstellationPuzzle
import com.example.ui.components.CandlelightSceneViewport
import com.example.ui.components.CipherTumblerPuzzle
import com.example.ui.components.GalvanicConduitPuzzle
import com.example.ui.components.SequenceOrderPuzzle
import com.example.ui.components.TomeChronologyPuzzle
import com.example.ui.theme.CandlelightGold
import com.example.ui.theme.CryptSlate
import com.example.ui.theme.EctoplasmTeal
import com.example.ui.theme.IronBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PaleAmber
import com.example.ui.theme.ShadowManor
import com.example.ui.theme.VelvetPlum
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChapterPlayScreen(
    chapterId: Int,
    difficulty: GameDifficulty,
    soundEnabled: Boolean,
    viewModel: ManorViewModel,
    onBackToMap: () -> Unit,
    onAdvanceToChapter: (Int) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val chapter = remember(chapterId) { MansionCatalog.getChapter(chapterId) }

    var currentStage by remember(chapterId) { mutableIntStateOf(1) }
    var elapsedSeconds by remember(chapterId) { mutableLongStateOf(0L) }
    var hintsUsedThisRun by remember(chapterId) { mutableIntStateOf(0) }
    var revealedHintsInStage by remember(chapterId, currentStage) { mutableIntStateOf(0) }

    var showLoreDialog by remember(chapterId) { mutableStateOf(false) }
    var showHintDialog by remember { mutableStateOf(false) }
    var victoryStars by remember { mutableStateOf<Int?>(null) }
    var cloudMessage by remember { mutableStateOf<String?>(null) }

    // Restore Room checkpoint if player previously left mid-wing
    LaunchedEffect(chapterId, difficulty) {
        val checkpoint = viewModel.loadCheckpoint(chapterId, difficulty)
        if (checkpoint != null) {
            currentStage = checkpoint.currentStage.coerceIn(1, 2)
            elapsedSeconds = checkpoint.elapsedSeconds
            hintsUsedThisRun = checkpoint.hintsUsedThisRun
        }
    }

    // Save Room checkpoint on Back navigation
    val handleExit: () -> Unit = {
        if (victoryStars == null) {
            viewModel.saveCheckpoint(chapterId, difficulty, currentStage, elapsedSeconds, hintsUsedThisRun)
        }
        viewModel.soundEngine.stopAmbientDrone()
        onBackToMap()
    }
    BackHandler(onBack = handleExit)

    // Lifecycle-aware ambient drone
    DisposableEffect(lifecycleOwner, soundEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> if (soundEnabled) viewModel.soundEngine.startAmbientDrone()
                Lifecycle.Event.ON_PAUSE -> viewModel.soundEngine.stopAmbientDrone()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (soundEnabled) viewModel.soundEngine.startAmbientDrone()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.soundEngine.stopAmbientDrone()
        }
    }

    // Live speedrun timer
    LaunchedEffect(chapterId, victoryStars) {
        while (victoryStars == null) {
            delay(1000L)
            elapsedSeconds += 1L
            if (elapsedSeconds % 10L == 0L) {
                viewModel.saveCheckpoint(chapterId, difficulty, currentStage, elapsedSeconds, hintsUsedThisRun)
            }
        }
    }

    val activeSpec = if (currentStage == 1) chapter.stage1 else chapter.stage2
    val remainingHints = (difficulty.maxHintsPerChapter - hintsUsedThisRun).coerceAtLeast(0)

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD bar
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = handleExit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chapter_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Manor Map",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${difficulty.displayName} • Seal $currentStage of 2",
                            style = MaterialTheme.typography.labelSmall,
                            color = PaleAmber
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = VelvetPlum,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, IronBorder)
                    ) {
                        Text(
                            text = formatDuration(elapsedSeconds),
                            style = MaterialTheme.typography.labelLarge,
                            color = EctoplasmTeal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val next = !soundEnabled
                            viewModel.setSoundEnabled(next)
                            if (next) viewModel.soundEngine.startAmbientDrone()
                            else viewModel.soundEngine.stopAmbientDrone()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Toggle atmospheric sound",
                            tint = PaleAmber
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dynamic Candlelight Interactive Viewport
            CandlelightSceneViewport(
                sceneDrawable = chapter.sceneDrawable,
                sceneDescription = chapter.title,
                hiddenClues = activeSpec.hiddenClues,
                difficulty = difficulty,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .height(236.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action strip: Story Lore & 3-tier Hint Drawer
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showLoreDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_lore_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoStories,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Backstory", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { showHintDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_hint_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = CandlelightGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (difficulty == GameDifficulty.STORYTELLER) "Hints (∞)" else "Hints ($remainingHints)",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Active Puzzle Card
            Card(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ShadowManor),
                border = BorderStroke(1.dp, IronBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = activeSpec.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PaleAmber
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeSpec.prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val onStageSolved: () -> Unit = {
                        triggerHapticPulse(context, strong = false)
                        if (currentStage == 1) {
                            viewModel.soundEngine.playSuccessChime()
                            currentStage = 2
                            revealedHintsInStage = 0
                            viewModel.saveCheckpoint(chapterId, difficulty, 2, elapsedSeconds, hintsUsedThisRun)
                        } else {
                            viewModel.soundEngine.playDoorUnbolt()
                            scope.launch {
                                val res = viewModel.completeChapter(
                                    chapterId = chapterId,
                                    difficulty = difficulty,
                                    elapsedSeconds = elapsedSeconds,
                                    hintsUsed = hintsUsedThisRun
                                )
                                res.fold(
                                    onSuccess = { saved ->
                                        victoryStars = saved.stars
                                        cloudMessage = "Saved to Room & synced to global leaderboard!"
                                    },
                                    onFailure = {
                                        val fallbackStars = when {
                                            elapsedSeconds <= difficulty.threeStarMaxSeconds -> 3
                                            elapsedSeconds <= difficulty.twoStarMaxSeconds -> 2
                                            else -> 1
                                        }
                                        victoryStars = fallbackStars
                                        cloudMessage = "Saved locally in Room; cloud leaderboard will sync when online."
                                    }
                                )
                            }
                        }
                    }

                    val onWrongAttempt: () -> Unit = {
                        viewModel.soundEngine.playWrongGuessThud()
                        triggerHapticPulse(context, strong = true)
                    }

                    val onInteract: () -> Unit = {
                        viewModel.soundEngine.playLockClick()
                    }

                    when (activeSpec.mechanism) {
                        PuzzleMechanism.CLOCK_AND_CIPHER -> {
                            val code = when (chapterId) {
                                1 -> listOf(4, 9, 2, 7)
                                2 -> listOf(3, 6, 8, 1)
                                3 -> listOf(7, 0, 5, 9)
                                else -> listOf(5, 1, 8, 4)
                            }
                            CipherTumblerPuzzle(
                                expectedCode = code,
                                onInteract = onInteract,
                                onSolved = onStageSolved,
                                onWrongAttempt = onWrongAttempt
                            )
                        }
                        PuzzleMechanism.CHALICE_ORDER -> {
                            val expected = if (chapterId == 1) {
                                listOf("MIDNIGHT", "PALLAS", "NEVERMORE")
                            } else {
                                listOf("ASH", "ROSE", "FANG", "ECLIPSE")
                            }
                            val shuffled = if (chapterId == 1) {
                                listOf("NEVERMORE", "MIDNIGHT", "PALLAS")
                            } else {
                                listOf("FANG", "ASH", "ECLIPSE", "ROSE")
                            }
                            SequenceOrderPuzzle(
                                expectedOrder = expected,
                                shuffledOptions = shuffled,
                                onInteract = onInteract,
                                onSolved = onStageSolved,
                                onWrongAttempt = onWrongAttempt
                            )
                        }
                        PuzzleMechanism.CONDUIT_CIRCUIT -> {
                            GalvanicConduitPuzzle(
                                seedVariant = chapterId,
                                onInteract = onInteract,
                                onSolved = onStageSolved,
                                onWrongAttempt = onWrongAttempt
                            )
                        }
                        PuzzleMechanism.TOME_SORTER -> {
                            TomeChronologyPuzzle(
                                onInteract = onInteract,
                                onSolved = onStageSolved,
                                onWrongAttempt = onWrongAttempt
                            )
                        }
                        PuzzleMechanism.ASTRAL_CONSTELLATION -> {
                            AstralConstellationPuzzle(
                                onInteract = onInteract,
                                onSolved = onStageSolved,
                                onWrongAttempt = onWrongAttempt
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLoreDialog) {
        AlertDialog(
            onDismissRequest = { showLoreDialog = false },
            containerColor = ShadowManor,
            title = {
                Column {
                    Text(chapter.characterName, style = MaterialTheme.typography.headlineMedium, color = PaleAmber)
                    Text(chapter.literaryInspiration, style = MaterialTheme.typography.labelSmall, color = EctoplasmTeal)
                }
            },
            text = {
                Text(chapter.characterBackstory, style = MaterialTheme.typography.bodyLarge)
            },
            confirmButton = {
                TextButton(onClick = { showLoreDialog = false }) {
                    Text("Close Journal")
                }
            }
        )
    }

    if (showHintDialog) {
        AlertDialog(
            onDismissRequest = { showHintDialog = false },
            containerColor = ShadowManor,
            title = {
                Text("Whispers in the Dark", style = MaterialTheme.typography.headlineMedium, color = PaleAmber)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (revealedHintsInStage == 0) {
                        Text(
                            text = "Three tiers of clues are bound to this seal. Using a hint adds +${difficulty.hintPenaltySeconds}s toward star rank.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    for (i in 0 until revealedHintsInStage) {
                        Surface(
                            color = CryptSlate,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, IronBorder)
                        ) {
                            Text(
                                text = activeSpec.hints[i],
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (revealedHintsInStage < activeSpec.hints.size) {
                        val canUnlock = difficulty == GameDifficulty.STORYTELLER || remainingHints > 0
                        Button(
                            onClick = {
                                if (canUnlock) {
                                    viewModel.soundEngine.playWhisperHint()
                                    revealedHintsInStage += 1
                                    hintsUsedThisRun += 1
                                }
                            },
                            enabled = canUnlock,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reveal_hint_button")
                        ) {
                            Text(
                                if (canUnlock) "Reveal Clue Tier ${revealedHintsInStage + 1} of 3"
                                else "No Hints Remaining on ${difficulty.displayName}"
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHintDialog = false }) {
                    Text("Return to Puzzle")
                }
            }
        )
    }

    if (victoryStars != null) {
        val stars = victoryStars!!
        val nextId = chapterId + 1
        val hasNext = nextId <= MansionCatalog.chapters.size
        AlertDialog(
            onDismissRequest = {},
            containerColor = ShadowManor,
            title = {
                Text(
                    text = if (hasNext) "Wing Escaped!" else "Manor Escaped!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PaleAmber
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (i <= stars) CandlelightGold else IronBorder,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Completion Time: ${formatDuration(elapsedSeconds)} • Hints Used: $hintsUsedThisRun",
                        style = MaterialTheme.typography.labelLarge,
                        color = EctoplasmTeal
                    )
                    if (cloudMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = cloudMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                if (hasNext) {
                    Button(
                        onClick = {
                            victoryStars = null
                            onAdvanceToChapter(nextId)
                        }
                    ) {
                        Text("Enter Wing $nextId")
                    }
                } else {
                    Button(
                        onClick = {
                            victoryStars = null
                            onBackToMap()
                        }
                    ) {
                        Text("Return to Manor")
                    }
                }
            },
            dismissButton = {
                if (hasNext) {
                    TextButton(
                        onClick = {
                            victoryStars = null
                            onBackToMap()
                        }
                    ) {
                        Text("Manor Map")
                    }
                }
            }
        )
    }
}

private fun triggerHapticPulse(context: Context, strong: Boolean) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val duration = if (strong) 90L else 35L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration)
        }
    } catch (_: Exception) {
    }
}
