package com.example.wellbeingplus.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wellbeingplus.data.local.WellnessEntry
import com.example.wellbeingplus.ui.ScreenContainer
import com.example.wellbeingplus.viewmodel.WellnessViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: WellnessViewModel,
    onAddEntryClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val entries by viewModel.entries.collectAsState()
    val quote by viewModel.dailyQuote.collectAsState()

    val streakDays by viewModel.streakDays.collectAsState()
    val dailyChallenge by viewModel.dailyChallenge.collectAsState()
    val dailyDifficulty by viewModel.dailyDifficulty.collectAsState()

    val xp by viewModel.xp.collectAsState()
    val level by viewModel.level.collectAsState()
    val badges by viewModel.unlockedBadges.collectAsState()
    val newBadge by viewModel.newBadge.collectAsState()

    val selectedEntry by viewModel.selectedEntry.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Snackbar when a new badge is unlocked
    LaunchedEffect(newBadge) {
        val b = newBadge ?: return@LaunchedEffect
        snackbarHostState.showSnackbar("🏅 New badge unlocked: $b")
        viewModel.consumeNewBadge()
    }

    // --- Derived UI values ---
    val totalEntries = entries.size
    val avgMood = if (entries.isNotEmpty()) entries.map { it.mood }.average() else 0.0
    val avgMoodRounded = kotlin.math.round(avgMood * 10) / 10.0
    val lastNote = entries.firstOrNull()?.notes?.takeIf { it.isNotBlank() }

    val todayEntry = entries.firstOrNull()?.takeIf { isToday(it.date) }
    val isTodayChallengeDone = todayEntry?.challengeDone == true

    // Progress to next level (simple visual: XP / 100)
    val xpTarget = 100
    val progress = (xp.coerceAtLeast(0) % xpTarget) / xpTarget.toFloat()

    // Latest 7 moods for "Recent moods"
    val recentMoods = entries.take(7).reversed()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ScreenContainer {
        // Scaffold-like structure inside your container
        Column(modifier = Modifier.fillMaxSize()) {

            // Snackbar host at top level so it shows properly
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(Modifier.height(8.dp)) }

                item {
                    Text(
                        text = "WellBeing+ Dashboard",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Streak card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🔥", modifier = Modifier.padding(end = 10.dp))
                            Column {
                                Text(
                                    text = "Streak: $streakDays day(s)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Keep checking in daily!",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                // Progress / Gamification card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Your progress",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null)
                                Text("Level: $level", style = MaterialTheme.typography.bodyMedium)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.BarChart, contentDescription = null)
                                Text("XP: $xp / $xpTarget", style = MaterialTheme.typography.bodyMedium)
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (badges.isNotEmpty()) {
                                Text(
                                    text = "Badges",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(badges) { b ->
                                        ElevatedAssistChip(
                                            onClick = {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("🏅 Badge: $b")
                                                }
                                            },
                                            label = { Text(b) }
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "No badges yet — your first one is close!",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                // Quote card
                if (!quote.isNullOrBlank()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Daily quote",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(text = quote!!, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                // Daily challenge card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Today's Challenge",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(text = dailyChallenge, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Difficulty: ${dailyDifficulty.label} (+${dailyDifficulty.xp} XP)",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Button(
                                onClick = {
                                    if (todayEntry == null) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Add today’s entry to complete the challenge.")
                                        }
                                    } else if (isTodayChallengeDone) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Already done ✅")
                                        }
                                    } else {
                                        viewModel.markTodayChallengeDone()
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Challenge marked as done ✅")
                                        }
                                    }
                                },
                                enabled = todayEntry != null && !isTodayChallengeDone
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(Modifier.padding(4.dp))
                                Text(if (isTodayChallengeDone) "Done ✅" else "Mark as done")
                            }

                            if (todayEntry == null) {
                                Text(
                                    text = "Add today’s entry to complete the challenge",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                // Stats card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Your stats",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text("Total entries: $totalEntries")
                            Text("Average mood: $avgMoodRounded / 5")
                            if (lastNote != null) Text("Last note: $lastNote")
                        }
                    }
                }

                // Recent moods
                if (recentMoods.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.BarChart, contentDescription = null)
                                    Spacer(Modifier.padding(4.dp))
                                    Text(
                                        text = "Recent moods",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(recentMoods) { e ->
                                        MoodBar(
                                            mood = e.mood,
                                            onClick = { viewModel.selectEntry(e) }
                                        )
                                    }
                                }

                                Text(
                                    text = "Tap a bar to see details",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                // Navigation buttons
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onAddEntryClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("Add today’s entry")
                        }

                        Button(
                            onClick = onHistoryClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.History, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("View history")
                        }

                        Button(
                            onClick = onSettingsClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("Settings")
                        }

                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }

    // Bottom sheet for entry details
    if (selectedEntry != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.selectEntry(null) },
            sheetState = sheetState
        ) {
            EntryDetailsSheet(
                entry = selectedEntry!!,
                onClose = { viewModel.selectEntry(null) }
            )
        }
    }
}

@Composable
private fun MoodBar(
    mood: Int,
    onClick: () -> Unit
) {
    val height = (mood.coerceIn(1, 5) * 18).dp

    Card(
        modifier = Modifier
            .height(90.dp)
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .height(height)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) { /* just the bar */ }

            Spacer(Modifier.height(6.dp))
            Text("★".repeat(mood.coerceIn(1, 5)), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun EntryDetailsSheet(
    entry: WellnessEntry,
    onClose: () -> Unit
) {
    val df = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    val dateText = df.format(Date(entry.date))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, contentDescription = null)
            Spacer(Modifier.padding(6.dp))
            Text(
                text = "Entry details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }

        Divider()

        Text("Date: $dateText")
        Text("Mood: ${entry.mood} / 5")
        Text("Sleep: ${"%.1f".format(entry.sleepHours)} h")
        Text("Challenge done: ${if (entry.challengeDone) "Yes ✅" else "No"}")

        if (entry.notes.isNotBlank()) {
            Text("Notes:", fontWeight = FontWeight.Medium)
            Text(entry.notes)
        }

        Spacer(Modifier.height(6.dp))

        TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
            Text("Close")
        }

        Spacer(Modifier.height(10.dp))
    }
}

private fun isToday(timestamp: Long): Boolean {
    val calNow = Calendar.getInstance()
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }

    return calNow.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
            calNow.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)
}
