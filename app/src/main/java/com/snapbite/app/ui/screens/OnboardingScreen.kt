package com.snapbite.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapbite.app.data.ActivityLevel
import com.snapbite.app.data.BiologicalSex
import com.snapbite.app.data.GoalMode
import com.snapbite.app.data.GoalPace
import com.snapbite.app.data.NutritionCalculator
import com.snapbite.app.data.UserProfile
import com.snapbite.app.ui.components.SnapCard
import com.snapbite.app.ui.theme.SnapColors
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    onFinish: (UserProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var profile by remember { mutableStateOf(initialProfile) }
    val plan = remember(profile) { NutritionCalculator.buildPlan(profile) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(SnapColors.MintTint, MaterialTheme.colorScheme.background)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top progress bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 0) {
                IconButton(onClick = { step-- }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            } else {
                Spacer(Modifier.width(48.dp))
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                if (idx <= step) SnapColors.Emerald
                                else SnapColors.Emerald.copy(alpha = 0.18f)
                            )
                    )
                }
            }
            TextButton(onClick = { onFinish(profile) }) {
                Text("Skip")
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            when (step) {
                0 -> WelcomeStep(
                    profile = profile,
                    onChange = { profile = it }
                )
                1 -> BodyStatsStep(
                    profile = profile,
                    onChange = { profile = it }
                )
                else -> ReadyStep(
                    profile = profile,
                    plan = plan,
                    onPaceChange = { profile = profile.copy(goalPace = it) }
                )
            }
            Spacer(Modifier.height(24.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = {
                    if (step < 2) step++ else onFinish(profile)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (step < 2) "Continue" else "Start My Journey",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    if (step < 2) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun WelcomeStep(profile: UserProfile, onChange: (UserProfile) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(SnapColors.Emerald),
            contentAlignment = Alignment.Center
        ) {
            Text("📸", fontSize = 40.sp)
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Meet SnapBite",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Snap a photo of any meal, let Gemini count the calories, and watch your streak grow.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(
            value = profile.name,
            onValueChange = { onChange(profile.copy(name = it)) },
            label = { Text("What should we call you?") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Text(
            "What is your main goal?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        GoalMode.entries.forEach { mode ->
            val selected = profile.goalMode == mode
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        onChange(
                            profile.copy(
                                goalMode = mode,
                                goalPace = GoalPace.defaultForMode(mode),
                                adaptiveAdjustmentKcal = 0
                            )
                        )
                    },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) SnapColors.EmeraldSoft.copy(alpha = 0.7f)
                else MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) SnapColors.Emerald else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(mode.emoji, fontSize = 28.sp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mode.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            mode.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selected) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = SnapColors.Emerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyStatsStep(profile: UserProfile, onChange: (UserProfile) -> Unit) {
    Column {
        Text(
            "A few quick numbers",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            "We use these only on your phone to calculate your exact maintenance calories.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BiologicalSex.entries.forEach { sex ->
                FilterChip(
                    selected = profile.sex == sex,
                    onClick = { onChange(profile.copy(sex = sex)) },
                    label = { Text(sex.label) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        SnapCard {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SliderStatRow(
                    label = "Age",
                    valueText = "${profile.age} yrs",
                    value = profile.age.toFloat(),
                    range = 16f..80f,
                    onValueChange = { onChange(profile.copy(age = it.roundToInt())) }
                )
                SliderStatRow(
                    label = "Height",
                    valueText = "${profile.heightCm.roundToInt()} cm",
                    value = profile.heightCm.toFloat(),
                    range = 135f..215f,
                    onValueChange = { onChange(profile.copy(heightCm = it.roundToInt().toDouble())) }
                )
                SliderStatRow(
                    label = "Current weight",
                    valueText = String.format(Locale.US, "%.1f kg", profile.currentWeightKg),
                    value = profile.currentWeightKg.toFloat(),
                    range = 35f..160f,
                    onValueChange = {
                        val w = (it * 2).roundToInt() / 2.0
                        onChange(profile.copy(currentWeightKg = w))
                    }
                )
                if (profile.goalMode != GoalMode.MAINTAIN) {
                    SliderStatRow(
                        label = "Goal weight",
                        valueText = String.format(Locale.US, "%.1f kg", profile.goalWeightKg),
                        value = profile.goalWeightKg.toFloat(),
                        range = 35f..160f,
                        onValueChange = {
                            val w = (it * 2).roundToInt() / 2.0
                            onChange(profile.copy(goalWeightKg = w))
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("How active are you normally?", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        ActivityLevel.entries.forEach { level ->
            val selected = profile.activityLevel == level
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onChange(profile.copy(activityLevel = level)) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) SnapColors.EmeraldSoft.copy(alpha = 0.65f)
                else MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) SnapColors.Emerald else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(level.emoji, fontSize = 22.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(level.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            level.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadyStep(
    profile: UserProfile,
    plan: com.snapbite.app.data.CaloriePlan,
    onPaceChange: (GoalPace) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Your custom plan is ready! 🎉", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "Here's your maintenance level and daily target — simple and clear.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))
        SnapCard(containerColor = SnapColors.EmeraldDark) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("YOUR DAILY TARGET", style = MaterialTheme.typography.labelSmall, color = SnapColors.EmeraldSoft)
                Text(
                    "${plan.targetCalories}",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 48.sp),
                    color = Color.White
                )
                Text("calories per day", style = MaterialTheme.typography.bodyMedium, color = SnapColors.EmeraldSoft)
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MetricChipDark("Rest Burn", "${plan.bmr} kcal")
                    MetricChipDark("Maintenance", "${plan.maintenanceCalories} kcal")
                    MetricChipDark(
                        "Daily Shift",
                        if (plan.dailyDelta == 0) "0 kcal" else "${if (plan.dailyDelta > 0) "+" else ""}${plan.dailyDelta}"
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (profile.goalMode != GoalMode.MAINTAIN) {
            Text(
                "Pick your pace",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            GoalPace.forMode(profile.goalMode).forEach { pace ->
                val selected = profile.goalPace == pace
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPaceChange(pace) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) SnapColors.CitrusSoft else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) SnapColors.Citrus else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(pace.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "${if (pace.dailyDeltaKcal > 0) "+" else ""}${pace.dailyDeltaKcal} kcal/d",
                            style = MaterialTheme.typography.labelMedium,
                            color = SnapColors.CitrusDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SnapColors.MintTint,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                plan.planNote,
                style = MaterialTheme.typography.bodySmall,
                color = SnapColors.EmeraldDark,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@Composable
private fun MetricChipDark(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFA7F3D0))
    }
}

@Composable
fun SliderStatRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(
                valueText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onValueChange, valueRange = range)
    }
}
