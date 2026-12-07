package com.example.musictheory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.musictheory.audio.ToneSynthesizer
import com.example.musictheory.theory.MusicTheoryEngine
import com.example.musictheory.ui.theme.*

@Composable
fun TheoryScreen(
    selectedRoot: Int,
    onRootChange: (Int) -> Unit,
    selectedScaleIdx: Int,
    onScaleChange: (Int) -> Unit,
    selectedChordIdx: Int,
    onChordChange: (Int) -> Unit
) {
    var modeTab by remember { mutableIntStateOf(0) }
    var quizFeedback by remember { mutableStateOf<String?>(null) }
    var quizTargetInterval by remember { mutableIntStateOf(4) }

    val scale = MusicTheoryEngine.SCALES[selectedScaleIdx]
    val chord = MusicTheoryEngine.CHORDS[selectedChordIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Music Theory Explorer",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text("Root Note", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MusicTheoryEngine.NOTE_NAMES.forEachIndexed { idx, name ->
                val active = idx == selectedRoot
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) AccentGold else StudioSurfaceAlt)
                        .clickable {
                            onRootChange(idx)
                            ToneSynthesizer.playNote(60 + idx)
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = name,
                        color = if (active) StudioBackground else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = modeTab == 0,
                onClick = { modeTab = 0 },
                label = { Text("Scales") }
            )
            FilterChip(
                selected = modeTab == 1,
                onClick = { modeTab = 1 },
                label = { Text("Chords") }
            )
        }

        if (modeTab == 0) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MusicTheoryEngine.SCALES.forEachIndexed { idx, s ->
                    FilterChip(
                        selected = idx == selectedScaleIdx,
                        onClick = { onScaleChange(idx) },
                        label = { Text(s.name) }
                    )
                }
            }

            val notes = MusicTheoryEngine.scaleNotes(selectedRoot, scale)
            TheoryDetailCard(
                title = "${MusicTheoryEngine.NOTE_NAMES[selectedRoot]} ${scale.name}",
                formula = scale.formulaLabel,
                notesText = notes.joinToString("  •  ") { MusicTheoryEngine.NOTE_NAMES[it] },
                description = scale.description,
                actionLabel = "Play Scale",
                onPlay = {
                    val baseMidi = 60 + selectedRoot
                    val seq = scale.intervals.map { baseMidi + it } + (baseMidi + 12)
                    ToneSynthesizer.playSequence(seq)
                }
            )
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MusicTheoryEngine.CHORDS.forEachIndexed { idx, c ->
                    FilterChip(
                        selected = idx == selectedChordIdx,
                        onClick = { onChordChange(idx) },
                        label = { Text(c.name) }
                    )
                }
            }

            val notes = MusicTheoryEngine.chordNotes(selectedRoot, chord)
            TheoryDetailCard(
                title = "${MusicTheoryEngine.NOTE_NAMES[selectedRoot]}${chord.symbol} (${chord.name})",
                formula = chord.formulaLabel,
                notesText = notes.joinToString("  •  ") { MusicTheoryEngine.NOTE_NAMES[it] },
                description = chord.description,
                actionLabel = "Play Chord",
                onPlay = {
                    val baseMidi = 60 + selectedRoot
                    val midiChord = chord.intervals.map { baseMidi + it }
                    ToneSynthesizer.playChord(midiChord)
                }
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = StudioSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Interval Ear Drill",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val options = listOf(3, 4, 5, 7)
                            quizTargetInterval = options.random()
                            quizFeedback = null
                            ToneSynthesizer.playSequence(listOf(60, 60 + quizTargetInterval), 450, 420L)
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New")
                        }
                        Button(onClick = {
                            ToneSynthesizer.playSequence(listOf(60, 60 + quizTargetInterval), 450, 420L)
                        }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hear")
                        }
                    }
                }

                Text(
                    "Listen to the two notes from C and pick the interval:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        3 to "m3",
                        4 to "M3",
                        5 to "P4",
                        7 to "P5"
                    ).forEach { (semitones, label) ->
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                quizFeedback = if (semitones == quizTargetInterval) {
                                    "Correct! That's $label ($semitones semitones)."
                                } else {
                                    "Not quite — try listening again."
                                }
                            }
                        ) {
                            Text(label)
                        }
                    }
                }

                quizFeedback?.let {
                    Text(
                        text = it,
                        color = if (it.startsWith("Correct")) InTuneEmerald else AccentGold,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun TheoryDetailCard(
    title: String,
    formula: String,
    notesText: String,
    description: String,
    actionLabel: String,
    onPlay: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AccentGold)
            Text("Formula: $formula", style = MaterialTheme.typography.bodyMedium, color = AccentIndigo)
            Text("Notes: $notesText", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Button(
                onClick = onPlay,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(actionLabel)
            }
        }
    }
}
