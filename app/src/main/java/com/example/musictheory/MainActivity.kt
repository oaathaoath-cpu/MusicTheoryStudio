package com.example.musictheory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.musictheory.ui.screens.GuitarScreen
import com.example.musictheory.ui.screens.PianoScreen
import com.example.musictheory.ui.screens.TheoryScreen
import com.example.musictheory.ui.screens.VocalScreen
import com.example.musictheory.ui.theme.MusicTheoryStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusicTheoryStudioTheme {
                MusicTheoryApp()
            }
        }
    }
}

@Composable
fun MusicTheoryApp() {
    var currentTab by remember { mutableIntStateOf(0) }
    var selectedRoot by remember { mutableIntStateOf(0) }
    var selectedScaleIdx by remember { mutableIntStateOf(0) }
    var selectedChordIdx by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Theory") },
                    label = { Text("Theory") }
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.GraphicEq, contentDescription = "Guitar") },
                    label = { Text("Guitar") }
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.Piano, contentDescription = "Piano") },
                    label = { Text("Piano") }
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.Mic, contentDescription = "Vocal") },
                    label = { Text("Vocal") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                0 -> TheoryScreen(
                    selectedRoot = selectedRoot,
                    onRootChange = { selectedRoot = it },
                    selectedScaleIdx = selectedScaleIdx,
                    onScaleChange = { selectedScaleIdx = it },
                    selectedChordIdx = selectedChordIdx,
                    onChordChange = { selectedChordIdx = it }
                )
                1 -> GuitarScreen(
                    selectedRoot = selectedRoot,
                    selectedScaleIdx = selectedScaleIdx,
                    selectedChordIdx = selectedChordIdx
                )
                2 -> PianoScreen(
                    selectedRoot = selectedRoot,
                    selectedScaleIdx = selectedScaleIdx,
                    selectedChordIdx = selectedChordIdx
                )
                3 -> VocalScreen(
                    selectedRoot = selectedRoot
                )
            }
        }
    }
}
