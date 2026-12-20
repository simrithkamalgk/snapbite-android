package com.snapbite.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class PreferencesStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfile(): UserProfile {
        val sex = runCatching {
            BiologicalSex.valueOf(prefs.getString("sex", BiologicalSex.MALE.name)!!)
        }.getOrDefault(BiologicalSex.MALE)
        val activity = runCatching {
            ActivityLevel.valueOf(prefs.getString("activity", ActivityLevel.LIGHT.name)!!)
        }.getOrDefault(ActivityLevel.LIGHT)
        val mode = runCatching {
            GoalMode.valueOf(prefs.getString("goal_mode", GoalMode.LOSE.name)!!)
        }.getOrDefault(GoalMode.LOSE)
        val pace = runCatching {
            GoalPace.valueOf(prefs.getString("goal_pace", GoalPace.LOSE_STEADY.name)!!)
        }.getOrDefault(GoalPace.defaultForMode(mode))
        val macro = runCatching {
            MacroPreset.valueOf(prefs.getString("macro_preset", MacroPreset.HIGH_PROTEIN.name)!!)
        }.getOrDefault(MacroPreset.HIGH_PROTEIN)
        val unit = runCatching {
            WeightUnit.valueOf(prefs.getString("weight_unit", WeightUnit.METRIC.name)!!)
        }.getOrDefault(WeightUnit.METRIC)

        return UserProfile(
            name = prefs.getString("name", "Friend") ?: "Friend",
            age = prefs.getInt("age", 28),
            sex = sex,
            heightCm = prefs.getFloat("height_cm", 172f).toDouble(),
            currentWeightKg = prefs.getFloat("current_weight_kg", 76f).toDouble(),
            goalWeightKg = prefs.getFloat("goal_weight_kg", 70f).toDouble(),
            activityLevel = activity,
            goalMode = mode,
            goalPace = pace,
            macroPreset = macro,
            dailyWaterTargetGlasses = prefs.getInt("water_target", 8),
            adaptiveAdjustmentKcal = prefs.getInt("adaptive_adj_kcal", 0),
            weightUnit = unit
        )
    }

    fun saveProfile(profile: UserProfile) {
        prefs.edit()
            .putString("name", profile.name)
            .putInt("age", profile.age)
            .putString("sex", profile.sex.name)
            .putFloat("height_cm", profile.heightCm.toFloat())
            .putFloat("current_weight_kg", profile.currentWeightKg.toFloat())
            .putFloat("goal_weight_kg", profile.goalWeightKg.toFloat())
            .putString("activity", profile.activityLevel.name)
            .putString("goal_mode", profile.goalMode.name)
            .putString("goal_pace", profile.goalPace.name)
            .putString("macro_preset", profile.macroPreset.name)
            .putInt("water_target", profile.dailyWaterTargetGlasses)
            .putInt("adaptive_adj_kcal", profile.adaptiveAdjustmentKcal)
            .putString("weight_unit", profile.weightUnit.name)
            .apply()
    }

    fun loadSettings(): AppSettings {
        val encKey = prefs.getString("gemini_api_key_enc", null)
        val plainKey = encKey?.let { decrypt(it) }.orEmpty()
        return AppSettings(
            geminiApiKey = plainKey,
            geminiModel = prefs.getString("gemini_model", "gemini-3.6-flash") ?: "gemini-3.6-flash",
            demoModeEnabled = prefs.getBoolean("demo_mode", true),
            onboardingCompleted = prefs.getBoolean("onboarding_done", false),
            breakfastReminderEnabled = prefs.getBoolean("rem_breakfast", true),
            waterReminderEnabled = prefs.getBoolean("rem_water", true),
            weighInReminderEnabled = prefs.getBoolean("rem_weigh_in", true)
        )
    }

    fun saveSettings(settings: AppSettings) {
        val trimmedKey = settings.geminiApiKey.trim()
        val editor = prefs.edit()
            .putString("gemini_model", settings.geminiModel.trim().ifEmpty { "gemini-3.6-flash" })
            .putBoolean("demo_mode", settings.demoModeEnabled)
            .putBoolean("onboarding_done", settings.onboardingCompleted)
            .putBoolean("rem_breakfast", settings.breakfastReminderEnabled)
            .putBoolean("rem_water", settings.waterReminderEnabled)
            .putBoolean("rem_weigh_in", settings.weighInReminderEnabled)
        if (trimmedKey.isEmpty()) {
            editor.remove("gemini_api_key_enc")
        } else {
            editor.putString("gemini_api_key_enc", encrypt(trimmedKey))
        }
        editor.apply()
    }

    fun isSeeded(): Boolean = prefs.getBoolean("sample_seeded", false)
    fun markSeeded() {
        prefs.edit().putBoolean("sample_seeded", true).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        return runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val ct = Base64.encodeToString(cipher.doFinal(plainText.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
            "$iv:$ct"
        }.getOrDefault("")
    }

    private fun decrypt(payload: String): String {
        return runCatching {
            val parts = payload.split(":")
            if (parts.size != 2) return ""
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ct = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        }.getOrDefault("")
    }

    companion object {
        private const val PREFS_NAME = "snapbite_prefs"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "snapbite_gemini_key_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
