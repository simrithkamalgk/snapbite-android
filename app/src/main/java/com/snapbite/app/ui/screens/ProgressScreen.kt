package com.snapbite.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapbite.app.data.NutritionCalculator
import com.snapbite.app.ui.components.SnapCard
import com.snapbite.app.ui.components.WeeklyCalorieBarChart
import com.snapbite.app.ui.components.WeightLineChart
import com.snapbite.app.ui.theme.SnapColors
import com.snapbite.app.viewmodel.SnapBiteUiState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    state: SnapBiteUiState,
    onLogWeight: (Double, String) -> Unit
) {
    var showWeightDialog by remember { mutableStateOf(false) }

    val loggedDays = state.streak.last7Days.filter { it.loggedMeals }
    val avgCalories = if (loggedDays.isNotEmpty()) {
        loggedDays.sumOf { it.caloriesIn } / loggedDays.size
    } else 0
    val weeklyNetVsMaint = loggedDays.sumOf { it.caloriesIn - state.plan.maintenanceCalories }
    val estWeeklyKgChange = weeklyNetVsMaint / 7700.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Progress & Streaks", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                "Small daily wins add up fast — celebrate every step!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Streak Hero Card
        item {
            SnapCard(containerColor = SnapColors.CitrusSoft) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(SnapColors.Citrus),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔥", fontSize = 30.sp)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${state.streak.currentStreak}-Day Streak",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF7C2D12)
                            )
                            Text(
                                "Best: ${state.streak.bestStreak} days  •  ${state.streak.totalScans} AI scans  •  ${state.streak.freezeTokensAvailable} Freeze",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF9A3412)
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        state.streak.last7Days.forEach { day ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                day.loggedMeals -> SnapColors.CitrusDeep
                                                day.usedFreeze -> SnapColors.Water
                                                else -> Color.White.copy(alpha = 0.7f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        when {
                                            day.loggedMeals -> "🔥"
                                            day.usedFreeze -> "❄️"
                                            else -> ""
                                        },
                                        fontSize = 15.sp
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    day.dayLetter,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7C2D12)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Weight Trend Card
        item {
            SnapCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Weight Journey", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Current: ${NutritionCalculator.formatWeight(state.profile.currentWeightKg, state.profile.weightUnit)}  →  Goal: ${NutritionCalculator.formatWeight(state.profile.goalWeightKg, state.profile.weightUnit)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { showWeightDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Log")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    WeightLineChart(
                        logs = state.weights,
                        goalWeightKg = state.profile.goalWeightKg
                    )
                }
            }
        }

        // 7-Day Calorie Balance Chart
        item {
            SnapCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Last 7 Days vs Target", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Green = right on target (±15%). Dashed line = ${state.plan.targetCalories} kcal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    WeeklyCalorieBarChart(
                        days = state.streak.last7Days,
                        targetCalories = state.plan.targetCalories,
                        maintenanceCalories = state.plan.maintenanceCalories
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryMini("Avg / Day", "$avgCalories kcal")
                        SummaryMini("Maintenance", "${state.plan.maintenanceCalories} kcal")
                        SummaryMini(
                            "Est. Shift",
                            String.format(Locale.US, "%+.2f kg", estWeeklyKgChange)
                        )
                    }
                }
            }
        }

        // Milestone Badges Grid
        item {
            val unlockedCount = state.badges.count { it.unlocked }
            Text(
                "Badges ($unlockedCount/${state.badges.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        state.badges.chunked(2).forEach { pair ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { badge ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .alpha(if (badge.unlocked) 1f else 0.6f),
                            shape = RoundedCornerShape(18.dp),
                            color = if (badge.unlocked) SnapColors.MintTint
                            else MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(
                                if (badge.unlocked) 1.5.dp else 1.dp,
                                if (badge.unlocked) SnapColors.Emerald else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(badge.emoji, fontSize = 30.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    badge.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    badge.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (badge.unlocked) SnapColors.Emerald else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        if (badge.unlocked) "Unlocked!" else badge.progressLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (badge.unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    if (showWeightDialog) {
        LogWeightDialog(
            currentKg = state.profile.currentWeightKg,
            onSave = { kg, note ->
                onLogWeight(kg, note)
                showWeightDialog = false
            },
            onDismiss = { showWeightDialog = false }
        )
    }
}

@Composable
private fun SummaryMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LogWeightDialog(
    currentKg: Double,
    onSave: (Double, String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf(String.format(Locale.US, "%.1f", currentKg)) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Today's Weight", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("e.g., Morning before breakfast") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kg = input.toDoubleOrNull()
                    if (kg != null && kg in 25.0..250.0) {
                        onSave((kg * 10).roundToInt() / 10.0, note.trim())
                    }
                }
            ) {
                Text("Save Weight")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
