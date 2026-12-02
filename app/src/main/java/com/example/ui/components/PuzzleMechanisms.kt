package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CandlelightGold
import com.example.ui.theme.CryptSlate
import com.example.ui.theme.EctoplasmTeal
import com.example.ui.theme.IronBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PaleAmber
import com.example.ui.theme.VelvetPlum

@Composable
fun CipherTumblerPuzzle(
    expectedCode: List<Int>,
    onInteract: () -> Unit,
    onSolved: () -> Unit,
    onWrongAttempt: () -> Unit
) {
    val digits = remember(expectedCode) {
        mutableStateListOf<Int>().apply { repeat(expectedCode.size) { add(0) } }
    }
    var feedback by remember(expectedCode) { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            digits.forEachIndexed { index, value ->
                Surface(
                    color = VelvetPlum,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                onInteract()
                                digits[index] = (value + 1) % 10
                                feedback = null
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tumbler_up_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowUp,
                                contentDescription = "Increase tumbler ${index + 1}",
                                tint = PaleAmber
                            )
                        }
                        Text(
                            text = value.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = PaleAmber
                        )
                        IconButton(
                            onClick = {
                                onInteract()
                                digits[index] = (value + 9) % 10
                                feedback = null
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tumbler_down_$index")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Decrease tumbler ${index + 1}",
                                tint = PaleAmber
                            )
                        }
                    }
                }
            }
        }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feedback!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = {
                if (digits.toList() == expectedCode) {
                    onSolved()
                } else {
                    feedback = "The brass tumblers grind shut—check the illuminated clues."
                    onWrongAttempt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("puzzle_submit_button")
        ) {
            Icon(imageVector = Icons.Filled.LockOpen, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Unbolt Brass Seal", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SequenceOrderPuzzle(
    expectedOrder: List<String>,
    shuffledOptions: List<String>,
    onInteract: () -> Unit,
    onSolved: () -> Unit,
    onWrongAttempt: () -> Unit
) {
    val selected = remember(expectedOrder) { mutableStateListOf<String>() }
    var feedback by remember(expectedOrder) { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = ObsidianVoid.copy(alpha = 0.7f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, IronBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (selected.isEmpty()) {
                    "Selected Sequence: (Tap sigils below in order)"
                } else {
                    "Chain: " + selected.joinToString(" -> ")
                },
                style = MaterialTheme.typography.labelMedium,
                color = PaleAmber,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            shuffledOptions.forEach { token ->
                val isPicked = token in selected
                Surface(
                    color = if (isPicked) CryptSlate else VelvetPlum,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (isPicked) CandlelightGold else IronBorder
                    ),
                    modifier = Modifier
                        .clickable(enabled = !isPicked) {
                            onInteract()
                            selected.add(token)
                            feedback = null
                        }
                        .testTag("sequence_option_$token")
                ) {
                    Text(
                        text = if (isPicked) "${selected.indexOf(token) + 1}. $token" else token,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isPicked) PaleAmber else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }
        }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feedback!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onInteract()
                    selected.clear()
                    feedback = null
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("puzzle_reset_button")
            ) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset")
            }
            Button(
                onClick = {
                    if (selected.toList() == expectedOrder) {
                        onSolved()
                    } else {
                        feedback = "The seal rejects that order. Inspect the lantern clues again."
                        selected.clear()
                        onWrongAttempt()
                    }
                },
                enabled = selected.size == expectedOrder.size,
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .testTag("puzzle_submit_button")
            ) {
                Icon(imageVector = Icons.Filled.LockOpen, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Invoke Seal")
            }
        }
    }
}

private enum class PipeKind(val basePorts: Set<Int>) {
    // Directions: 0=North, 1=East, 2=South, 3=West
    STRAIGHT(setOf(1, 3)),
    CORNER(setOf(1, 2)),
    TEE(setOf(0, 1, 2))
}

private data class PipeCell(val kind: PipeKind, val rotation: Int) {
    fun ports(): Set<Int> = kind.basePorts.map { (it + rotation) % 4 }.toSet()
}

