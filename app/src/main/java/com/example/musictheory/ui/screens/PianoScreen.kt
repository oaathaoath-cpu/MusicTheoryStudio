package com.example.musictheory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.musictheory.audio.ToneSynthesizer
import com.example.musictheory.theory.MusicTheoryEngine
import com.example.musictheory.ui.theme.*

@Composable
fun PianoScreen(
    selectedRoot: Int,
    selectedScaleIdx: Int,
    selectedChordIdx: Int
) {
    var highlightMode by remember { mutableIntStateOf(1) }
    var lastPlayedNote by remember { mutableStateOf("Tap any key") }

    val scale = MusicTheoryEngine.SCALES[selectedScaleIdx]
    val chord = MusicTheoryEngine.CHORDS[selectedChordIdx]

    val activeSet = remember(selectedRoot, selectedScaleIdx, selectedChordIdx, highlightMode) {
        when (highlightMode) {
            1 -> MusicTheoryEngine.scaleNotes(selectedRoot, scale).toSet()
            2 -> MusicTheoryEngine.chordNotes(selectedRoot, chord).toSet()
            else -> emptySet()
        }
    }

    val whiteKeys = remember {
        (60..83).filter { midi ->
            val pc = midi % 12
            pc in listOf(0, 2, 4, 5, 7, 9, 11)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Piano Keyboard",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = highlightMode == 1, onClick = { highlightMode = 1 }, label = { Text("Scale") })
            FilterChip(selected = highlightMode == 2, onClick = { highlightMode = 2 }, label = { Text("Chord") })
            FilterChip(selected = highlightMode == 0, onClick = { highlightMode = 0 }, label = { Text("Free Play") })
        }

        Text(
            text = "Last played: $lastPlayedNote",
            style = MaterialTheme.typography.bodyMedium,
            color = AccentGold
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .horizontalScroll(rememberScrollState())
                .clip(RoundedCornerShape(12.dp))
                .background(StudioSurface)
                .padding(8.dp)
        ) {
            val whiteKeyWidth = 54.dp

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                whiteKeys.forEach { midi ->
                    val pc = midi % 12
                    val isRoot = pc == selectedRoot && highlightMode != 0
                    val isHighlighted = pc in activeSet

                    val bg = when {
                        isRoot -> AccentGold
                        isHighlighted -> Color(0xFFB3C5FF)
                        else -> Color(0xFFF6F7FB)
                    }

                    Box(
                        modifier = Modifier
                            .width(whiteKeyWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                            .background(bg)
                            .border(1.dp, Color(0xFF2B2F3A), RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                            .clickable {
                                ToneSynthesizer.playNote(midi)
                                lastPlayedNote = "${MusicTheoryEngine.noteNameForMidi(midi)}${MusicTheoryEngine.octaveForMidi(midi)}"
                            }
                            .padding(bottom = 10.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Text(
                            text = "${MusicTheoryEngine.noteNameForMidi(midi)}${MusicTheoryEngine.octaveForMidi(midi)}",
                            color = Color(0xFF1A1D26),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            whiteKeys.forEachIndexed { index, whiteMidi ->
                val pc = whiteMidi % 12
                if (pc in listOf(0, 2, 5, 7, 9)) {
                    val blackMidi = whiteMidi + 1
                    val blackPc = blackMidi % 12
                    val isRoot = blackPc == selectedRoot && highlightMode != 0
                    val isHighlighted = blackPc in activeSet

                    val bg = when {
                        isRoot -> AccentGold
                        isHighlighted -> AccentIndigo
                        else -> Color(0xFF171A24)
                    }

                    val offsetX = (whiteKeyWidth + 2.dp) * index + (whiteKeyWidth * 0.65f)
                    Box(
                        modifier = Modifier
                            .offset(x = offsetX)
                            .width(34.dp)
                            .height(145.dp)
                            .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                            .background(bg)
                            .border(1.dp, Color.Black, RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                            .clickable {
                                ToneSynthesizer.playNote(blackMidi)
                                lastPlayedNote = "${MusicTheoryEngine.noteNameForMidi(blackMidi)}${MusicTheoryEngine.octaveForMidi(blackMidi)}"
                            }
                            .padding(bottom = 8.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Text(
                            text = MusicTheoryEngine.noteNameForMidi(blackMidi),
                            color = if (isRoot) StudioBackground else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
