package com.snapbite.app.data

import java.time.LocalDate

enum class BiologicalSex(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class ActivityLevel(
    val label: String,
    val shortLabel: String,
    val description: String,
    val multiplier: Double,
    val emoji: String
) {
    SEDENTARY("Mostly sitting", "Desk", "Little or no exercise", 1.2, "🪑"),
    LIGHT("Lightly active", "Light", "Walks or workout 1–3 days/wk", 1.375, "🚶"),
    MODERATE("Active", "Active", "Workout 3–5 days/wk", 1.55, "🏃"),
    VERY_ACTIVE("Very active", "Hard", "Hard training 6–7 days/wk", 1.725, "🔥"),
    ATHLETE("Extra active", "Athlete", "Physical job or 2×/day training", 1.9, "⚡")
}

enum class GoalMode(
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val emoji: String
) {
    LOSE("Lose Weight", "Lose", "Burn fat steadily without feeling starved", "🎯"),
    MAINTAIN("Maintain", "Maintain", "Stay right at your current healthy weight", "⚖️"),
    GAIN("Gain Weight", "Gain", "Build lean muscle and healthy weight", "💪")
}

enum class GoalPace(
    val label: String,
    val dailyDeltaKcal: Int,
    val weeklyKg: Double,
    val mode: GoalMode
) {
    LOSE_GENTLE("Gentle (-0.25 kg/wk)", -250, -0.25, GoalMode.LOSE),
    LOSE_STEADY("Steady (-0.5 kg/wk)", -500, -0.5, GoalMode.LOSE),
    LOSE_FOCUSED("Focused (-0.75 kg/wk)", -750, -0.75, GoalMode.LOSE),
    MAINTAIN("Maintain (0 kg/wk)", 0, 0.0, GoalMode.MAINTAIN),
    GAIN_LEAN("Lean Gain (+0.25 kg/wk)", 250, 0.25, GoalMode.GAIN),
    GAIN_STEADY("Steady Gain (+0.4 kg/wk)", 400, 0.4, GoalMode.GAIN),
    GAIN_BULK("Power Bulk (+0.55 kg/wk)", 550, 0.55, GoalMode.GAIN);

    companion object {
        fun forMode(mode: GoalMode): List<GoalPace> = entries.filter { it.mode == mode }
        fun defaultForMode(mode: GoalMode): GoalPace = when (mode) {
            GoalMode.LOSE -> LOSE_STEADY
            GoalMode.MAINTAIN -> MAINTAIN
            GoalMode.GAIN -> GAIN_LEAN
        }
    }
}

enum class MacroPreset(
    val label: String,
    val proteinPct: Int,
    val carbsPct: Int,
    val fatPct: Int
) {
    BALANCED("Balanced", 30, 40, 30),
    HIGH_PROTEIN("High Protein", 35, 35, 30),
    LOWER_CARB("Lower Carb", 35, 25, 40),
    ENERGY_CARB("High Energy", 25, 50, 25)
}

enum class MealSlot(val label: String, val emoji: String, val suggestedHourRange: IntRange) {
    BREAKFAST("Breakfast", "🌅", 5..10),
    LUNCH("Lunch", "☀️", 11..15),
    SNACK("Snack", "🍎", 16..18),
    DINNER("Dinner", "🌙", 19..23);

    companion object {
        fun suggestedForHour(hour: Int): MealSlot = when (hour) {
            in 4..10 -> BREAKFAST
            in 11..15 -> LUNCH
            in 16..18 -> SNACK
            else -> DINNER
        }
    }
}

enum class WeightUnit(val label: String, val shortLabel: String) {
    METRIC("Metric (kg, cm)", "kg"),
    IMPERIAL("Imperial (lb, ft)", "lb")
}

data class UserProfile(
    val name: String = "Friend",
    val age: Int = 28,
    val sex: BiologicalSex = BiologicalSex.MALE,
    val heightCm: Double = 172.0,
    val currentWeightKg: Double = 76.0,
    val goalWeightKg: Double = 70.0,
    val activityLevel: ActivityLevel = ActivityLevel.LIGHT,
    val goalMode: GoalMode = GoalMode.LOSE,
    val goalPace: GoalPace = GoalPace.LOSE_STEADY,
    val macroPreset: MacroPreset = MacroPreset.HIGH_PROTEIN,
    val dailyWaterTargetGlasses: Int = 8,
    val adaptiveAdjustmentKcal: Int = 0,
    val weightUnit: WeightUnit = WeightUnit.METRIC
)

data class CaloriePlan(
    val bmr: Int,
    val maintenanceCalories: Int,
    val rawTargetCalories: Int,
    val targetCalories: Int,
    val safetyFloorApplied: Boolean,
    val dailyDelta: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val fiberGrams: Int,
    val estimatedWeeksToGoal: Int?,
    val projectedGoalDate: LocalDate?,
    val weeklyChangeKg: Double,
    val planNote: String
)

enum class DietType(val label: String) {
    VEG("Veg"),
    EGG("Egg"),
    NON_VEG("Non-Veg")
}

enum class FoodCategory(val label: String, val emoji: String) {
    SOUTH_INDIAN("South Indian", "🥞"),
    NORTH_INDIAN("North Indian", "🍛"),
    PROTEIN("Protein", "🍗"),
    EVERYDAY("Everyday", "🍚"),
    FRUITS("Fruits", "🍎"),
    SNACKS_DRINKS("Snacks & Drinks", "☕")
}

data class FoodCatalogItem(
    val id: String,
    val name: String,
    val emoji: String,
    val category: FoodCategory,
    val dietType: DietType,
    val unitName: String,
    val unitPlural: String = "${unitName}s",
    val gramsPerUnit: Int,
    val caloriesPerUnit: Int,
    val proteinPerUnit: Double,
    val carbsPerUnit: Double,
    val fatPerUnit: Double,
    val fiberPerUnit: Double,
    val sugarPerUnit: Double = 0.0,
    val sodiumMgPerUnit: Int = 0,
    val healthTag: String = "Balanced",
    val tip: String = "",
    val keywords: List<String> = emptyList()
) {
    fun toScaledMealItem(units: Double): MealItem {
        val safeUnits = units.coerceAtLeast(0.1)
        val labelCount = if (safeUnits % 1.0 == 0.0) safeUnits.toInt().toString()
        else String.format(java.util.Locale.US, "%.1f", safeUnits)
        val unitLabel = if (safeUnits == 1.0) unitName else unitPlural
        return MealItem(
            id = java.util.UUID.randomUUID().toString(),
            name = name,
            portionDescription = "$labelCount $unitLabel",
            grams = (gramsPerUnit * safeUnits).toInt().coerceAtLeast(1),
            calories = (caloriesPerUnit * safeUnits).toInt().coerceAtLeast(0),
            proteinG = proteinPerUnit * safeUnits,
            carbsG = carbsPerUnit * safeUnits,
            fatG = fatPerUnit * safeUnits,
            fiberG = fiberPerUnit * safeUnits,
            sugarG = sugarPerUnit * safeUnits,
            sodiumMg = (sodiumMgPerUnit * safeUnits).toInt().coerceAtLeast(0),
            emoji = emoji,
            dietType = dietType,
            category = category
        )
    }

    fun toScaledMealItemByGrams(grams: Int): MealItem {
        val safeGrams = grams.coerceAtLeast(5)
        val factor = safeGrams.toDouble() / gramsPerUnit.coerceAtLeast(1).toDouble()
        return MealItem(
            id = java.util.UUID.randomUUID().toString(),
            name = name,
            portionDescription = "${safeGrams} g",
            grams = safeGrams,
            calories = (caloriesPerUnit * factor).toInt().coerceAtLeast(0),
            proteinG = proteinPerUnit * factor,
            carbsG = carbsPerUnit * factor,
            fatG = fatPerUnit * factor,
            fiberG = fiberPerUnit * factor,
            sugarG = sugarPerUnit * factor,
            sodiumMg = (sodiumMgPerUnit * factor).toInt().coerceAtLeast(0),
            emoji = emoji,
            dietType = dietType,
            category = category
        )
    }
}

data class MealItem(
    val id: String,
    val name: String,
    val portionDescription: String,
    val grams: Int,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double = 0.0,
    val sugarG: Double = 0.0,
    val sodiumMg: Int = 0,
    val emoji: String = "🍽️",
    val dietType: DietType = DietType.VEG,
    val category: FoodCategory = FoodCategory.EVERYDAY
)

data class MealEntry(
    val id: String,
    val date: String, // ISO-8601 yyyy-MM-dd
    val slot: MealSlot,
    val name: String,
    val emoji: String = "🍽️",
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val sugarG: Double = 0.0,
    val sodiumMg: Int = 0,
    val healthTag: String = "Balanced",
    val coachTip: String = "",
    val confidence: String = "High",
    val portionMultiplier: Double = 1.0,
    val isGeminiScanned: Boolean = false,
    val photoPath: String? = null,
    val items: List<MealItem> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class WeightLog(
    val date: String,
    val weightKg: Double,
    val note: String = ""
)

data class ExerciseLog(
    val id: String,
    val date: String,
    val name: String,
    val emoji: String,
    val minutes: Int,
    val caloriesBurned: Int
)

data class StreakInfo(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalDaysLogged: Int,
    val totalScans: Int,
    val freezeTokensAvailable: Int,
    val last7Days: List<DayActivity>
)

data class DayActivity(
    val date: LocalDate,
    val dayLetter: String,
    val loggedMeals: Boolean,
    val caloriesIn: Int,
    val hitTarget: Boolean,
    val usedFreeze: Boolean = false
)

data class BadgeInfo(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class AdaptiveCheckIn(
    val title: String,
    val message: String,
    val suggestedAdjustmentKcal: Int,
    val canApply: Boolean,
    val actualWeeklyKg: Double?,
    val expectedWeeklyKg: Double
)

data class ScanDraft(
    val mealName: String,
    val emoji: String,
    val healthTag: String,
    val coachTip: String,
    val confidence: String,
    val isDemo: Boolean,
    val photoPath: String? = null,
    val items: List<MealItem>
) {
    fun scaledTotals(multiplier: Double): MacroTotals {
        val cals = items.sumOf { (it.calories * multiplier).toInt() }
        val p = items.sumOf { it.proteinG * multiplier }
        val c = items.sumOf { it.carbsG * multiplier }
        val f = items.sumOf { it.fatG * multiplier }
        val fib = items.sumOf { it.fiberG * multiplier }
        val sug = items.sumOf { it.sugarG * multiplier }
        val sod = items.sumOf { (it.sodiumMg * multiplier).toInt() }
        return MacroTotals(cals, p, c, f, fib, sug, sod)
    }
}

data class MacroTotals(
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val sugarG: Double = 0.0,
    val sodiumMg: Int = 0
)

data class AppSettings(
    val geminiApiKey: String = "",
    val geminiModel: String = "gemini-3.6-flash",
    val demoModeEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val breakfastReminderEnabled: Boolean = true,
    val waterReminderEnabled: Boolean = true,
    val weighInReminderEnabled: Boolean = true
) {
    val hasValidKey: Boolean get() = geminiApiKey.trim().length >= 16
}
