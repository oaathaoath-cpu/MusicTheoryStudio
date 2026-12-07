package com.example.musictheory.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.musictheory.audio.PitchDetector
import com.example.musictheory.audio.ToneSynthesizer
import com.example.musictheory.theory.MusicTheoryEngine
import com.example.musictheory.theory.PitchMatch
import com.example.musictheory.ui.theme.*
import kotlin.math.abs

@Composable
fun VocalScreen(selectedRoot: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val detector = remember { PitchDetector() }

    var isListening by remember { mutableStateOf(false) }
    var currentPitch by remember { mutableStateOf<PitchMatch?>(null) }
    var selectedExerciseIdx by remember { mutableIntStateOf(0) }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            isListening = true
            detector.start(scope) { match -> currentPitch = match }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            detector.stop()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Vocal Pitch & Warm-Up",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = StudioSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val match = currentPitch
                val inTune = match != null && abs(match.centsOffset) <= 15

                Text(
                    text = if (match != null) "${match.noteName}${match.octave}" else "--",
                    fontSize = 54.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        match == null -> TextSecondary
                        inTune -> InTuneEmerald
                        else -> AccentGold
                    }
                )

                Text(
                    text = if (match != null) {
                        val sign = if (match.centsOffset > 0) "+" else ""
                        "${"%.1f".format(match.frequencyHz)} Hz  •  $sign${match.centsOffset} cents"
                    } else if (isListening) {
                        "Sing or hum a steady note..."
                    } else {
                        "Tap Start Mic to check your pitch"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                val progress = if (match != null) ((match.centsOffset + 50f) / 100f).coerceIn(0f, 1f) else 0.5f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(StudioSurfaceAlt)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(if (inTune) InTuneEmerald else AccentIndigo)
                    )
                }

                Button(
                    onClick = {
                        if (isListening) {
                            detector.stop()
                            isListening = false
                            currentPitch = null
                        } else if (hasPermission) {
                            isListening = true
                            detector.start(scope) { m -> currentPitch = m }
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isListening) "Stop Mic" else "Start Mic")
                }
            }
        }

        Text("Guided Warm-Ups", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MusicTheoryEngine.VOCAL_EXERCISES.forEachIndexed { idx, ex ->
                FilterChip(
                    selected = idx == selectedExerciseIdx,
                    onClick = { selectedExerciseIdx = idx },
                    label = { Text(ex.name) }
                )
            }
        }

        val exercise = MusicTheoryEngine.VOCAL_EXERCISES[selectedExerciseIdx]
        Card(
            colors = CardDefaults.cardColors(containerColor = StudioSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "${exercise.name} in ${MusicTheoryEngine.NOTE_NAMES[selectedRoot]}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AccentGold
                )
                Text(
                    "Pattern: ${exercise.syllables.joinToString(" - ")}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Tip: ${exercise.tip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Button(onClick = {
                    val baseMidi = 60 + selectedRoot
                    val seq = exercise.patternOffsets.map { baseMidi + it }
                    ToneSynthesizer.playSequence(seq, noteDurationMs = 450, gapMs = 420L)
                }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Play Guide Tones")
                }
            }
        }
    }
}
