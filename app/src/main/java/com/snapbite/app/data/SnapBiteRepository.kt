package com.snapbite.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.util.UUID

class SnapBiteRepository(context: Context) {

    private val db = AppDatabase(context)
    private val prefs = PreferencesStore(context)

    private val _profile = MutableStateFlow(prefs.loadProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private val _settings = MutableStateFlow(prefs.loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _meals = MutableStateFlow<List<MealEntry>>(emptyList())
    val meals: StateFlow<List<MealEntry>> = _meals.asStateFlow()

    private val _weights = MutableStateFlow<List<WeightLog>>(emptyList())
    val weights: StateFlow<List<WeightLog>> = _weights.asStateFlow()

    private val _waterByDate = MutableStateFlow<Map<String, Int>>(emptyMap())
    val waterByDate: StateFlow<Map<String, Int>> = _waterByDate.asStateFlow()

    private val _exercises = MutableStateFlow<List<ExerciseLog>>(emptyList())
    val exercises: StateFlow<List<ExerciseLog>> = _exercises.asStateFlow()

    init {
        if (!prefs.isSeeded()) {
            seedStarterJourney()
            prefs.markSeeded()
        }
        reloadAll()
    }

    private fun reloadAll() {
        _meals.value = db.getAllMeals()
        _weights.value = db.getAllWeights()
        _waterByDate.value = db.getAllWater()
        _exercises.value = db.getAllExercises()
    }

    fun saveProfile(profile: UserProfile) {
        prefs.saveProfile(profile)
        _profile.value = profile
    }

    fun saveSettings(settings: AppSettings) {
        prefs.saveSettings(settings)
        _settings.value = settings
    }

    fun completeOnboarding(profile: UserProfile) {
        saveProfile(profile)
        db.upsertWeight(WeightLog(LocalDate.now().toString(), profile.currentWeightKg, "Starting weight"))
        _weights.value = db.getAllWeights()
        saveSettings(_settings.value.copy(onboardingCompleted = true))
    }

    fun addMeal(meal: MealEntry) {
        db.upsertMeal(meal)
        _meals.value = db.getAllMeals()
    }

    fun deleteMeal(id: String) {
        db.deleteMeal(id)
        _meals.value = db.getAllMeals()
    }

    fun logWeight(date: LocalDate, weightKg: Double, note: String = "") {
        db.upsertWeight(WeightLog(date.toString(), weightKg, note))
        _weights.value = db.getAllWeights()
        if (date == LocalDate.now()) {
            saveProfile(_profile.value.copy(currentWeightKg = weightKg))
        }
    }

    fun setWater(date: LocalDate, glasses: Int) {
        val clamped = glasses.coerceIn(0, 24)
        db.setWater(date.toString(), clamped)
        _waterByDate.value = db.getAllWater()
    }

    fun addExercise(log: ExerciseLog) {
        db.upsertExercise(log)
        _exercises.value = db.getAllExercises()
    }

    fun deleteExercise(id: String) {
        db.deleteExercise(id)
        _exercises.value = db.getAllExercises()
    }

    fun clearAllData() {
        db.clearAll()
        val currentSettings = _settings.value
        prefs.clearAll()
        prefs.markSeeded()
        val freshProfile = UserProfile()
        prefs.saveProfile(freshProfile)
        prefs.saveSettings(currentSettings.copy(onboardingCompleted = false))
        _profile.value = freshProfile
        _settings.value = currentSettings.copy(onboardingCompleted = false)
        reloadAll()
    }

    /**
     * Gives new users a lively 5-day starter history so streaks, charts, and
     * adaptive check-ins feel immediately rewarding right out of the box.
     */
    private fun seedStarterJourney() {
        val today = LocalDate.now()
        listOf(
            -6L to 77.2,
            -4L to 76.9,
            -2L to 76.5,
            -1L to 76.2,
            0L to 76.0
        ).forEach { (offset, kg) ->
            db.upsertWeight(WeightLog(today.plusDays(offset).toString(), kg, ""))
        }
        saveProfile(_profile.value.copy(currentWeightKg = 76.0, goalWeightKg = 70.0))

        // Previous 4 days so streak starts glowing at 4 days!
        val dailySamples = listOf(
            Triple(-4L, "Oats & Banana Bowl", 430),
            Triple(-3L, "Paneer Tikka & Roti", 552),
            Triple(-2L, "Masala Dosa & Sambar", 485),
            Triple(-1L, "Chicken Rice Power Bowl", 548)
        )
        dailySamples.forEachIndexed { idx, (offset, name, cals) ->
            val d = today.plusDays(offset).toString()
            db.upsertMeal(
                MealEntry(
                    id = "seed_b_$idx",
                    date = d,
                    slot = MealSlot.BREAKFAST,
                    name = name,
                    emoji = listOf("🥣", "🧀", "🥞", "🍗")[idx],
                    calories = cals,
                    proteinG = if (idx % 2 == 1) 34.0 else 16.0,
                    carbsG = 58.0,
                    fatG = 14.0,
                    fiberG = 7.0,
                    healthTag = "Balanced",
                    isGeminiScanned = true
                )
            )
            db.upsertMeal(
                MealEntry(
                    id = "seed_l_$idx",
                    date = d,
                    slot = MealSlot.LUNCH,
                    name = "Dal Tadka, Rice & Curd",
                    emoji = "🍛",
                    calories = 590,
                    proteinG = 24.0,
                    carbsG = 79.0,
                    fatG = 16.0,
                    fiberG = 8.0,
                    healthTag = "Comfort & Fiber",
                    isGeminiScanned = true
                )
            )
            db.upsertMeal(
                MealEntry(
                    id = "seed_d_$idx",
                    date = d,
                    slot = MealSlot.DINNER,
                    name = "Grilled Veggie & Egg Wrap",
                    emoji = "🌯",
                    calories = 640,
                    proteinG = 42.0,
                    carbsG = 52.0,
                    fatG = 22.0,
                    fiberG = 6.5,
                    healthTag = "High Protein",
                    isGeminiScanned = false
                )
            )
            db.setWater(d, if (idx >= 2) 8 else 6)
        }

        // Seed one breakfast for today so the dashboard isn't empty on first launch
        val todayStr = today.toString()
        db.upsertMeal(
            MealEntry(
                id = UUID.randomUUID().toString(),
                date = todayStr,
                slot = MealSlot.BREAKFAST,
                name = "Avocado Toast & Boiled Eggs",
                emoji = "🥑",
                calories = 460,
                proteinG = 21.1,
                carbsG = 42.5,
                fatG = 23.4,
                fiberG = 7.6,
                healthTag = "Light & Fresh",
                coachTip = "Healthy fats and quality protein keep morning cravings quiet for hours.",
                confidence = "Demo Sample",
                isGeminiScanned = true,
                items = GeminiFoodScanner.SAMPLE_MEALS[4].items
            )
        )
        db.setWater(todayStr, 4)
        db.upsertExercise(
            ExerciseLog(
                id = "seed_ex_today",
                date = todayStr,
                name = "Morning Brisk Walk",
                emoji = "🚶",
                minutes = 30,
                caloriesBurned = 150
            )
        )
    }
}
