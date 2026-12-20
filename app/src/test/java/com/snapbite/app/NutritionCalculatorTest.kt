package com.snapbite.app

import com.snapbite.app.data.ActivityLevel
import com.snapbite.app.data.BiologicalSex
import com.snapbite.app.data.GeminiFoodScanner
import com.snapbite.app.data.GoalMode
import com.snapbite.app.data.GoalPace
import com.snapbite.app.data.MealEntry
import com.snapbite.app.data.MealSlot
import com.snapbite.app.data.NutritionCalculator
import com.snapbite.app.data.UserProfile
import com.snapbite.app.data.WeightLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class NutritionCalculatorTest {

    private val maleProfile = UserProfile(
        name = "Aarav",
        age = 28,
        sex = BiologicalSex.MALE,
        heightCm = 175.0,
        currentWeightKg = 80.0,
        goalWeightKg = 72.0,
        activityLevel = ActivityLevel.MODERATE,
        goalMode = GoalMode.LOSE,
        goalPace = GoalPace.LOSE_STEADY
    )

    @Test
    fun bmrAndMaintenanceCaloriesAreAccurate() {
        // 10*80 + 6.25*175 - 5*28 + 5 = 800 + 1093.75 - 140 + 5 = 1758.75 -> 1759
        assertEquals(1759, NutritionCalculator.calculateBmr(maleProfile))
        // 1759 * 1.55 = 2726.45 -> 2726
        assertEquals(2726, NutritionCalculator.calculateMaintenanceCalories(maleProfile))
    }

    @Test
    fun weightLossPlanAppliesDeficitAndProjection() {
        val today = LocalDate.of(2026, 12, 20)
        val plan = NutritionCalculator.buildPlan(maleProfile, today)
        assertEquals(2226, plan.targetCalories)
        assertEquals(-500, plan.dailyDelta)
        assertFalse(plan.safetyFloorApplied)
        assertNotNull(plan.estimatedWeeksToGoal)
        assertTrue(plan.estimatedWeeksToGoal!! in 14..18)
    }

    @Test
    fun weightLossSafetyFloorProtectsFemaleUsers() {
        val petiteFemale = UserProfile(
            age = 45,
            sex = BiologicalSex.FEMALE,
            heightCm = 152.0,
            currentWeightKg = 52.0,
            goalWeightKg = 48.0,
            activityLevel = ActivityLevel.SEDENTARY,
            goalMode = GoalMode.LOSE,
            goalPace = GoalPace.LOSE_FOCUSED
        )
        val plan = NutritionCalculator.buildPlan(petiteFemale)
        assertEquals(1200, plan.targetCalories)
        assertTrue(plan.safetyFloorApplied)
    }

    @Test
    fun weightGainPlanAddsSurplus() {
        val gainProfile = maleProfile.copy(
            currentWeightKg = 64.0,
            goalWeightKg = 70.0,
            goalMode = GoalMode.GAIN,
            goalPace = GoalPace.GAIN_STEADY
        )
        val plan = NutritionCalculator.buildPlan(gainProfile)
        assertEquals(plan.maintenanceCalories + 400, plan.targetCalories)
        assertTrue(plan.weeklyChangeKg > 0.3)
    }

    @Test
    fun adaptiveCheckInSuggestsLoweringOnPlateau() {
        val plan = NutritionCalculator.buildPlan(maleProfile)
        val logs = listOf(
            WeightLog("2026-12-01", 80.0),
            WeightLog("2026-12-15", 80.0)
        )
        val checkIn = NutritionCalculator.computeAdaptiveCheckIn(maleProfile, plan, logs)
        assertTrue(checkIn.canApply)
        assertEquals(-100, checkIn.suggestedAdjustmentKcal)
    }

    @Test
    fun streakCountsConsecutiveDaysAndExcludesOldBreaks() {
        val today = LocalDate.of(2026, 12, 20)
        val meals = listOf(0L, 1L, 2L, 3L).map { offset ->
            MealEntry(
                id = "m_$offset",
                date = today.minusDays(offset).toString(),
                slot = MealSlot.LUNCH,
                name = "Meal $offset",
                calories = 2000,
                proteinG = 100.0,
                carbsG = 200.0,
                fatG = 60.0,
                fiberG = 25.0,
                isGeminiScanned = true
            )
        }
        val streak = NutritionCalculator.calculateStreak(meals, 2000, today)
        assertEquals(4, streak.currentStreak)
        assertEquals(4, streak.bestStreak)
        assertEquals(4, streak.totalScans)
    }

    @Test
    fun geminiResponseParserHandlesStructuredJsonAndFences() {
        val fakeApi = """
            {
              "candidates": [{
                "content": {
                  "parts": [
                    { "thought": true, "text": "thinking..." },
                    { "text": "```json\n{\"mealName\":\"Idli Sambar\",\"emoji\":\"🍚\",\"healthTag\":\"Light & Fresh\",\"confidence\":\"High\",\"coachTip\":\"Great light breakfast!\",\"items\":[{\"name\":\"Idli\",\"portionDescription\":\"3 pieces\",\"grams\":150,\"calories\":180,\"proteinG\":6,\"carbsG\":36,\"fatG\":1,\"fiberG\":2}]}\n```" }
                  ]
                }
              }]
            }
        """.trimIndent()
        val draft = GeminiFoodScanner.parseGeminiResponse(fakeApi)
        assertEquals("Idli Sambar", draft.mealName)
        assertEquals(1, draft.items.size)
        assertEquals(180, draft.scaledTotals(1.0).calories)
        assertEquals(270, draft.scaledTotals(1.5).calories)
    }

    @Test
    fun foodDatabaseSearchAndCategoryFilterWork() {
        val idliHits = com.snapbite.app.data.FoodDatabase.search("idli")
        assertTrue(idliHits.any { it.id == "idli" })

        val chapatiHits = com.snapbite.app.data.FoodDatabase.search("chapati")
        assertTrue(chapatiHits.any { it.id == "roti" })

        val proteinOnly = com.snapbite.app.data.FoodDatabase.search(
            "",
            com.snapbite.app.data.FoodCategory.PROTEIN
        )
        assertTrue(proteinOnly.size >= 8)
        assertTrue(proteinOnly.all { it.category == com.snapbite.app.data.FoodCategory.PROTEIN })
    }

    @Test
    fun foodCatalogScalingByUnitAndGramsUpdatesAllNutritionDetails() {
        val idli = com.snapbite.app.data.FoodDatabase.items.first { it.id == "idli" }
        val twoIdlis = idli.toScaledMealItem(2.0)
        assertEquals("2 idlis", twoIdlis.portionDescription)
        assertEquals(90, twoIdlis.grams)
        assertEquals(116, twoIdlis.calories)
        assertEquals(220, twoIdlis.sodiumMg)
        assertEquals(4.0, twoIdlis.proteinG, 0.01)

        val byGrams = idli.toScaledMealItemByGrams(135) // 3x default 45g
        assertEquals("135 g", byGrams.portionDescription)
        assertEquals(174, byGrams.calories)
        assertEquals(330, byGrams.sodiumMg)
        assertEquals(2.4, byGrams.fiberG, 0.01)
    }
}
