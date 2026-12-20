package com.snapbite.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject

class AppDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE meals (
                id TEXT PRIMARY KEY,
                date TEXT NOT NULL,
                slot TEXT NOT NULL,
                name TEXT NOT NULL,
                emoji TEXT NOT NULL,
                calories INTEGER NOT NULL,
                protein_g REAL NOT NULL,
                carbs_g REAL NOT NULL,
                fat_g REAL NOT NULL,
                fiber_g REAL NOT NULL,
                sugar_g REAL NOT NULL DEFAULT 0,
                sodium_mg INTEGER NOT NULL DEFAULT 0,
                health_tag TEXT NOT NULL,
                coach_tip TEXT NOT NULL,
                confidence TEXT NOT NULL,
                portion_multiplier REAL NOT NULL,
                is_gemini_scanned INTEGER NOT NULL,
                photo_path TEXT,
                items_json TEXT NOT NULL,
                created_at_millis INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_meals_date ON meals(date)")

        db.execSQL(
            """
            CREATE TABLE weight_logs (
                date TEXT PRIMARY KEY,
                weight_kg REAL NOT NULL,
                note TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE water_logs (
                date TEXT PRIMARY KEY,
                glasses INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE exercise_logs (
                id TEXT PRIMARY KEY,
                date TEXT NOT NULL,
                name TEXT NOT NULL,
                emoji TEXT NOT NULL,
                minutes INTEGER NOT NULL,
                calories_burned INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_exercise_date ON exercise_logs(date)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            runCatching { db.execSQL("ALTER TABLE meals ADD COLUMN sugar_g REAL NOT NULL DEFAULT 0") }
            runCatching { db.execSQL("ALTER TABLE meals ADD COLUMN sodium_mg INTEGER NOT NULL DEFAULT 0") }
        }
    }

    fun upsertMeal(meal: MealEntry) {
        val values = ContentValues().apply {
            put("id", meal.id)
            put("date", meal.date)
            put("slot", meal.slot.name)
            put("name", meal.name)
            put("emoji", meal.emoji)
            put("calories", meal.calories)
            put("protein_g", meal.proteinG)
            put("carbs_g", meal.carbsG)
            put("fat_g", meal.fatG)
            put("fiber_g", meal.fiberG)
            put("sugar_g", meal.sugarG)
            put("sodium_mg", meal.sodiumMg)
            put("health_tag", meal.healthTag)
            put("coach_tip", meal.coachTip)
            put("confidence", meal.confidence)
            put("portion_multiplier", meal.portionMultiplier)
            put("is_gemini_scanned", if (meal.isGeminiScanned) 1 else 0)
            put("photo_path", meal.photoPath)
            put("items_json", encodeItems(meal.items))
            put("created_at_millis", meal.createdAtMillis)
        }
        writableDatabase.insertWithOnConflict("meals", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteMeal(id: String) {
        writableDatabase.delete("meals", "id = ?", arrayOf(id))
    }

    fun getAllMeals(): List<MealEntry> {
        val list = mutableListOf<MealEntry>()
        readableDatabase.rawQuery(
            "SELECT * FROM meals ORDER BY date DESC, created_at_millis DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val slotName = c.getString(c.getColumnIndexOrThrow("slot"))
                val slot = runCatching { MealSlot.valueOf(slotName) }.getOrDefault(MealSlot.LUNCH)
                val sugarIdx = c.getColumnIndex("sugar_g")
                val sodiumIdx = c.getColumnIndex("sodium_mg")
                list.add(
                    MealEntry(
                        id = c.getString(c.getColumnIndexOrThrow("id")),
                        date = c.getString(c.getColumnIndexOrThrow("date")),
                        slot = slot,
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        emoji = c.getString(c.getColumnIndexOrThrow("emoji")),
                        calories = c.getInt(c.getColumnIndexOrThrow("calories")),
                        proteinG = c.getDouble(c.getColumnIndexOrThrow("protein_g")),
                        carbsG = c.getDouble(c.getColumnIndexOrThrow("carbs_g")),
                        fatG = c.getDouble(c.getColumnIndexOrThrow("fat_g")),
                        fiberG = c.getDouble(c.getColumnIndexOrThrow("fiber_g")),
                        sugarG = if (sugarIdx >= 0) c.getDouble(sugarIdx) else 0.0,
                        sodiumMg = if (sodiumIdx >= 0) c.getInt(sodiumIdx) else 0,
                        healthTag = c.getString(c.getColumnIndexOrThrow("health_tag")),
                        coachTip = c.getString(c.getColumnIndexOrThrow("coach_tip")),
                        confidence = c.getString(c.getColumnIndexOrThrow("confidence")),
                        portionMultiplier = c.getDouble(c.getColumnIndexOrThrow("portion_multiplier")),
                        isGeminiScanned = c.getInt(c.getColumnIndexOrThrow("is_gemini_scanned")) == 1,
                        photoPath = c.getString(c.getColumnIndexOrThrow("photo_path")),
                        items = decodeItems(c.getString(c.getColumnIndexOrThrow("items_json"))),
                        createdAtMillis = c.getLong(c.getColumnIndexOrThrow("created_at_millis"))
                    )
                )
            }
        }
        return list
    }

    fun upsertWeight(log: WeightLog) {
        val values = ContentValues().apply {
            put("date", log.date)
            put("weight_kg", log.weightKg)
            put("note", log.note)
        }
        writableDatabase.insertWithOnConflict("weight_logs", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllWeights(): List<WeightLog> {
        val list = mutableListOf<WeightLog>()
        readableDatabase.rawQuery("SELECT * FROM weight_logs ORDER BY date ASC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    WeightLog(
                        date = c.getString(c.getColumnIndexOrThrow("date")),
                        weightKg = c.getDouble(c.getColumnIndexOrThrow("weight_kg")),
                        note = c.getString(c.getColumnIndexOrThrow("note"))
                    )
                )
            }
        }
        return list
    }

    fun setWater(date: String, glasses: Int) {
        val values = ContentValues().apply {
            put("date", date)
            put("glasses", glasses.coerceAtLeast(0))
        }
        writableDatabase.insertWithOnConflict("water_logs", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllWater(): Map<String, Int> {
        val map = mutableMapOf<String, Int>()
        readableDatabase.rawQuery("SELECT * FROM water_logs", null).use { c ->
            while (c.moveToNext()) {
                map[c.getString(c.getColumnIndexOrThrow("date"))] =
                    c.getInt(c.getColumnIndexOrThrow("glasses"))
            }
        }
        return map
    }

    fun upsertExercise(log: ExerciseLog) {
        val values = ContentValues().apply {
            put("id", log.id)
            put("date", log.date)
            put("name", log.name)
            put("emoji", log.emoji)
            put("minutes", log.minutes)
            put("calories_burned", log.caloriesBurned)
        }
        writableDatabase.insertWithOnConflict("exercise_logs", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteExercise(id: String) {
        writableDatabase.delete("exercise_logs", "id = ?", arrayOf(id))
    }

    fun getAllExercises(): List<ExerciseLog> {
        val list = mutableListOf<ExerciseLog>()
        readableDatabase.rawQuery("SELECT * FROM exercise_logs ORDER BY date DESC", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    ExerciseLog(
                        id = c.getString(c.getColumnIndexOrThrow("id")),
                        date = c.getString(c.getColumnIndexOrThrow("date")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        emoji = c.getString(c.getColumnIndexOrThrow("emoji")),
                        minutes = c.getInt(c.getColumnIndexOrThrow("minutes")),
                        caloriesBurned = c.getInt(c.getColumnIndexOrThrow("calories_burned"))
                    )
                )
            }
        }
        return list
    }

    fun clearAll() {
        writableDatabase.apply {
            delete("meals", null, null)
            delete("weight_logs", null, null)
            delete("water_logs", null, null)
            delete("exercise_logs", null, null)
        }
    }

    private fun encodeItems(items: List<MealItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("portion", item.portionDescription)
                    put("grams", item.grams)
                    put("calories", item.calories)
                    put("proteinG", item.proteinG)
                    put("carbsG", item.carbsG)
                    put("fatG", item.fatG)
                    put("fiberG", item.fiberG)
                    put("sugarG", item.sugarG)
                    put("sodiumMg", item.sodiumMg)
                    put("emoji", item.emoji)
                    put("dietType", item.dietType.name)
                    put("category", item.category.name)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeItems(raw: String): List<MealItem> {
        val result = mutableListOf<MealItem>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val diet = runCatching {
                    DietType.valueOf(obj.optString("dietType", DietType.VEG.name))
                }.getOrDefault(DietType.VEG)
                val cat = runCatching {
                    FoodCategory.valueOf(obj.optString("category", FoodCategory.EVERYDAY.name))
                }.getOrDefault(FoodCategory.EVERYDAY)
                result.add(
                    MealItem(
                        id = obj.optString("id", "item_$i"),
                        name = obj.optString("name", "Food item"),
                        portionDescription = obj.optString("portion", "1 serving"),
                        grams = obj.optInt("grams", 100),
                        calories = obj.optInt("calories", 0),
                        proteinG = obj.optDouble("proteinG", 0.0),
                        carbsG = obj.optDouble("carbsG", 0.0),
                        fatG = obj.optDouble("fatG", 0.0),
                        fiberG = obj.optDouble("fiberG", 0.0),
                        sugarG = obj.optDouble("sugarG", 0.0),
                        sodiumMg = obj.optInt("sodiumMg", 0),
                        emoji = obj.optString("emoji", "🍽️"),
                        dietType = diet,
                        category = cat
                    )
                )
            }
        }
        return result
    }

    companion object {
        private const val DB_NAME = "snapbite.db"
        private const val DB_VERSION = 2
    }
}
