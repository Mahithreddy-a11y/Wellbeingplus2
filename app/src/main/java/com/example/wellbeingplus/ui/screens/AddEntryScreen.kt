package com.example.wellbeingplus.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.wellbeingplus.ui.ScreenContainer
import com.example.wellbeingplus.viewmodel.WellnessViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


/**
 * Includes optional improvements 1–7:
 * 1) Emoji highlight + animation ✅
 * 2) Disable Save until valid ✅
 * 3) Save celebration animation ✅
 * 4) Auto-focus Notes ✅
 * 5) Top AppBar back (replaces Cancel button) ✅
 * 6) Better copy text ✅
 * 7) Dark-mode friendly card colors ✅
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryScreen(
    viewModel: WellnessViewModel,
    onBackClick: () -> Unit
) {
    var mood by remember { mutableFloatStateOf(3f) }
    var sleep by remember { mutableFloatStateOf(7f) }
    var notes by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    // (3) Celebration animation state
    var celebrate by remember { mutableStateOf(false) }
    val saveScale by animateFloatAsState(
        targetValue = if (celebrate) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "saveScale"
    )

    // (2) Validation: keep it simple & safe
    val canSave = sleep > 0f

    // (4) Auto-focus notes
    val notesFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(250)
        notesFocus.requestFocus()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        // (5) Top AppBar (replaces Cancel button)
        topBar = {
            TopAppBar(
                title = { Text("Add today’s entry") }, // (6) improved copy
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        ScreenContainer {
            Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ){


                // (3) Confetti text
                AnimatedVisibility(
                    visible = celebrate,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = "🎉 Saved! Keep going!",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                // (7) Dark-mode friendly card color
                val cardColors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )

                // Mood card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = cardColors
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Mood", style = MaterialTheme.typography.titleMedium)

                        // (1) Emoji highlight + pop
                        MoodEmojiRow(
                            selected = mood.toInt(),
                            onSelect = { selectedMood ->
                                mood = selectedMood.toFloat()
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        )

                        Slider(
                            value = mood,
                            onValueChange = { mood = it },
                            valueRange = 1f..5f,
                            steps = 3
                        )

                        Text("Mood: ${mood.toInt()} / 5")
                    }
                }

                // Sleep card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = cardColors
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Sleep (hours)", style = MaterialTheme.typography.titleMedium)

                        Slider(
                            value = sleep,
                            onValueChange = { sleep = it },
                            valueRange = 0f..12f
                        )

                        Text("Sleep: ${"%.1f".format(sleep)} h")
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("How was your day?") }, // (6) improved copy
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(notesFocus) // (4) autofocus target
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Save button (2 + 3)
                Button(
                    enabled = canSave, // (2) disable until valid
                    onClick = {
                        viewModel.addEntry(
                            mood = mood.toInt(),
                            sleepHours = sleep,
                            notes = notes
                        )

                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)

                        scope.launch {
                            celebrate = true
                            snackbarHostState.showSnackbar("Saved ✅")
                            delay(600)
                            celebrate = false
                            delay(200)
                            onBackClick()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(saveScale)
                ) {
                    Text("Save today’s entry") // (6) improved copy
                }

                // Helpful hint if disabled
                if (!canSave) {
                    Text(
                        text = "Add your sleep hours to enable saving.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodEmojiRow(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    val emojis = listOf("😢", "😕", "😐", "🙂", "😄")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        emojis.forEachIndexed { index, emoji ->
            val moodValue = index + 1
            val isSelected = moodValue == selected

            // (1) Pop animation
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.18f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "emojiScale"
            )

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .scale(scale)
                    .background(
                        // (7) Uses theme colors, works in dark/light
                        color = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface,
                        shape = CircleShape
                    )
                    .clickable { onSelect(moodValue) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }
    }
}
