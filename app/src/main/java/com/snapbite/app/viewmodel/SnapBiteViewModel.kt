package com.snapbite.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.snapbite.app.data.AdaptiveCheckIn
import com.snapbite.app.data.AppSettings
import com.snapbite.app.data.BadgeInfo
import com.snapbite.app.data.CaloriePlan
import com.snapbite.app.data.ExerciseLog
import com.snapbite.app.data.GeminiFoodScanner
import com.snapbite.app.data.GeminiScanResult
import com.snapbite.app.data.MealEntry
import com.snapbite.app.data.MealItem
import com.snapbite.app.data.MealSlot
import com.snapbite.app.data.NutritionCalculator
import com.snapbite.app.data.ScanDraft
import com.snapbite.app.data.SnapBiteRepository
import com.snapbite.app.data.StreakInfo
import com.snapbite.app.data.UserProfile
import com.snapbite.app.data.WeightLog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

enum class AppTab(val label: String) {
    HOME("Home"),
    PLAN("Plan"),
    PROGRESS("Progress"),
    MENU("Menu")
}

data class ScanUiState(
    val isOpen: Boolean = false,
    val isAnalyzing: Boolean = false,
    val selectedPhotoUri: Uri? = null,
    val userNote: String = "",
    val errorMessage: String? = null,
    val errorDetail: String = "",
    val draft: ScanDraft? = null,
    val portionMultiplier: Double = 1.0,
    val selectedSlot: MealSlot = MealSlot.LUNCH
)

data class SnapBiteUiState(
    val profile: UserProfile = UserProfile(),
    val settings: AppSettings = AppSettings(),
    val plan: CaloriePlan = NutritionCalculator.buildPlan(UserProfile()),
    val selectedDate: LocalDate = LocalDate.now(),
    val mealsForDay: List<MealEntry> = emptyList(),
    val allMeals: List<MealEntry> = emptyList(),
    val exercisesForDay: List<ExerciseLog> = emptyList(),
    val waterForDay: Int = 0,
    val weights: List<WeightLog> = emptyList(),
    val streak: StreakInfo = NutritionCalculator.calculateStreak(emptyList(), 2000),
    val badges: List<BadgeInfo> = emptyList(),
    val adaptiveCheckIn: AdaptiveCheckIn = NutritionCalculator.computeAdaptiveCheckIn(
        UserProfile(), NutritionCalculator.buildPlan(UserProfile()), emptyList()
    )
)

class SnapBiteViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SnapBiteRepository(application)

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _scanState = MutableStateFlow(ScanUiState())
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _connectionStatus = MutableStateFlow<Pair<Boolean, String>?>(null)
    val connectionStatus: StateFlow<Pair<Boolean, String>?> = _connectionStatus.asStateFlow()

    private val _isTestingConnection = MutableStateFlow(false)
    val isTestingConnection: StateFlow<Boolean> = _isTestingConnection.asStateFlow()

    val uiState: StateFlow<SnapBiteUiState> = combine(
        repo.profile,
        repo.settings,
        _selectedDate,
        repo.meals,
        repo.weights,
        repo.waterByDate,
        repo.exercises
    ) { arr ->
        val profile = arr[0] as UserProfile
        val settings = arr[1] as AppSettings
        val date = arr[2] as LocalDate
        @Suppress("UNCHECKED_CAST")
        val meals = arr[3] as List<MealEntry>
        @Suppress("UNCHECKED_CAST")
        val weights = arr[4] as List<WeightLog>
        @Suppress("UNCHECKED_CAST")
        val waterMap = arr[5] as Map<String, Int>
        @Suppress("UNCHECKED_CAST")
        val exercises = arr[6] as List<ExerciseLog>

        val dateStr = date.toString()
        val plan = NutritionCalculator.buildPlan(profile)
        val dayMeals = meals.filter { it.date == dateStr }
        val dayExercises = exercises.filter { it.date == dateStr }
        val dayWater = waterMap[dateStr] ?: 0
        val streak = NutritionCalculator.calculateStreak(meals, plan.targetCalories)
        val badges = NutritionCalculator.calculateBadges(
            streak = streak,
            meals = meals,
            plan = plan,
            waterToday = waterMap[LocalDate.now().toString()] ?: 0,
            waterTarget = profile.dailyWaterTargetGlasses,
            profile = profile
        )
        val checkIn = NutritionCalculator.computeAdaptiveCheckIn(profile, plan, weights)

        SnapBiteUiState(
            profile = profile,
            settings = settings,
            plan = plan,
            selectedDate = date,
            mealsForDay = dayMeals,
            allMeals = meals,
            exercisesForDay = dayExercises,
            waterForDay = dayWater,
            weights = weights,
            streak = streak,
            badges = badges,
            adaptiveCheckIn = checkIn
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        SnapBiteUiState()
    )

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun shiftDate(days: Long) {
        val next = _selectedDate.value.plusDays(days)
        if (!next.isAfter(LocalDate.now().plusDays(1))) {
            _selectedDate.value = next
        }
    }

    fun resetToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun completeOnboarding(profile: UserProfile) {
        repo.completeOnboarding(profile)
        emitToast("Welcome aboard! Your daily plan is ready.")
    }

    fun updateProfile(profile: UserProfile) {
        repo.saveProfile(profile)
    }

    fun applyAdaptiveAdjustment(deltaKcal: Int) {
        val current = repo.profile.value
        val nextAdj = (current.adaptiveAdjustmentKcal + deltaKcal).coerceIn(-500, 500)
        repo.saveProfile(current.copy(adaptiveAdjustmentKcal = nextAdj))
        emitToast("Plan adjusted by ${if (deltaKcal > 0) "+" else ""}$deltaKcal kcal/day!")
    }

    fun resetAdaptiveAdjustment() {
        repo.saveProfile(repo.profile.value.copy(adaptiveAdjustmentKcal = 0))
        emitToast("Reset to your calculated maintenance pace.")
    }

    fun updateSettings(settings: AppSettings) {
        repo.saveSettings(settings)
        emitToast("Settings saved on device.")
    }

    fun testGeminiConnection(apiKey: String, model: String) {
        viewModelScope.launch {
            _isTestingConnection.value = true
            _connectionStatus.value = null
            _connectionStatus.value = GeminiFoodScanner.testConnection(apiKey, model)
            _isTestingConnection.value = false
        }
    }

    fun clearConnectionStatus() {
        _connectionStatus.value = null
    }

    fun openScanner(suggestedSlot: MealSlot? = null) {
        val hour = java.time.LocalTime.now().hour
        _scanState.value = ScanUiState(
            isOpen = true,
            selectedSlot = suggestedSlot ?: MealSlot.suggestedForHour(hour)
        )
    }

    fun closeScanner() {
        _scanState.value = ScanUiState(isOpen = false)
    }

    fun setScanNote(note: String) {
        _scanState.value = _scanState.value.copy(userNote = note)
    }

    fun setScanSlot(slot: MealSlot) {
        _scanState.value = _scanState.value.copy(selectedSlot = slot)
    }

    fun setPortionMultiplier(multiplier: Double) {
        _scanState.value = _scanState.value.copy(portionMultiplier = multiplier)
    }

    fun onPhotoSelected(uri: Uri) {
        _scanState.value = _scanState.value.copy(
            selectedPhotoUri = uri,
            draft = null,
            errorMessage = null,
            errorDetail = ""
        )
    }

    fun scanSelectedPhoto() {
        val state = _scanState.value
        val uri = state.selectedPhotoUri ?: return
        val settings = repo.settings.value
        val profile = repo.profile.value

        if (!settings.hasValidKey) {
            _scanState.value = state.copy(
                errorMessage = "Add your Gemini API key in Menu → Gemini AI to scan real photos.",
                errorDetail = "Or tap any Sample Meal below to experience the full AI breakdown right now!"
            )
            return
        }

        viewModelScope.launch {
            _scanState.value = state.copy(isAnalyzing = true, errorMessage = null, errorDetail = "")
            val result = GeminiFoodScanner.analyzePhoto(
                context = getApplication(),
                imageUri = uri,
                note = state.userNote,
                goalMode = profile.goalMode,
                apiKey = settings.geminiApiKey,
                model = settings.geminiModel
            )
            when (result) {
                is GeminiScanResult.Success -> {
                    _scanState.value = _scanState.value.copy(
                        isAnalyzing = false,
                        draft = result.draft,
                        portionMultiplier = 1.0
                    )
                }
                is GeminiScanResult.Error -> {
                    _scanState.value = _scanState.value.copy(
                        isAnalyzing = false,
                        errorMessage = result.userMessage,
                        errorDetail = result.detail
                    )
                }
            }
        }
    }

    fun runDemoScan(sample: ScanDraft) {
        viewModelScope.launch {
            _scanState.value = _scanState.value.copy(
                isAnalyzing = true,
                errorMessage = null,
                errorDetail = "",
                selectedPhotoUri = null
            )
            delay(650)
            _scanState.value = _scanState.value.copy(
                isAnalyzing = false,
                draft = sample,
                portionMultiplier = 1.0
            )
        }
    }

    fun removeDraftItem(itemId: String) {
        val draft = _scanState.value.draft ?: return
        val updated = draft.items.filterNot { it.id == itemId }
        if (updated.isNotEmpty()) {
            _scanState.value = _scanState.value.copy(draft = draft.copy(items = updated))
        }
    }

    fun updateDraftItemCalories(itemId: String, newCalories: Int) {
        val draft = _scanState.value.draft ?: return
        val updated = draft.items.map { item ->
            if (item.id == itemId && item.calories > 0) {
                val factor = newCalories.coerceAtLeast(10).toDouble() / item.calories.toDouble()
                item.copy(
                    calories = newCalories.coerceAtLeast(10),
                    proteinG = (item.proteinG * factor),
                    carbsG = (item.carbsG * factor),
                    fatG = (item.fatG * factor),
                    grams = (item.grams * factor).toInt().coerceAtLeast(10)
                )
            } else item
        }
        _scanState.value = _scanState.value.copy(draft = draft.copy(items = updated))
    }

    fun saveDraftMeal() {
        val state = _scanState.value
        val draft = state.draft ?: return
        val mult = state.portionMultiplier
        val totals = draft.scaledTotals(mult)
        val scaledItems = draft.items.map { item ->
            item.copy(
                grams = (item.grams * mult).toInt(),
                calories = (item.calories * mult).toInt(),
                proteinG = item.proteinG * mult,
                carbsG = item.carbsG * mult,
                fatG = item.fatG * mult,
                fiberG = item.fiberG * mult,
                sugarG = item.sugarG * mult,
                sodiumMg = (item.sodiumMg * mult).toInt()
            )
        }
        val entry = MealEntry(
            id = UUID.randomUUID().toString(),
            date = _selectedDate.value.toString(),
            slot = state.selectedSlot,
            name = draft.mealName,
            emoji = draft.emoji,
            calories = totals.calories,
            proteinG = totals.proteinG,
            carbsG = totals.carbsG,
            fatG = totals.fatG,
            fiberG = totals.fiberG,
            sugarG = totals.sugarG,
            sodiumMg = totals.sodiumMg,
            healthTag = draft.healthTag,
            coachTip = draft.coachTip,
            confidence = draft.confidence,
            portionMultiplier = mult,
            isGeminiScanned = true,
            photoPath = draft.photoPath,
            items = scaledItems
        )
        repo.addMeal(entry)
        closeScanner()
        _activeTab.value = AppTab.HOME
        emitToast("Logged ${entry.name} (+${entry.calories} kcal) • Streak active!")
    }

    fun addCatalogMealItems(items: List<MealItem>, slot: MealSlot) {
        if (items.isEmpty()) return
        val mealName = if (items.size == 1) {
            "${items.first().name} (${items.first().portionDescription})"
        } else {
            val shown = items.take(2).joinToString(" + ") { it.name.substringBefore(" (") }
            if (items.size > 2) "$shown + ${items.size - 2} more" else shown
        }
        val entry = MealEntry(
            id = UUID.randomUUID().toString(),
            date = _selectedDate.value.toString(),
            slot = slot,
            name = mealName,
            emoji = items.first().emoji,
            calories = items.sumOf { it.calories },
            proteinG = items.sumOf { it.proteinG },
            carbsG = items.sumOf { it.carbsG },
            fatG = items.sumOf { it.fatG },
            fiberG = items.sumOf { it.fiberG },
            sugarG = items.sumOf { it.sugarG },
            sodiumMg = items.sumOf { it.sodiumMg },
            healthTag = if (items.sumOf { it.proteinG } >= 20.0) "High Protein" else "Logged Plate",
            isGeminiScanned = false,
            items = items
        )
        repo.addMeal(entry)
        closeScanner()
        _activeTab.value = AppTab.HOME
        emitToast("Logged ${entry.name} (+${entry.calories} kcal) • Streak active!")
    }

    fun addManualMeal(
        name: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        slot: MealSlot,
        emoji: String = "🍽️",
        dietType: com.snapbite.app.data.DietType = com.snapbite.app.data.DietType.VEG
    ) {
        val cleanName = name.trim().ifEmpty { "Quick Meal" }
        val entry = MealEntry(
            id = UUID.randomUUID().toString(),
            date = _selectedDate.value.toString(),
            slot = slot,
            name = cleanName,
            emoji = emoji,
            calories = calories.coerceAtLeast(0),
            proteinG = proteinG.coerceAtLeast(0.0),
            carbsG = carbsG.coerceAtLeast(0.0),
            fatG = fatG.coerceAtLeast(0.0),
            fiberG = 0.0,
            healthTag = "Custom",
            isGeminiScanned = false,
            items = listOf(
                MealItem(
                    id = UUID.randomUUID().toString(),
                    name = cleanName,
                    portionDescription = "1 serving",
                    grams = 100,
                    calories = calories.coerceAtLeast(0),
                    proteinG = proteinG.coerceAtLeast(0.0),
                    carbsG = carbsG.coerceAtLeast(0.0),
                    fatG = fatG.coerceAtLeast(0.0),
                    emoji = emoji,
                    dietType = dietType
                )
            )
        )
        repo.addMeal(entry)
        closeScanner()
        _activeTab.value = AppTab.HOME
        emitToast("Logged ${entry.name} (+${entry.calories} kcal)!")
    }

    fun deleteMeal(id: String) {
        repo.deleteMeal(id)
        emitToast("Meal removed.")
    }

    fun setWater(glasses: Int) {
        val date = _selectedDate.value
        val prev = repo.waterByDate.value[date.toString()] ?: 0
        repo.setWater(date, glasses)
        val target = repo.profile.value.dailyWaterTargetGlasses
        if (prev < target && glasses >= target) {
            emitToast("Water goal complete! Great job staying hydrated!")
        }
    }

    fun addExercise(log: ExerciseLog) {
        repo.addExercise(log)
        emitToast("Added ${log.name} (+${log.caloriesBurned} kcal burned)!")
    }

    fun deleteExercise(id: String) {
        repo.deleteExercise(id)
    }

    fun logWeight(weightKg: Double, note: String = "") {
        repo.logWeight(LocalDate.now(), weightKg, note)
        emitToast("Weight updated to ${NutritionCalculator.formatWeight(weightKg, repo.profile.value.weightUnit)}!")
    }

    fun clearAllData() {
        repo.clearAllData()
        _selectedDate.value = LocalDate.now()
        _activeTab.value = AppTab.HOME
        emitToast("All data cleared.")
    }

    fun emitToast(message: String) {
        _toastMessage.value = message
    }

    fun consumeToast() {
        _toastMessage.value = null
    }
}
