package com.partner.healthtracker.ui.screens.cycle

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
import com.partner.healthtracker.data.model.CycleEntry
import com.partner.healthtracker.data.model.CyclePhase
import com.partner.healthtracker.data.model.CycleSymptoms
import com.partner.healthtracker.ui.components.DateHeader
import com.partner.healthtracker.ui.components.LevelSelector
import com.partner.healthtracker.ui.components.SectionCard
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleScreen(
    viewModel: CycleViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cycle Tracker") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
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

            // Phase selector
            item {
                SectionCard(title = "Cycle Phase") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CyclePhase.entries.forEach { phase ->
                            FilterChip(
                                selected = state.phase == phase,
                                onClick = { viewModel.updatePhase(phase) },
                                label = { Text(phase.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Flow level
            item {
                SectionCard(title = "Flow Level") {
                    LevelSelector(
                        label = "Flow",
                        value = state.flowLevel,
                        onValueChange = viewModel::updateFlowLevel,
                        lowColor = Color(0xFFE8A0BF),
                        highColor = Color(0xFFC62828)
                    )
                }
            }

            // Symptoms
            item {
                SectionCard(title = "Symptoms") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CycleSymptoms.all.forEach { symptom ->
                            FilterChip(
                                selected = symptom in state.selectedSymptoms,
                                onClick = { viewModel.toggleSymptom(symptom) },
                                label = { Text(symptom) }
                            )
                        }
                    }
                }
            }

            // Notes and save
            item {
                SectionCard(title = "Notes") {
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = viewModel::updateNotes,
                        label = { Text("Additional notes") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = viewModel::saveCycleEntry,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text("Save Cycle Entry")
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
                        text = "Recent Cycle Entries",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(state.recentEntries.take(15)) { entry ->
                    CycleEntryCard(entry, onDelete = { viewModel.deleteEntry(entry) })
                }
            }
        }
    }
}

@Composable
private fun CycleEntryCard(entry: CycleEntry, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.date.format(DateTimeFormatter.ofPattern("MMM d")),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    SuggestionChip(
                        onClick = {},
                        label = { Text(entry.phase.label) }
                    )
                }
                if (entry.flowLevel > 0) {
                    Text(
                        text = "Flow: ${"*".repeat(entry.flowLevel)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (entry.symptoms.isNotBlank()) {
                    Text(
                        text = entry.symptoms.replace(",", ", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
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
