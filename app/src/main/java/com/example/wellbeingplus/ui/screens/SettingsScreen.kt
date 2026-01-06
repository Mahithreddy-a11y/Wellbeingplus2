package com.example.wellbeingplus.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.wellbeingplus.notifications.cancelDailyReminder
import com.example.wellbeingplus.notifications.scheduleDailyReminder
import com.example.wellbeingplus.viewmodel.WellnessViewModel

@Composable
fun SettingsScreen(
    viewModel: WellnessViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var remindersEnabled by remember { mutableStateOf(false) }

    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text("Settings")

        // Theme toggle
        Row {
            Text("Dark theme")
            Switch(
                checked = isDarkTheme,
                onCheckedChange = { viewModel.toggleTheme() }
            )
        }

        // Daily reminder toggle
        Row {
            Text("Daily reminder")
            Switch(
                checked = remindersEnabled,
                onCheckedChange = { checked ->
                    remindersEnabled = checked
                    if (checked) {
                        scheduleDailyReminder(context)
                    } else {
                        cancelDailyReminder(context)
                    }
                }
            )
        }

        Button(onClick = { viewModel.deleteAllEntries() }) {
            Text("Delete all wellness entries")
        }

        Button(onClick = onBackClick) {
            Text("Back")
        }
    }
}
