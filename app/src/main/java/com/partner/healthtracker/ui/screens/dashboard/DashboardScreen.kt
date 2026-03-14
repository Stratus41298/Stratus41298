package com.partner.healthtracker.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.partner.healthtracker.data.model.InsightPattern
import com.partner.healthtracker.data.model.MoodLevel
import com.partner.healthtracker.data.model.PatternType
import com.partner.healthtracker.ui.components.ConfidenceBadge
import com.partner.healthtracker.ui.components.SectionCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToMood: () -> Unit,
    onNavigateToCycle: () -> Unit,
    onNavigateToDailyLog: () -> Unit,
    onNavigateToInsights: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Partner Health Tracker") },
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
            // Date header
            item {
                Text(
                    text = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Quick action buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        icon = Icons.Default.Mood,
                        label = "Log Mood",
                        onClick = onNavigateToMood,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        icon = Icons.Default.CalendarMonth,
                        label = "Cycle",
                        onClick = onNavigateToCycle,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        icon = Icons.Default.EditNote,
                        label = "Daily Log",
                        onClick = onNavigateToDailyLog,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Weekly mood summary
            item {
                SectionCard(title = "This Week") {
                    if (state.averageMoodWeek != null) {
                        val moodLevel = MoodLevel.fromInt(state.averageMoodWeek!!.toInt())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = moodLevel.emoji,
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Average Mood: ${moodLevel.label}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${String.format("%.1f", state.averageMoodWeek)}/5",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No mood data this week. Start logging to see trends!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Today's entries summary
            item {
                SectionCard(title = "Today's Entries") {
                    val totalEntries = state.todayMoods.size +
                        state.todayCycleEntries.size + state.todayLogs.size
                    if (totalEntries == 0) {
                        Text(
                            text = "No entries yet today. Tap a button above to start logging!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        if (state.todayMoods.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Mood, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${state.todayMoods.size} mood entries logged")
                            }
                        }
                        if (state.todayCycleEntries.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${state.todayCycleEntries.size} cycle entries logged")
                            }
                        }
                        if (state.todayLogs.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${state.todayLogs.size} daily logs recorded")
                            }
                        }
                    }
                }
            }

            // Insights preview
            if (state.insights.isNotEmpty()) {
                item {
                    SectionCard(title = "Insights & Patterns") {
                        state.insights.take(3).forEach { insight ->
                            InsightPreviewItem(insight)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (state.insights.size > 3) {
                            TextButton(onClick = onNavigateToInsights) {
                                Text("View all ${state.insights.size} insights")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun InsightPreviewItem(insight: InsightPattern) {
    val icon = when (insight.type) {
        PatternType.CYCLE_PREDICTION -> Icons.Default.CalendarMonth
        PatternType.PMS_WARNING -> Icons.Default.Warning
        PatternType.MOOD_TREND -> Icons.Default.TrendingDown
        PatternType.ENERGY_PATTERN -> Icons.Default.BatteryAlert
        PatternType.WORK_STRESS_CORRELATION -> Icons.Default.Work
        PatternType.RECURRING_SYMPTOM -> Icons.Default.Repeat
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                ConfidenceBadge(insight.confidence)
            }
            Text(
                text = insight.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}
