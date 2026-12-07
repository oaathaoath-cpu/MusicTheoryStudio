package com.example.musictheory.theory

import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

data class ScaleDefinition(
    val name: String,
    val intervals: List<Int>,
    val formulaLabel: String,
    val description: String
)

data class ChordDefinition(
    val name: String,
    val symbol: String,
    val intervals: List<Int>,
    val formulaLabel: String,
    val description: String
)

data class VocalExercise(
    val name: String,
    val patternOffsets: List<Int>,
    val syllables: List<String>,
    val tip: String
)

data class PitchMatch(
    val frequencyHz: Float,
    val midiNote: Int,
    val noteName: String,
    val octave: Int,
    val centsOffset: Int
)

object MusicTheoryEngine {

    val NOTE_NAMES = listOf(
        "C", "C#", "D", "D#", "E", "F",
        "F#", "G", "G#", "A", "A#", "B"
    )

    val SCALES = listOf(
        ScaleDefinition(
            name = "Major (Ionian)",
            intervals = listOf(0, 2, 4, 5, 7, 9, 11),
            formulaLabel = "1 - 2 - 3 - 4 - 5 - 6 - 7",
            description = "Bright, resolved foundation of Western music."
        ),
        ScaleDefinition(
            name = "Natural Minor (Aeolian)",
            intervals = listOf(0, 2, 3, 5, 7, 8, 10),
            formulaLabel = "1 - 2 - b3 - 4 - 5 - b6 - b7",
            description = "Melancholic and expressive; relative minor of Major."
        ),
        ScaleDefinition(
            name = "Major Pentatonic",
            intervals = listOf(0, 2, 4, 7, 9),
            formulaLabel = "1 - 2 - 3 - 5 - 6",
            description = "5-note scale ideal for guitar solos and vocal melodies."
        ),
        ScaleDefinition(
            name = "Minor Pentatonic",
            intervals = listOf(0, 3, 5, 7, 10),
            formulaLabel = "1 - b3 - 4 - 5 - b7",
            description = "Essential rock, blues, and pop improvisation scale."
        ),
        ScaleDefinition(
            name = "Blues",
            intervals = listOf(0, 3, 5, 6, 7, 10),
            formulaLabel = "1 - b3 - 4 - b5 - 5 - b7",
            description = "Minor pentatonic with the expressive blue note (b5)."
        ),
        ScaleDefinition(
            name = "Dorian",
            intervals = listOf(0, 2, 3, 5, 7, 9, 10),
            formulaLabel = "1 - 2 - b3 - 4 - 5 - 6 - b7",
            description = "Minor mode with a raised 6th; popular in jazz and funk."
        ),
        ScaleDefinition(
            name = "Harmonic Minor",
            intervals = listOf(0, 2, 3, 5, 7, 8, 11),
            formulaLabel = "1 - 2 - b3 - 4 - 5 - b6 - 7",
            description = "Dramatic minor scale with a strong leading tone."
        )
    )

    val CHORDS = listOf(
        ChordDefinition(
            name = "Major Triad",
            symbol = "",
            intervals = listOf(0, 4, 7),
            formulaLabel = "1 - 3 - 5",
            description = "Stable, bright 3-note chord."
        ),
        ChordDefinition(
            name = "Minor Triad",
            symbol = "m",
            intervals = listOf(0, 3, 7),
            formulaLabel = "1 - b3 - 5",
            description = "Warm, introspective 3-note chord."
        ),
        ChordDefinition(
            name = "Dominant 7th",
            symbol = "7",
            intervals = listOf(0, 4, 7, 10),
            formulaLabel = "1 - 3 - 5 - b7",
            description = "Bluesy tension chord that wants to resolve."
        ),
        ChordDefinition(
            name = "Major 7th",
            symbol = "maj7",
            intervals = listOf(0, 4, 7, 11),
            formulaLabel = "1 - 3 - 5 - 7",
            description = "Lush, dreamy jazz and R&B color."
        ),
        ChordDefinition(
            name = "Minor 7th",
            symbol = "m7",
            intervals = listOf(0, 3, 7, 10),
            formulaLabel = "1 - b3 - 5 - b7",
            description = "Smooth, soulful minor chord."
        ),
        ChordDefinition(
            name = "Sus4",
            symbol = "sus4",
            intervals = listOf(0, 5, 7),
            formulaLabel = "1 - 4 - 5",
            description = "Open, suspended sound waiting to resolve to 3rd."
        )
    )

    // Standard Guitar Tuning MIDI notes: High E (64) down to Low E (40)
    val GUITAR_STANDARD_TUNING_MIDI = listOf(64, 59, 55, 50, 45, 40)
    val GUITAR_STRING_NAMES = listOf("e", "B", "G", "D", "A", "E")

    val VOCAL_EXERCISES = listOf(
        VocalExercise(
            name = "5-Note Major Scale",
            patternOffsets = listOf(0, 2, 4, 5, 7, 5, 4, 2, 0),
            syllables = listOf("Do", "Re", "Mi", "Fa", "Sol", "Fa", "Mi", "Re", "Do"),
            tip = "Keep jaw relaxed and support breath from the diaphragm."
        ),
        VocalExercise(
            name = "Major Triad Arpeggio",
            patternOffsets = listOf(0, 4, 7, 12, 7, 4, 0),
            syllables = listOf("Do", "Mi", "Sol", "Do'", "Sol", "Mi", "Do"),
            tip = "Aim cleanly for the 3rd and 5th without scooping."
        ),
        VocalExercise(
            name = "Octave Sustain",
            patternOffsets = listOf(0, 12, 0),
            syllables = listOf("Low", "High", "Low"),
            tip = "Connect chest voice smoothly into head voice on the octave."
        )
    )

    fun noteNameForMidi(midi: Int): String = NOTE_NAMES[((midi % 12) + 12) % 12]

    fun octaveForMidi(midi: Int): Int = (midi / 12) - 1

    fun midiToFrequency(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun scaleNotes(rootIndex: Int, scale: ScaleDefinition): List<Int> =
        scale.intervals.map { (rootIndex + it) % 12 }

    fun chordNotes(rootIndex: Int, chord: ChordDefinition): List<Int> =
        chord.intervals.map { (rootIndex + it) % 12 }

    fun frequencyToPitchMatch(frequencyHz: Float): PitchMatch? {
        if (frequencyHz < 55f || frequencyHz > 1400f) return null
        val exactMidi = 69.0 + 12.0 * (ln(frequencyHz / 440.0) / ln(2.0))
        val nearestMidi = exactMidi.roundToInt()
        val cents = ((exactMidi - nearestMidi) * 100.0).roundToInt().coerceIn(-50, 50)
        return PitchMatch(
            frequencyHz = frequencyHz,
            midiNote = nearestMidi,
            noteName = noteNameForMidi(nearestMidi),
            octave = octaveForMidi(nearestMidi),
            centsOffset = cents
        )
    }
}
