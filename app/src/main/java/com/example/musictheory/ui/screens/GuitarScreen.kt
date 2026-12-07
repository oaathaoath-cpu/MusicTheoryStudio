package com.example.musictheory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.musictheory.audio.ToneSynthesizer
import com.example.musictheory.theory.MusicTheoryEngine
import com.example.musictheory.ui.theme.*

@Composable
fun GuitarScreen(
    selectedRoot: Int,
    selectedScaleIdx: Int,
    selectedChordIdx: Int
) {
    var showChord by remember { mutableStateOf(false) }

    val scale = MusicTheoryEngine.SCALES[selectedScaleIdx]
    val chord = MusicTheoryEngine.CHORDS[selectedChordIdx]
    val activePitchClasses = remember(selectedRoot, selectedScaleIdx, selectedChordIdx, showChord) {
        if (showChord) MusicTheoryEngine.chordNotes(selectedRoot, chord).toSet()
        else MusicTheoryEngine.scaleNotes(selectedRoot, scale).toSet()
    }

    val title = if (showChord) {
        "${MusicTheoryEngine.NOTE_NAMES[selectedRoot]}${chord.symbol} (${chord.name})"
    } else {
        "${MusicTheoryEngine.NOTE_NAMES[selectedRoot]} ${scale.name}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Guitar Fretboard",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !showChord,
                onClick = { showChord = false },
                label = { Text("Scale View") }
            )
            FilterChip(
                selected = showChord,
                onClick = { showChord = true },
                label = { Text("Chord Tones") }
            )
        }

        Text(
            text = "Showing: $title  •  Tap any fret to hear the note",
            style = MaterialTheme.typography.bodyMedium,
            color = AccentGold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF231915)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Spacer(Modifier.width(28.dp))
                    for (fret in 0..12) {
                        Box(
                            modifier = Modifier.width(46.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (fret == 0) "Open" else "$fret",
                                fontSize = 11.sp,
                                color = if (fret in listOf(3, 5, 7, 9, 12)) AccentGold else TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                MusicTheoryEngine.GUITAR_STANDARD_TUNING_MIDI.forEachIndexed { sIdx, openMidi ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = MusicTheoryEngine.GUITAR_STRING_NAMES[sIdx],
                            modifier = Modifier.width(28.dp),
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )

                        for (fret in 0..12) {
                            val midi = openMidi + fret
                            val pitchClass = ((midi % 12) + 12) % 12
                            val inSet = pitchClass in activePitchClasses
                            val isRoot = pitchClass == selectedRoot

                            Box(
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(38.dp)
                                    .border(
                                        width = if (fret == 0) 2.dp else 1.dp,
                                        color = Color(0xFF4A3B34)
                                    )
                                    .clickable { ToneSynthesizer.playNote(midi) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((1 + sIdx * 0.35f).dp)
                                        .background(Color(0xFF8C7A70))
                                )

                                if (inSet) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(if (isRoot) AccentGold else AccentIndigo),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = MusicTheoryEngine.NOTE_NAMES[pitchClass],
                                            color = if (isRoot) StudioBackground else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(AccentGold))
                Text("Root (${MusicTheoryEngine.NOTE_NAMES[selectedRoot]})", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(AccentIndigo))
                Text("Scale / Chord Tone", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