@Composable
fun GalvanicConduitPuzzle(
    seedVariant: Int,
    onInteract: () -> Unit,
    onSolved: () -> Unit,
    onWrongAttempt: () -> Unit
) {
    // 3x3 guaranteed solvable circuit from (0,0) East/South to (2,2)
    val initialCells = remember(seedVariant) {
        if (seedVariant % 2 == 0) {
            listOf(
                PipeCell(PipeKind.CORNER, 3), PipeCell(PipeKind.STRAIGHT, 1), PipeCell(PipeKind.CORNER, 2),
                PipeCell(PipeKind.CORNER, 0), PipeCell(PipeKind.TEE, 2), PipeCell(PipeKind.STRAIGHT, 0),
                PipeCell(PipeKind.STRAIGHT, 1), PipeCell(PipeKind.CORNER, 1), PipeCell(PipeKind.CORNER, 2)
            )
        } else {
            listOf(
                PipeCell(PipeKind.STRAIGHT, 1), PipeCell(PipeKind.CORNER, 2), PipeCell(PipeKind.CORNER, 1),
                PipeCell(PipeKind.CORNER, 1), PipeCell(PipeKind.CORNER, 3), PipeCell(PipeKind.STRAIGHT, 0),
                PipeCell(PipeKind.TEE, 0), PipeCell(PipeKind.STRAIGHT, 1), PipeCell(PipeKind.CORNER, 2)
            )
        }
    }
    val cells = remember(seedVariant) {
        mutableStateListOf<PipeCell>().apply { addAll(initialCells) }
    }
    var feedback by remember(seedVariant) { mutableStateOf<String?>(null) }

    // BFS from (0,0) through matching adjacent ports
    val energizedIndices = remember(cells.toList()) {
        val visited = mutableSetOf<Int>()
        val queue = ArrayDeque<Int>()
        if (cells[0].ports().contains(1) || cells[0].ports().contains(2) || cells[0].ports().contains(3)) {
            visited.add(0)
            queue.add(0)
        }
        val deltas = listOf(-3 to 0, 1 to 1, 3 to 2, -1 to 3) // index delta & dir
        while (queue.isNotEmpty()) {
            val idx = queue.removeFirst()
            val row = idx / 3
            val col = idx % 3
            val ports = cells[idx].ports()
            for ((_, dir) in deltas) {
                if (dir !in ports) continue
                val nr = row + when (dir) { 0 -> -1; 2 -> 1; else -> 0 }
                val nc = col + when (dir) { 1 -> 1; 3 -> -1; else -> 0 }
                if (nr in 0..2 && nc in 0..2) {
                    val nIdx = nr * 3 + nc
                    val opp = (dir + 2) % 4
                    if (nIdx !in visited && opp in cells[nIdx].ports()) {
                        visited.add(nIdx)
                        queue.add(nIdx)
                    }
                }
            }
        }
        visited
    }
    val isCircuitComplete = 8 in energizedIndices

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.width(246.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val cell = cells[idx]
                        val lit = idx in energizedIndices
                        Surface(
                            color = if (lit) CryptSlate else VelvetPlum,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.5.dp,
                                when {
                                    idx == 0 -> EctoplasmTeal
                                    idx == 8 && lit -> PaleAmber
                                    lit -> CandlelightGold
                                    else -> IronBorder
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable {
                                    onInteract()
                                    cells[idx] = cell.copy(rotation = (cell.rotation + 1) % 4)
                                    feedback = null
                                }
                                .testTag("conduit_tile_$idx")
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    val pipeColor = if (lit) PaleAmber else Color(0xFF776885)
                                    val strokeW = 9.dp.toPx()
                                    for (dir in cell.ports()) {
                                        val end = when (dir) {
                                            0 -> Offset(center.x, 0f)
                                            1 -> Offset(size.width, center.y)
                                            2 -> Offset(center.x, size.height)
                                            else -> Offset(0f, center.y)
                                        }
                                        drawLine(
                                            color = pipeColor,
                                            start = center,
                                            end = end,
                                            strokeWidth = strokeW,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    drawCircle(
                                        color = if (lit) CandlelightGold else IronBorder,
                                        radius = 6.dp.toPx(),
                                        center = center
                                    )
                                }
                                if (idx == 0 || idx == 8) {
                                    Text(
                                        text = if (idx == 0) "IN" else "OUT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (idx == 0) EctoplasmTeal else PaleAmber,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feedback!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = {
                if (isCircuitComplete) {
                    onSolved()
                } else {
                    feedback = "Current has not reached [OUT]. Rotate tiles to bridge the copper path."
                    onWrongAttempt()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCircuitComplete) CandlelightGold else CryptSlate,
                contentColor = if (isCircuitComplete) ObsidianVoid else PaleAmber
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("puzzle_submit_button")
        ) {
            Icon(imageVector = Icons.Filled.Bolt, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isCircuitComplete) "Energize Lock!" else "Test Current")
        }
    }
}

data class TomeEntry(val year: Int, val title: String)

@Composable
fun TomeChronologyPuzzle(
    onInteract: () -> Unit,
    onSolved: () -> Unit,
    onWrongAttempt: () -> Unit
) {
    val initialOrder = remember {
        listOf(
            TomeEntry(1845, "The Raven Folio"),
            TomeEntry(1784, "Ash Manor Ledger"),
            TomeEntry(1897, "Crimson Bloodline"),
            TomeEntry(1818, "Galvanic Spark")
        )
    }
    val tomes = remember {
        mutableStateListOf<TomeEntry>().apply { addAll(initialOrder) }
    }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        tomes.forEachIndexed { index, tome ->
            Surface(
                color = VelvetPlum,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, IronBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${index + 1}. ${tome.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Published ${tome.year}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PaleAmber
                        )
                    }
                    Row {
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    onInteract()
                                    val moved = tomes.removeAt(index)
                                    tomes.add(index - 1, moved)
                                    feedback = null
                                }
                            },
                            enabled = index > 0,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowUpward,
                                contentDescription = "Move ${tome.title} up"
                            )
                        }
                        IconButton(
                            onClick = {
                                if (index < tomes.lastIndex) {
                                    onInteract()
                                    val moved = tomes.removeAt(index)
                                    tomes.add(index + 1, moved)
                                    feedback = null
                                }
                            },
                            enabled = index < tomes.lastIndex,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowDownward,
                                contentDescription = "Move ${tome.title} down"
                            )
                        }
                    }
                }
            }
        }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = feedback!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                val sortedYears = tomes.map { it.year }
                if (sortedYears == sortedYears.sorted()) {
                    onSolved()
                } else {
                    feedback = "The shelf mechanism stays jammed—sort strictly from OLDEST to NEWEST."
                    onWrongAttempt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("puzzle_submit_button")
        ) {
            Icon(imageVector = Icons.Filled.LockOpen, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Slide Hidden Latch")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AstralConstellationPuzzle(
    onInteract: () -> Unit,
    onSolved: () -> Unit,
    onWrongAttempt: () -> Unit
) {
    val stars = remember {
        listOf("ALTAIR", "VEGA", "RIGEL", "SIRIUS", "POLARIS")
    }
    val displayOrder = remember {
        listOf("RIGEL", "ALTAIR", "POLARIS", "VEGA", "SIRIUS")
    }
    val chosen = remember { mutableStateListOf<String>() }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = ObsidianVoid.copy(alpha = 0.75f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, IronBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (chosen.isEmpty()) "Constellation: Tap stars 1 -> 5" else chosen.joinToString(" ★ "),
                style = MaterialTheme.typography.labelMedium,
                color = PaleAmber,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            displayOrder.forEach { star ->
                val isSelected = star in chosen
                Surface(
                    color = if (isSelected) CryptSlate else VelvetPlum,
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, if (isSelected) PaleAmber else EctoplasmTeal.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clickable(enabled = !isSelected) {
                            onInteract()
                            chosen.add(star)
                            feedback = null
                        }
                        .testTag("star_node_$star")
                ) {
                    Text(
                        text = if (isSelected) "★ ${chosen.indexOf(star) + 1} $star" else "✦ $star",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) PaleAmber else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feedback!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onInteract()
                    chosen.clear()
                    feedback = null
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("Clear")
            }
            Button(
                onClick = {
                    if (chosen.toList() == stars) {
                        onSolved()
                    } else {
                        feedback = "The stars dim—follow the numbered crypt floor stones 1 through 5."
                        chosen.clear()
                        onWrongAttempt()
                    }
                },
                enabled = chosen.size == stars.size,
                modifier = Modifier
                    .weight(1.4f)
                    .height(50.dp)
                    .testTag("puzzle_submit_button")
            ) {
                Text("Align Vault Seal")
            }
        }
    }
}
