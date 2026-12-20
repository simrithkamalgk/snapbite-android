package com.snapbite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapbite.app.data.ExerciseLog
import com.snapbite.app.data.FoodCategory
import com.snapbite.app.data.MealEntry
import com.snapbite.app.data.MealSlot
import com.snapbite.app.data.NutritionCalculator
import com.snapbite.app.ui.components.AddExerciseSheet
import com.snapbite.app.ui.components.CalorieBudgetRing
import com.snapbite.app.ui.components.FoodThumbnail
import com.snapbite.app.ui.components.MacroProgressBar
import com.snapbite.app.ui.components.MealDetailsSheet
import com.snapbite.app.ui.components.SnapCard
import com.snapbite.app.ui.components.StreakPill
import com.snapbite.app.ui.components.StreakSheet
import com.snapbite.app.ui.components.WaterTrackerCard
import com.snapbite.app.ui.theme.SnapColors
import com.snapbite.app.viewmodel.SnapBiteUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: SnapBiteUiState,
    onShiftDate: (Long) -> Unit,
    onResetToday: () -> Unit,
    onOpenScanner: (MealSlot?) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onSetWater: (Int) -> Unit,
    onAddExercise: (ExerciseLog) -> Unit,
    onDeleteExercise: (String) -> Unit,
    onOpenPlanTab: () -> Unit
) {
    var showStreakSheet by remember { mutableStateOf(false) }
    var showExerciseSheet by remember { mutableStateOf(false) }
    var selectedMeal by remember { mutableStateOf<MealEntry?>(null) }

    val consumed = state.mealsForDay.sumOf { it.calories }
    val burned = state.exercisesForDay.sumOf { it.caloriesBurned }
    val proteinG = state.mealsForDay.sumOf { it.proteinG }
    val carbsG = state.mealsForDay.sumOf { it.carbsG }
    val fatG = state.mealsForDay.sumOf { it.fatG }
    val caloriesLeft = (state.plan.targetCalories + burned) - consumed
    val proteinLeft = (state.plan.proteinGrams - proteinG.roundToInt()).coerceAtLeast(0)

    val coachTip = NutritionCalculator.dailyCoachTip(
        profile = state.profile,
        caloriesLeft = caloriesLeft,
        proteinLeftG = proteinLeft,
        mealsLoggedToday = state.mealsForDay.size,
        streakDays = state.streak.currentStreak
    )

    val today = LocalDate.now()
    val dateLabel = when (state.selectedDate) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        today.plusDays(1) -> "Tomorrow"
        else -> state.selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Streak badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hi, ${state.profile.name.ifBlank { "Friend" }}! ${state.profile.goalMode.emoji}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.profile.goalMode.label}  •  Maintains at ${state.plan.maintenanceCalories} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable(onClick = onOpenPlanTab)
                    )
                }
                StreakPill(
                    streakDays = state.streak.currentStreak,
                    onClick = { showStreakSheet = true }
                )
            }
        }

        // Date switcher pill
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onShiftDate(-1) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
                    }
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onResetToday)
                    )
                    IconButton(
                        onClick = { onShiftDate(1) },
                        enabled = !state.selectedDate.isAfter(today)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
                    }
                }
            }
        }

        // Main Calorie Ring + Simple Math Strip + Macros
        item {
            SnapCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CalorieBudgetRing(
                        consumed = consumed,
                        target = state.plan.targetCalories,
                        burned = burned,
                        goalMode = state.profile.goalMode
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MathColumn("Goal", "${state.plan.targetCalories}", MaterialTheme.colorScheme.onSurface)
                        Text("−", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        MathColumn("Food", "$consumed", SnapColors.CitrusDeep)
                        Text("+", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        MathColumn("Active", "$burned", SnapColors.Emerald)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MacroProgressBar("Protein", proteinG, state.plan.proteinGrams, SnapColors.Protein, Modifier.weight(1f))
                        MacroProgressBar("Carbs", carbsG, state.plan.carbsGrams, SnapColors.Carbs, Modifier.weight(1f))
                        MacroProgressBar("Fat", fatG, state.plan.fatGrams, SnapColors.Fat, Modifier.weight(1f))
                    }
                }
            }
        }

        // Friendly Coach Tip + Instant Scan CTA
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SnapColors.MintTint,
                border = androidx.compose.foundation.BorderStroke(1.dp, SnapColors.Emerald.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SnapColors.Emerald.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SnapColors.Emerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = coachTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = SnapColors.EmeraldDark,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Action Row: Scan Food + Log Activity
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { onOpenScanner(null) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Snap Meal", fontWeight = FontWeight.Bold)
                }
                FilledTonalButton(
                    onClick = { showExerciseSheet = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Activity", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Water Tracker
        item {
            WaterTrackerCard(
                glasses = state.waterForDay,
                target = state.profile.dailyWaterTargetGlasses,
                onAdjust = onSetWater
            )
        }

        // Meals Header
        item {
            Text(
                "Today's Meals",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Meal slots grouped clearly
        MealSlot.entries.forEach { slot ->
            val slotMeals = state.mealsForDay.filter { it.slot == slot }
            item(key = "slot_${slot.name}") {
                MealSlotCard(
                    slot = slot,
                    meals = slotMeals,
                    onAddClick = { onOpenScanner(slot) },
                    onMealClick = { selectedMeal = it },
                    onDeleteMeal = onDeleteMeal
                )
            }
        }

        // Activity log section if any
        if (state.exercisesForDay.isNotEmpty()) {
            item {
                SnapCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Activities Burned (+$burned kcal)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        state.exercisesForDay.forEach { ex ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ex.emoji, fontSize = 20.sp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${ex.minutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    "+${ex.caloriesBurned} kcal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SnapColors.Emerald,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { onDeleteExercise(ex.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete activity",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStreakSheet) {
        StreakSheet(streak = state.streak, onDismiss = { showStreakSheet = false })
    }
    if (showExerciseSheet) {
        AddExerciseSheet(
            dateStr = state.selectedDate.toString(),
            onAdd = onAddExercise,
            onDismiss = { showExerciseSheet = false }
        )
    }
    selectedMeal?.let { meal ->
        MealDetailsSheet(
            meal = meal,
            onDelete = { onDeleteMeal(meal.id) },
            onDismiss = { selectedMeal = null }
        )
    }
}

@Composable
private fun MathColumn(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = valueColor)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MealSlotCard(
    slot: MealSlot,
    meals: List<MealEntry>,
    onAddClick: () -> Unit,
    onMealClick: (MealEntry) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val subtotal = meals.sumOf { it.calories }
    SnapCard {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(slot.emoji, fontSize = 22.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(slot.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (meals.isEmpty()) "Tap + to snap or add" else "$subtotal kcal logged",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SnapColors.EmeraldSoft)
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = "Add ${slot.label}",
                        tint = SnapColors.EmeraldDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (meals.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                meals.forEach { meal ->
                    val cat = meal.items.firstOrNull()?.category ?: FoodCategory.EVERYDAY
                    val diet = meal.items.firstOrNull()?.dietType
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onMealClick(meal) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodThumbnail(
                                emoji = meal.emoji,
                                category = cat,
                                dietType = diet,
                                photoPath = meal.photoPath,
                                size = 46.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        meal.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (meal.isGeminiScanned) {
                                        Spacer(Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = SnapColors.EmeraldSoft
                                        ) {
                                            Text(
                                                "AI",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SnapColors.EmeraldDark,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    "P ${meal.proteinG.toInt()}g  •  C ${meal.carbsG.toInt()}g  •  F ${meal.fatG.toInt()}g",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${meal.calories}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                " kcal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(
                                onClick = { onDeleteMeal(meal.id) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove meal",
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
