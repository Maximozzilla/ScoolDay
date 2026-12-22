package com.example.scoolday.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.scoolday.sCoolDayApplication
import com.example.scoolday.data.WordSearchPuzzle
import com.example.scoolday.data.generateWordSearchGrid
import com.example.scoolday.data.wordSearchPool
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val WORD_SEARCH_ROUTE = "wordsearch_game"
private const val GRID_SIZE = 10
private val CELL_SIZE = 32.dp

/**
 * Classic word search: an NxN letter grid (generated fresh each round -- see
 * generateWordSearchGrid in WordSearchData.kt) with a handful of words hidden horizontally
 * or vertically. Swipe from a word's first letter to its last letter in one continuous
 * drag -- if the straight line you traced spells one of the target words (forwards or
 * backwards), it lights up green and is marked found; an incorrect line flashes red and
 * clears. Untimed, like the matching-style games, since hunting through a grid already
 * takes real focus without a clock pressuring it too.
 *
 * The drag itself is handled with one pointerInput on the whole grid (rather than a
 * clickable modifier per cell) so a single continuous swipe gesture can be tracked from
 * first touch to release; cell coordinates are derived from the raw touch position using
 * the fixed CELL_SIZE, so there's no per-cell gesture recognizer to fight over the touch.
 */
@Composable
fun WordSearchScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as sCoolDayApplication
    val session by app.sessionManager.sessionFlow.collectAsState(
        initial = com.example.scoolday.data.Session(name = "Explorer", totalXp = 0, grade = null)
    )
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val cellSizePx = with(density) { CELL_SIZE.toPx() }

    var puzzle by remember { mutableStateOf<WordSearchPuzzle?>(null) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val gameKey = "wordsearch_all"
        val lastShown = app.sessionManager.lastShown(gameKey)
        val fresh = wordSearchPool.filter { it.id !in lastShown }
        val chosen = (fresh.ifEmpty { wordSearchPool }).randomOrNull()
        if (chosen != null) app.sessionManager.saveShown(gameKey, setOf(chosen.id))
        puzzle = chosen
        loaded = true
    }

    if (!loaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val currentPuzzle = puzzle
    if (currentPuzzle == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No word search available yet.")
        }
        return
    }

    val grid = remember(currentPuzzle) {
        generateWordSearchGrid(currentPuzzle.words, GRID_SIZE, (System.nanoTime() and 0x7fffffff).toInt())
    }
    var foundWords by remember(currentPuzzle) { mutableStateOf(setOf<String>()) }
    var foundCells by remember(currentPuzzle) { mutableStateOf(setOf<Pair<Int, Int>>()) }
    var dragStartCell by remember(currentPuzzle) { mutableStateOf<Pair<Int, Int>?>(null) }
    var dragCurrentCell by remember(currentPuzzle) { mutableStateOf<Pair<Int, Int>?>(null) }
    var wrongCells by remember(currentPuzzle) { mutableStateOf(setOf<Pair<Int, Int>>()) }

    val selectedCells = remember(dragStartCell, dragCurrentCell) {
        val start = dragStartCell
        val end = dragCurrentCell
        if (start != null && end != null) straightLineCells(start, end).toSet() else emptySet()
    }

    val totalWords = grid.placements.size
    val allFound = totalWords > 0 && foundWords.size == totalWords

    LaunchedEffect(currentPuzzle, session.soundEnabled) {
        if (session.soundEnabled) app.speak("${currentPuzzle.topic}. Swipe across the hidden words in the grid.", session.voiceId)
    }

    LaunchedEffect(wrongCells) {
        if (wrongCells.isNotEmpty()) {
            delay(400)
            wrongCells = emptySet()
        }
    }

    fun finish() {
        navController.navigate("game_result/$WORD_SEARCH_ROUTE/${foundWords.size}/${totalWords.coerceAtLeast(1)}") {
            popUpTo(WORD_SEARCH_ROUTE) { inclusive = true }
        }
    }

    fun cellAt(offset: Offset): Pair<Int, Int> {
        val col = (offset.x / cellSizePx).toInt().coerceIn(0, GRID_SIZE - 1)
        val row = (offset.y / cellSizePx).toInt().coerceIn(0, GRID_SIZE - 1)
        return row to col
    }

    fun finishDrag() {
        val start = dragStartCell
        val end = dragCurrentCell
        if (start != null && end != null) {
            val path = straightLineCells(start, end)
            val letters = path.joinToString("") { (r, c) -> grid.letters[r][c].toString() }
            val match = grid.placements.firstOrNull { placement ->
                placement.word !in foundWords &&
                    (letters == placement.word || letters == placement.word.reversed()) &&
                    path.toSet() == placement.cells.toSet()
            }
            if (match != null) {
                foundWords = foundWords + match.word
                foundCells = foundCells + match.cells
                if (session.soundEnabled) app.speakCorrectFeedback(session.voiceId)
            } else if (path.size > 1) {
                wrongCells = path.toSet()
            }
        }
        dragStartCell = null
        dragCurrentCell = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF64B5F6), Color(0xFF1E88E5)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🔍", fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Word Search", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(currentPuzzle.topic, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                "Swipe across a hidden word to find it",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF90CAF9), Color(0xFFCE93D8)))
                    )
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(8.dp)
                        .size(CELL_SIZE * GRID_SIZE)
                        .pointerInput(currentPuzzle) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val cell = cellAt(offset)
                                    dragStartCell = cell
                                    dragCurrentCell = cell
                                    wrongCells = emptySet()
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    dragCurrentCell = cellAt(change.position)
                                },
                                onDragEnd = { finishDrag() },
                                onDragCancel = {
                                    dragStartCell = null
                                    dragCurrentCell = null
                                },
                            )
                        }
                ) {
                    Column {
                        for (r in 0 until GRID_SIZE) {
                            Row {
                                for (c in 0 until GRID_SIZE) {
                                    val isFound = (r to c) in foundCells
                                    val isSelected = (r to c) in selectedCells
                                    val isWrong = (r to c) in wrongCells
                                    val bg = when {
                                        isFound -> Color(0xFF66BB6A)
                                        isWrong -> Color(0xFFEF5350)
                                        isSelected -> Color(0xFF64B5F6)
                                        else -> Color.Transparent
                                    }
                                    val textColor = if (isFound || isSelected || isWrong) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                    val scale by animateFloatAsState(
                                        targetValue = if (isSelected) 1.08f else 1f,
                                        label = "cellScale",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(CELL_SIZE)
                                            .padding(1.dp)
                                            .background(bg, shape = RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            grid.letters[r][c].toString(),
                                            fontSize = (14 * scale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Find these words:", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            WordSearchWordList(words = grid.placements.map { it.word }, foundWords = foundWords)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "${foundWords.size} / $totalWords words found",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = if (totalWords == 0) 0f else foundWords.size.toFloat() / totalWords.toFloat(),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF66BB6A),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (allFound) {
                Button(
                    onClick = { finish() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("See Results", fontSize = 18.sp)
                }
            } else if (foundWords.isNotEmpty()) {
                OutlinedButton(
                    onClick = { finish() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Finish Early", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
        }

        VoiceOverToggle(
            enabled = session.soundEnabled,
            onToggle = { enabled ->
                scope.launch { app.sessionManager.setSoundEnabled(enabled) }
                if (!enabled) app.stopSpeaking()
            },
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
        )
    }
}

/**
 * The straight-line path of cells between [start] and [end], inclusive of both ends.
 * Since every hidden word is placed purely horizontally or vertically (see
 * generateWordSearchGrid), the swipe only ever needs to resolve to one of those two axes:
 * whichever one has the larger delta from the start point is treated as the drag's axis
 * for its whole duration, so a swipe that wavers slightly off-axis still resolves cleanly.
 */
private fun straightLineCells(start: Pair<Int, Int>, end: Pair<Int, Int>): List<Pair<Int, Int>> {
    val (startRow, startCol) = start
    val (endRow, endCol) = end
    val rowDelta = endRow - startRow
    val colDelta = endCol - startCol
    return if (abs(rowDelta) >= abs(colDelta)) {
        val range = if (startRow <= endRow) startRow..endRow else startRow downTo endRow
        range.map { r -> r to startCol }
    } else {
        val range = if (startCol <= endCol) startCol..endCol else startCol downTo endCol
        range.map { c -> startRow to c }
    }
}

/** Rounded pill chips for each target word, with a checkmark once it's been found. */
@Composable
private fun WordSearchWordList(words: List<String>, foundWords: Set<String>) {
    val rows = words.chunked(3)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        rows.forEach { rowWords ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowWords.forEach { word ->
                    val found = word in foundWords
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (found) Color(0xFF66BB6A).copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = 1.dp,
                                color = if (found) Color(0xFF66BB6A) else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(50),
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (found) "✅ $word" else word,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (found) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
