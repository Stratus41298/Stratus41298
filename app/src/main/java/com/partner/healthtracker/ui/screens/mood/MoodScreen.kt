package com.partner.healthtracker.ui.screens.mood

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.partner.healthtracker.data.model.MoodEntry
import com.partner.healthtracker.data.model.MoodLevel
import com.partner.healthtracker.ui.components.DateHeader
import com.partner.healthtracker.ui.components.LevelSelector
import com.partner.healthtracker.ui.components.SectionCard
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodScreen(
    viewModel: MoodViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Mood") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                DateHeader(state.selectedDate)
            }

            // Mood input card
            item {
                SectionCard(title = "How is she feeling?") {
                    LevelSelector(
                        label = "Mood",
                        value = state.moodLevel,
                        onValueChange = viewModel::updateMoodLevel,
                        lowColor = Color(0xFF2196F3),
                        highColor = Color(0xFF4CAF50)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LevelSelector(
                        label = "Energy",
                        value = state.energyLevel,
                        onValueChange = viewModel::updateEnergyLevel,
                        lowColor = Color(0xFFFF9800),
                        highColor = Color(0xFF4CAF50)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LevelSelector(
                        label = "Irritability",
                        value = state.irritabilityLevel,
                        onValueChange = viewModel::updateIrritabilityLevel,
                        lowColor = Color(0xFF4CAF50),
                        highColor = Color(0xFFF44336)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LevelSelector(
                        label = "Anxiety",
                        value = state.anxietyLevel,
                        onValueChange = viewModel::updateAnxietyLevel,
                        lowColor = Color(0xFF4CAF50),
                        highColor = Color(0xFFF44336)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = viewModel::updateNotes,
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = viewModel::saveMoodEntry,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Mood Entry")
                    }

                    if (state.isSaved) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Saved successfully!",
                            color = Color(0xFF4CAF50),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Recent entries
            if (state.recentEntries.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Entries",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(state.recentEntries.take(10)) { entry ->
                    MoodEntryCard(entry, onDelete = { viewModel.deleteEntry(entry) })
                }
            }
        }
    }
}

@Composable
private fun MoodEntryCard(entry: MoodEntry, onDelete: () -> Unit) {
    val moodLevel = MoodLevel.fromInt(entry.moodLevel)

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = moodLevel.emoji,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.date.format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Mood: ${entry.moodLevel} | Energy: ${entry.energyLevel} | Irritability: ${entry.irritabilityLevel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (entry.notes.isNotBlank()) {
                    Text(
                        text = entry.notes,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
