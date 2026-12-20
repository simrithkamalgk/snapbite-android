package com.snapbite.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapbite.app.data.ActivityLevel
import com.snapbite.app.data.BiologicalSex
import com.snapbite.app.data.GoalMode
import com.snapbite.app.data.GoalPace
import com.snapbite.app.data.MacroPreset
import com.snapbite.app.data.NutritionCalculator
import com.snapbite.app.data.UserProfile
import com.snapbite.app.ui.components.SnapCard
import com.snapbite.app.ui.theme.SnapColors
import com.snapbite.app.viewmodel.SnapBiteUiState
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PlanScreen(
    state: SnapBiteUiState,
    onUpdateProfile: (UserProfile) -> Unit,
    onApplyAdaptive: (Int) -> Unit,
    onResetAdaptive: () -> Unit
) {
    val profile = state.profile
    val plan = state.plan
    val checkIn = state.adaptiveCheckIn

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Your Plan", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                "Check your maintenance calories and push your plan safely.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Hero Maintenance -> Daily Target Card
        item {
            SnapCard(containerColor = SnapColors.EmeraldDark) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("DAILY CALORIE TARGET", style = MaterialTheme.typography.labelSmall, color = SnapColors.EmeraldSoft)
                            Text(
                                "${plan.targetCalories} kcal",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = SnapColors.Citrus
                        ) {
                            Text(
                                text = when {
                                    plan.dailyDelta < 0 -> "${plan.dailyDelta} kcal"
                                    plan.dailyDelta > 0 -> "+${plan.dailyDelta} kcal"
                                    else -> "Maintain"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF3A1D00),
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PlanMiniStat("Rest Burn (BMR)", "${plan.bmr} kcal")
                        PlanMiniStat("Maintenance", "${plan.maintenanceCalories} kcal")
                        PlanMiniStat(
                            "Est. Goal",
                            when (val wks = plan.estimatedWeeksToGoal) {
                                null -> "Adjust weight"
                                0 -> "Already there"
                                else -> "$wks wks"
                            }
                        )
                    }
                    plan.projectedGoalDate?.let { d ->
                        if ((plan.estimatedWeeksToGoal ?: 0) > 0) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Projected arrival: ${d.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))} (${String.format(Locale.US, "%+.2f", plan.weeklyChangeKg)} kg/wk)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SnapColors.EmeraldSoft,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Plain-English Adaptive "Push Further" Check-In
        item {
            SnapCard(
                containerColor = if (checkIn.canApply) SnapColors.CitrusSoft.copy(alpha = 0.65f)
                else SnapColors.MintTint
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "SMART PLAN CHECK-IN",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (checkIn.canApply) Color(0xFF92400E) else SnapColors.EmeraldDark,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(checkIn.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        checkIn.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (profile.adaptiveAdjustmentKcal != 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Current fine-tune: ${if (profile.adaptiveAdjustmentKcal > 0) "+" else ""}${profile.adaptiveAdjustmentKcal} kcal/day",
                            style = MaterialTheme.typography.labelMedium,
                            color = SnapColors.EmeraldDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (checkIn.canApply) {
                            Button(
                                onClick = { onApplyAdaptive(checkIn.suggestedAdjustmentKcal) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                val sign = if (checkIn.suggestedAdjustmentKcal > 0) "+" else ""
                                Text("Apply ${sign}${checkIn.suggestedAdjustmentKcal} kcal")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onApplyAdaptive(if (profile.goalMode == GoalMode.GAIN) 100 else -100) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (profile.goalMode == GoalMode.GAIN) "Push +100 kcal" else "Push -100 kcal")
                            }
                        }
                        if (profile.adaptiveAdjustmentKcal != 0) {
                            OutlinedButton(
                                onClick = onResetAdaptive,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Reset")
                            }
                        }
                    }
                }
            }
        }

        // Goal Mode Switcher
        item {
            Text("Choose Your Journey", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalMode.entries.forEach { mode ->
                    val selected = profile.goalMode == mode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onUpdateProfile(
                                    profile.copy(
                                        goalMode = mode,
                                        goalPace = GoalPace.defaultForMode(mode),
                                        adaptiveAdjustmentKcal = 0
                                    )
                                )
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SnapColors.EmeraldSoft else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) SnapColors.Emerald else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(mode.emoji, fontSize = 24.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(mode.shortLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Pace Selector
        if (profile.goalMode != GoalMode.MAINTAIN) {
            item {
                SnapCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Weekly Pace", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        GoalPace.forMode(profile.goalMode).forEach { pace ->
                            val selected = profile.goalPace == pace
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onUpdateProfile(profile.copy(goalPace = pace)) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) SnapColors.CitrusSoft else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) SnapColors.Citrus else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pace.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${if (pace.dailyDeltaKcal > 0) "+" else ""}${pace.dailyDeltaKcal} kcal",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SnapColors.CitrusDeep,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            plan.planNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Macro Split Presets
        item {
            SnapCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Daily Macro Balance", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MacroPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = profile.macroPreset == preset,
                                onClick = { onUpdateProfile(profile.copy(macroPreset = preset)) },
                                label = { Text(preset.label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MacroTargetPill("Protein", "${plan.proteinGrams}g", "${profile.macroPreset.proteinPct}%", SnapColors.Protein)
                        MacroTargetPill("Carbs", "${plan.carbsGrams}g", "${profile.macroPreset.carbsPct}%", SnapColors.Carbs)
                        MacroTargetPill("Fat", "${plan.fatGrams}g", "${profile.macroPreset.fatPct}%", SnapColors.Fat)
                        MacroTargetPill("Fiber", "${plan.fiberGrams}g", "daily", SnapColors.Emerald)
                    }
                }
            }
        }

        // Body & Activity Editor
        item {
            SnapCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Body & Activity Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BiologicalSex.entries.forEach { sex ->
                            FilterChip(
                                selected = profile.sex == sex,
                                onClick = { onUpdateProfile(profile.copy(sex = sex)) },
                                label = { Text(sex.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    SliderStatRow(
                        label = "Age",
                        valueText = "${profile.age} yrs",
                        value = profile.age.toFloat(),
                        range = 16f..80f,
                        onValueChange = { onUpdateProfile(profile.copy(age = it.roundToInt())) }
                    )
                    SliderStatRow(
                        label = "Height",
                        valueText = NutritionCalculator.formatHeight(profile.heightCm, profile.weightUnit),
                        value = profile.heightCm.toFloat(),
                        range = 135f..215f,
                        onValueChange = { onUpdateProfile(profile.copy(heightCm = it.roundToInt().toDouble())) }
                    )
                    SliderStatRow(
                        label = "Current weight",
                        valueText = NutritionCalculator.formatWeight(profile.currentWeightKg, profile.weightUnit),
                        value = profile.currentWeightKg.toFloat(),
                        range = 35f..160f,
                        onValueChange = {
                            onUpdateProfile(profile.copy(currentWeightKg = (it * 2).roundToInt() / 2.0))
                        }
                    )
                    SliderStatRow(
                        label = "Goal weight",
                        valueText = NutritionCalculator.formatWeight(profile.goalWeightKg, profile.weightUnit),
                        value = profile.goalWeightKg.toFloat(),
                        range = 35f..160f,
                        onValueChange = {
                            onUpdateProfile(profile.copy(goalWeightKg = (it * 2).roundToInt() / 2.0))
                        }
                    )
                    SliderStatRow(
                        label = "Daily water goal",
                        valueText = "${profile.dailyWaterTargetGlasses} glasses",
                        value = profile.dailyWaterTargetGlasses.toFloat(),
                        range = 4f..14f,
                        onValueChange = {
                            onUpdateProfile(profile.copy(dailyWaterTargetGlasses = it.roundToInt()))
                        }
                    )
                    Text("Activity Level", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActivityLevel.entries.forEach { level ->
                            FilterChip(
                                selected = profile.activityLevel == level,
                                onClick = { onUpdateProfile(profile.copy(activityLevel = level)) },
                                label = { Text("${level.emoji} ${level.shortLabel}") }
                            )
                        }
                    }
                    Text(
                        "${profile.activityLevel.label}: ${profile.activityLevel.description} (×${profile.activityLevel.multiplier})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanMiniStat(label: String, value: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFA7F3D0))
    }
}

@Composable
private fun MacroTargetPill(label: String, grams: String, pct: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(grams, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        Text(pct, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
