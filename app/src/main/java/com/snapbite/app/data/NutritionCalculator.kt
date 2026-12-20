package com.snapbite.app.data

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object NutritionCalculator {

    private const val KCAL_PER_KG = 7700.0
    private const val MIN_SAFE_CALORIES_FEMALE = 1200
    private const val MIN_SAFE_CALORIES_MALE = 1500
    private const val MAX_CALORIES = 5000

    /**
     * Mifflin-St Jeor equation for Basal Metabolic Rate (calories burned at rest).
     */
    fun calculateBmr(profile: UserProfile): Int {
        val base = (10.0 * profile.currentWeightKg) +
            (6.25 * profile.heightCm) -
            (5.0 * profile.age)
        val sexAdjusted = when (profile.sex) {
            BiologicalSex.MALE -> base + 5.0
            BiologicalSex.FEMALE -> base - 161.0
        }
        return sexAdjusted.roundToInt().coerceAtLeast(900)
    }

    /**
     * Maintenance Calories (TDEE) = BMR * Activity Multiplier.
     */
    fun calculateMaintenanceCalories(profile: UserProfile): Int {
        val bmr = calculateBmr(profile)
        return (bmr * profile.activityLevel.multiplier).roundToInt()
    }

    /**
     * Builds the full daily calorie, macro, safety-floor, and projection plan.
     */
    fun buildPlan(profile: UserProfile, today: LocalDate = LocalDate.now()): CaloriePlan {
        val bmr = calculateBmr(profile)
        val maintenance = calculateMaintenanceCalories(profile)
        val paceDelta = profile.goalPace.dailyDeltaKcal
        val rawTarget = maintenance + paceDelta + profile.adaptiveAdjustmentKcal
        val safetyFloor = when (profile.sex) {
            BiologicalSex.FEMALE -> MIN_SAFE_CALORIES_FEMALE
            BiologicalSex.MALE -> MIN_SAFE_CALORIES_MALE
        }
        val clamped = rawTarget.coerceIn(safetyFloor, MAX_CALORIES)
        val safetyApplied = rawTarget < safetyFloor

        val actualDelta = clamped - maintenance
        val weeklyChangeKg = (actualDelta * 7.0) / KCAL_PER_KG

        val proteinG = ((clamped * (profile.macroPreset.proteinPct / 100.0)) / 4.0).roundToInt()
        val fatG = ((clamped * (profile.macroPreset.fatPct / 100.0)) / 9.0).roundToInt()
        val remainingCals = (clamped - proteinG * 4 - fatG * 9).coerceAtLeast(0)
        val carbsG = (remainingCals / 4.0).roundToInt()
        val fiberG = ((clamped / 1000.0) * 14.0).roundToInt().coerceIn(22, 45)

        val weightDiffKg = profile.goalWeightKg - profile.currentWeightKg
        val estimatedWeeks: Int?
        val projectedDate: LocalDate?
        val planNote: String

        when {
            profile.goalMode == GoalMode.MAINTAIN || abs(weightDiffKg) < 0.3 -> {
                estimatedWeeks = 0
                projectedDate = today
                planNote = "You're targeting maintenance to stay balanced and energized."
            }
            profile.goalMode == GoalMode.LOSE && weightDiffKg < 0 && actualDelta < 0 -> {
                val kcalNeeded = abs(weightDiffKg) * KCAL_PER_KG
                val days = (kcalNeeded / abs(actualDelta)).roundToInt().coerceAtLeast(7)
                estimatedWeeks = (days / 7.0).roundToInt().coerceAtLeast(1)
                projectedDate = today.plusDays(days.toLong())
                planNote = if (safetyApplied) {
                    "We set a safe floor of $safetyFloor kcal/day so you lose weight without feeling drained."
                } else {
                    "Eating ${abs(actualDelta)} kcal below maintenance keeps you on a steady downward pace."
                }
            }
            profile.goalMode == GoalMode.GAIN && weightDiffKg > 0 && actualDelta > 0 -> {
                val kcalNeeded = weightDiffKg * KCAL_PER_KG
                val days = (kcalNeeded / actualDelta).roundToInt().coerceAtLeast(7)
                estimatedWeeks = (days / 7.0).roundToInt().coerceAtLeast(1)
                projectedDate = today.plusDays(days.toLong())
                planNote = "Eating $actualDelta kcal above maintenance fuels steady muscle and weight gain."
            }
            else -> {
                estimatedWeeks = null
                projectedDate = null
                planNote = if (profile.goalMode == GoalMode.LOSE) {
                    "Tip: Set your goal weight below your current weight to see a timeline."
                } else {
                    "Tip: Set your goal weight above your current weight to see a timeline."
                }
            }
        }

        return CaloriePlan(
            bmr = bmr,
            maintenanceCalories = maintenance,
            rawTargetCalories = rawTarget,
            targetCalories = clamped,
            safetyFloorApplied = safetyApplied,
            dailyDelta = actualDelta,
            proteinGrams = proteinG,
            carbsGrams = carbsG,
            fatGrams = fatG,
            fiberGrams = fiberG,
            estimatedWeeksToGoal = estimatedWeeks,
            projectedGoalDate = projectedDate,
            weeklyChangeKg = weeklyChangeKg,
            planNote = planNote
        )
    }

    /**
     * Evaluates recent logged weights against the expected pace and suggests pushing
     * the plan slightly further (or easing up) when needed.
     */
    fun computeAdaptiveCheckIn(
        profile: UserProfile,
        plan: CaloriePlan,
        weightLogs: List<WeightLog>
    ): AdaptiveCheckIn {
        val sorted = weightLogs.sortedBy { it.date }
        val expectedWeekly = plan.weeklyChangeKg
        if (sorted.size < 2) {
            return AdaptiveCheckIn(
                title = "Keep logging to unlock smart adjustments",
                message = "Log your weight a couple of times over 1–2 weeks and we'll automatically check if your target calories need a nudge.",
                suggestedAdjustmentKcal = 0,
                canApply = false,
                actualWeeklyKg = null,
                expectedWeeklyKg = expectedWeekly
            )
        }

        val latest = sorted.last()
        val earliest = sorted.first()
        val d1 = runCatching { LocalDate.parse(earliest.date) }.getOrNull()
        val d2 = runCatching { LocalDate.parse(latest.date) }.getOrNull()
        val daysBetween = if (d1 != null && d2 != null) {
            (d2.toEpochDay() - d1.toEpochDay()).coerceAtLeast(1)
        } else {
            7L
        }

        val actualWeeklyKg = ((latest.weightKg - earliest.weightKg) / daysBetween.toDouble()) * 7.0
        val formattedActual = String.format(Locale.US, "%+.2f kg/wk", actualWeeklyKg)

        return when (profile.goalMode) {
            GoalMode.LOSE -> when {
                actualWeeklyKg > -0.15 && plan.targetCalories > 1350 -> AdaptiveCheckIn(
                    title = "Progress looks slow — push slightly further?",
                    message = "Your trend is $formattedActual. Lowering daily calories by 100 kcal can restart steady fat loss.",
                    suggestedAdjustmentKcal = -100,
                    canApply = true,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
                actualWeeklyKg < -0.95 -> AdaptiveCheckIn(
                    title = "Losing fast — protect your energy!",
                    message = "Your trend is $formattedActual. Adding 100 kcal/day helps keep muscle and prevents burnout.",
                    suggestedAdjustmentKcal = 100,
                    canApply = true,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
                else -> AdaptiveCheckIn(
                    title = "Right on track! 🎯",
                    message = "Your weight trend ($formattedActual) matches your plan. Keep your streak rolling!",
                    suggestedAdjustmentKcal = 0,
                    canApply = false,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
            }
            GoalMode.GAIN -> when {
                actualWeeklyKg < 0.12 -> AdaptiveCheckIn(
                    title = "Ready to push calories up a bit?",
                    message = "Your trend is $formattedActual. Adding 150 kcal/day helps fuel steady lean weight gain.",
                    suggestedAdjustmentKcal = 150,
                    canApply = true,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
                actualWeeklyKg > 0.7 -> AdaptiveCheckIn(
                    title = "Gaining faster than planned",
                    message = "Your trend is $formattedActual. Dialing back 100 kcal/day keeps gains lean.",
                    suggestedAdjustmentKcal = -100,
                    canApply = true,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
                else -> AdaptiveCheckIn(
                    title = "Great lean gain pace! 💪",
                    message = "Your weight trend ($formattedActual) is right in the sweet spot.",
                    suggestedAdjustmentKcal = 0,
                    canApply = false,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
            }
            GoalMode.MAINTAIN -> when {
                actualWeeklyKg > 0.3 -> AdaptiveCheckIn(
                    title = "Trending slightly above maintenance",
                    message = "Your trend is $formattedActual. Trimming 100 kcal/day helps hold steady.",
                    suggestedAdjustmentKcal = -100,
                    canApply = true,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
                actualWeeklyKg < -0.3 -> AdaptiveCheckIn(
                    title = "Trending slightly below maintenance",
                    message = "Your trend is $formattedActual. Adding 100 kcal/day keeps your weight steady.",
                    suggestedAdjustmentKcal = 100,
                    canApply = true,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
                else -> AdaptiveCheckIn(
                    title = "Locked at maintenance ⚖️",
                    message = "Your trend ($formattedActual) is super stable. Nice consistency!",
                    suggestedAdjustmentKcal = 0,
                    canApply = false,
                    actualWeeklyKg = actualWeeklyKg,
                    expectedWeeklyKg = expectedWeekly
                )
            }
        }
    }

    /**
     * Calculates current streak, best streak, freeze protection (1 free pass per 7 days logged),
     * and last 7 days activity breakdown.
     */
    fun calculateStreak(
        meals: List<MealEntry>,
        targetCalories: Int,
        today: LocalDate = LocalDate.now()
    ): StreakInfo {
        val caloriesByDate = meals.groupBy { it.date }
            .mapValues { entry -> entry.value.sumOf { it.calories } }
        val loggedDates = caloriesByDate.keys.mapNotNull {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }.toSet()
        val totalScans = meals.count { it.isGeminiScanned }

        val freezeEarnedTotal = loggedDates.size / 7
        var freezeRemaining = freezeEarnedTotal.coerceAtMost(2)

        // Current streak (today doesn't break it if user hasn't logged breakfast yet)
        var currentStreak = 0
        var cursor = if (today in loggedDates) today else today.minusDays(1)
        val frozenDates = mutableSetOf<LocalDate>()
        var freezableBudget = freezeRemaining
        while (true) {
            if (cursor in loggedDates) {
                currentStreak++
                cursor = cursor.minusDays(1)
            } else if (freezableBudget > 0 && currentStreak >= 1 && cursor.minusDays(1) in loggedDates) {
                // One grace day keeps the streak exciting & forgiving for real life!
                frozenDates.add(cursor)
                freezableBudget--
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }
        freezeRemaining = freezableBudget

        // Best streak
        var bestStreak = 0
        if (loggedDates.isNotEmpty()) {
            val sortedDates = loggedDates.sorted()
            var run = 1
            bestStreak = 1
            for (i in 1 until sortedDates.size) {
                if (sortedDates[i] == sortedDates[i - 1].plusDays(1)) {
                    run++
                } else {
                    run = 1
                }
                if (run > bestStreak) bestStreak = run
            }
        }
        if (currentStreak > bestStreak) bestStreak = currentStreak

        val last7 = (6 downTo 0).map { offset ->
            val d = today.minusDays(offset.toLong())
            val key = d.toString()
            val cals = caloriesByDate[key] ?: 0
            val logged = cals > 0
            val hit = logged && abs(cals - targetCalories) <= (targetCalories * 0.15).roundToInt()
            DayActivity(
                date = d,
                dayLetter = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).take(1),
                loggedMeals = logged,
                caloriesIn = cals,
                hitTarget = hit,
                usedFreeze = d in frozenDates
            )
        }

        return StreakInfo(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            totalDaysLogged = loggedDates.size,
            totalScans = totalScans,
            freezeTokensAvailable = freezeRemaining,
            last7Days = last7
        )
    }

    fun calculateBadges(
        streak: StreakInfo,
        meals: List<MealEntry>,
        plan: CaloriePlan,
        waterToday: Int,
        waterTarget: Int,
        profile: UserProfile
    ): List<BadgeInfo> {
        val todayStr = LocalDate.now().toString()
        val todayProtein = meals.filter { it.date == todayStr }.sumOf { it.proteinG }.roundToInt()
        val hitDays = streak.last7Days.count { it.hitTarget }
        val startToGoal = abs(profile.currentWeightKg - profile.goalWeightKg)

        return listOf(
            BadgeInfo(
                id = "first_snap",
                title = "First Snap",
                description = "Scan your very first meal",
                emoji = "📸",
                unlocked = streak.totalScans >= 1,
                progressLabel = "${streak.totalScans.coerceAtMost(1)}/1"
            ),
            BadgeInfo(
                id = "spark_3",
                title = "3-Day Spark",
                description = "Keep a 3-day logging streak",
                emoji = "✨",
                unlocked = streak.bestStreak >= 3,
                progressLabel = "${streak.bestStreak.coerceAtMost(3)}/3"
            ),
            BadgeInfo(
                id = "fire_7",
                title = "7-Day Flame",
                description = "Log meals 7 days in a row",
                emoji = "🔥",
                unlocked = streak.bestStreak >= 7,
                progressLabel = "${streak.bestStreak.coerceAtMost(7)}/7"
            ),
            BadgeInfo(
                id = "scanner_10",
                title = "Smart Scanner",
                description = "Scan 10 meals with Gemini AI",
                emoji = "🤖",
                unlocked = streak.totalScans >= 10,
                progressLabel = "${streak.totalScans.coerceAtMost(10)}/10"
            ),
            BadgeInfo(
                id = "protein_pro",
                title = "Protein Pro",
                description = "Hit today's protein target",
                emoji = "💪",
                unlocked = plan.proteinGrams > 0 && todayProtein >= plan.proteinGrams,
                progressLabel = "${todayProtein}g/${plan.proteinGrams}g"
            ),
            BadgeInfo(
                id = "hydration",
                title = "Water Champ",
                description = "Finish all water glasses today",
                emoji = "💧",
                unlocked = waterToday >= waterTarget && waterTarget > 0,
                progressLabel = "$waterToday/$waterTarget"
            ),
            BadgeInfo(
                id = "steady_week",
                title = "On-Target Week",
                description = "Stay within 15% on 5 days this week",
                emoji = "🎯",
                unlocked = hitDays >= 5,
                progressLabel = "$hitDays/5"
            ),
            BadgeInfo(
                id = "goal_closer",
                title = "Close to Goal",
                description = "Within 2 kg of your goal weight",
                emoji = "🏆",
                unlocked = startToGoal <= 2.0,
                progressLabel = "${String.format(Locale.US, "%.1f", startToGoal)} kg left"
            )
        )
    }

    /**
     * Generates a friendly plain-English coaching tip for the Home dashboard.
     */
    fun dailyCoachTip(
        profile: UserProfile,
        caloriesLeft: Int,
        proteinLeftG: Int,
        mealsLoggedToday: Int,
        streakDays: Int
    ): String {
        return when {
            mealsLoggedToday == 0 ->
                "Snap your first meal to start today strong and protect your ${streakDays}-day streak!"
            profile.goalMode == GoalMode.LOSE && caloriesLeft > 350 ->
                "You have $caloriesLeft kcal left today — a high-protein meal (${proteinLeftG}g left) will keep you full."
            profile.goalMode == GoalMode.LOSE && caloriesLeft in 0..350 ->
                "Spot on! Only $caloriesLeft kcal left — a light snack or herbal tea wraps the day cleanly."
            profile.goalMode == GoalMode.LOSE && caloriesLeft < 0 ->
                "You're ${abs(caloriesLeft)} kcal over today. No stress — a 20-min brisk walk evens it right out!"
            profile.goalMode == GoalMode.GAIN && caloriesLeft > 400 ->
                "Still $caloriesLeft kcal to go for your gain target. Try a smoothie, nuts, or extra paneer/eggs!"
            profile.goalMode == GoalMode.GAIN && caloriesLeft in 0..400 ->
                "Almost hit your bulk goal — just $caloriesLeft kcal to fuel muscle recovery."
            profile.goalMode == GoalMode.GAIN && caloriesLeft < 0 ->
                "Goal crushed! You hit your daily surplus with ${abs(caloriesLeft)} extra kcal."
            abs(caloriesLeft) <= 200 ->
                "Right in your maintenance sweet spot! Great balance today."
            caloriesLeft > 200 ->
                "You have $caloriesLeft kcal left to hit maintenance. Keep fueling evenly!"
            else ->
                "Slightly above maintenance by ${abs(caloriesLeft)} kcal — totally fine over a full week."
        }
    }

    fun formatWeight(kg: Double, unit: WeightUnit): String {
        return when (unit) {
            WeightUnit.METRIC -> String.format(Locale.US, "%.1f kg", kg)
            WeightUnit.IMPERIAL -> String.format(Locale.US, "%.1f lb", kg * 2.20462)
        }
    }

    fun formatHeight(cm: Double, unit: WeightUnit): String {
        return when (unit) {
            WeightUnit.METRIC -> "${cm.roundToInt()} cm"
            WeightUnit.IMPERIAL -> {
                val totalInches = (cm / 2.54).roundToInt()
                "${totalInches / 12}'${totalInches % 12}\""
            }
        }
    }
}
