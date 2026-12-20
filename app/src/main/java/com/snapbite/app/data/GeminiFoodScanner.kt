package com.snapbite.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

sealed class GeminiScanResult {
    data class Success(val draft: ScanDraft) : GeminiScanResult()
    data class Error(val userMessage: String, val detail: String = "") : GeminiScanResult()
}

object GeminiFoodScanner {

    val SUPPORTED_MODELS = listOf(
        "gemini-3.6-flash",
        "gemini-3.8-flash",
        "gemini-3.5-flash-lite"
    )

    suspend fun analyzePhoto(
        context: Context,
        imageUri: Uri,
        note: String,
        goalMode: GoalMode,
        apiKey: String,
        model: String
    ): GeminiScanResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext GeminiScanResult.Error(
                "No Gemini API key set yet.",
                "Add your key in Menu → Gemini AI, or tap a Sample Scan to try it right now."
            )
        }

        val prepared = runCatching { prepareImage(context, imageUri) }.getOrNull()
            ?: return@withContext GeminiScanResult.Error(
                "Couldn't read that photo.",
                "Please try taking a new photo or choosing a clear image from your gallery."
            )

        val base64Image = Base64.encodeToString(prepared.jpegBytes, Base64.NO_WRAP)
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/${model.trim().ifEmpty { "gemini-3.6-flash" }}:generateContent"

        val goalLabel = when (goalMode) {
            GoalMode.LOSE -> "weight loss"
            GoalMode.MAINTAIN -> "weight maintenance"
            GoalMode.GAIN -> "lean weight gain"
        }

        val userNoteSection = if (note.isNotBlank()) {
            "User note about this meal: \"$note\". Respect portion hints or cooking oils mentioned here."
        } else {
            "No extra note provided."
        }

        val prompt = """
            You are SnapBite, a friendly, practical nutrition scanner.
            Analyze the food in this photo and estimate realistic calories and macros for EACH visible item separately (great for mixed plates, Indian thalis, bowls, sandwiches, snacks, and drinks).
            User goal: $goalLabel.
            $userNoteSection

            Return ONLY JSON matching the schema with:
            - mealName: short appetizing title
            - emoji: single food emoji
            - healthTag: short 1-2 word badge (e.g. "High Protein", "Balanced", "Light & Fresh", "Carb-Rich", "Treat")
            - confidence: "High", "Medium", or "Low"
            - coachTip: 1-2 warm, plain-English sentences tailored to the user's goal
            - items: array of detected foods, each with name, emoji (single food emoji), dietType ("VEG", "EGG", or "NON_VEG"), portionDescription (e.g. "1 medium bowl", "2 pieces"), grams (int), calories (int), proteinG (number), carbsG (number), fatG (number), fiberG (number), sugarG (number), sodiumMg (int)
        """.trimIndent()

        val body = buildRequestJson(prompt, base64Image)

        val response = runCatching { postJson(endpoint, cleanKey, body) }
            .getOrElse { ex ->
                return@withContext GeminiScanResult.Error(
                    "Couldn't reach Gemini right now.",
                    ex.localizedMessage ?: "Check your internet connection and try again."
                )
            }

        if (response.code !in 200..299) {
            val friendly = when (response.code) {
                400 -> "Gemini rejected the request or API key format."
                401, 403 -> "Your Gemini API key looks invalid or lacks access."
                404 -> "Model '$model' wasn't found. Try gemini-3.6-flash in Menu."
                429 -> "Rate limit reached — wait a few seconds and scan again."
                else -> "Gemini returned HTTP ${response.code}."
            }
            return@withContext GeminiScanResult.Error(friendly, extractApiError(response.body))
        }

        val parsed = runCatching {
            parseGeminiResponse(response.body, isDemo = false, photoPath = prepared.savedPath)
        }.getOrElse { ex ->
            return@withContext GeminiScanResult.Error(
                "Gemini replied in an unexpected format.",
                ex.localizedMessage ?: "Please retry scanning the photo."
            )
        }

        GeminiScanResult.Success(parsed)
    }

    suspend fun testConnection(apiKey: String, model: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            val cleanKey = apiKey.trim()
            if (cleanKey.isEmpty()) {
                return@withContext false to "Enter your Gemini API key first."
            }
            val cleanModel = model.trim().ifEmpty { "gemini-3.6-flash" }
            val endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent"
            val body = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", "Reply with just: OK"))
                        )
                    )
                )
            }.toString()

            val res = runCatching { postJson(endpoint, cleanKey, body) }
                .getOrElse { return@withContext false to "Network error: ${it.localizedMessage}" }

            if (res.code in 200..299) {
                true to "Connected to $cleanModel!"
            } else {
                false to "HTTP ${res.code}: ${extractApiError(res.body)}"
            }
        }

    fun parseGeminiResponse(
        rawApiResponse: String,
        isDemo: Boolean = false,
        photoPath: String? = null
    ): ScanDraft {
        val root = JSONObject(rawApiResponse)
        val candidates = root.getJSONArray("candidates")
        val parts = candidates.getJSONObject(0).getJSONObject("content").getJSONArray("parts")
        val textBuilder = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.getJSONObject(i)
            if (!part.optBoolean("thought", false) && part.has("text")) {
                textBuilder.append(part.getString("text"))
            }
        }
        val cleanJson = stripMarkdownFences(textBuilder.toString())
        val mealObj = JSONObject(cleanJson)

        val itemsArr = mealObj.optJSONArray("items") ?: JSONArray()
        val items = mutableListOf<MealItem>()
        for (i in 0 until itemsArr.length()) {
            val o = itemsArr.getJSONObject(i)
            val diet = runCatching {
                DietType.valueOf(o.optString("dietType", "VEG").uppercase())
            }.getOrDefault(DietType.VEG)
            val itemName = o.optString("name", "Food item ${i + 1}")
            val hint = FoodDatabase.findByNameHint(itemName)
            items.add(
                MealItem(
                    id = UUID.randomUUID().toString(),
                    name = itemName,
                    portionDescription = o.optString("portionDescription", "1 serving"),
                    grams = o.optInt("grams", 100).coerceAtLeast(1),
                    calories = o.optInt("calories", 0).coerceAtLeast(0),
                    proteinG = o.optDouble("proteinG", 0.0).coerceAtLeast(0.0),
                    carbsG = o.optDouble("carbsG", 0.0).coerceAtLeast(0.0),
                    fatG = o.optDouble("fatG", 0.0).coerceAtLeast(0.0),
                    fiberG = o.optDouble("fiberG", 0.0).coerceAtLeast(0.0),
                    sugarG = o.optDouble("sugarG", 0.0).coerceAtLeast(0.0),
                    sodiumMg = o.optInt("sodiumMg", 0).coerceAtLeast(0),
                    emoji = o.optString("emoji", hint?.emoji ?: "🍽️").ifBlank { hint?.emoji ?: "🍽️" },
                    dietType = if (o.has("dietType")) diet else (hint?.dietType ?: DietType.VEG),
                    category = hint?.category ?: FoodCategory.EVERYDAY
                )
            )
        }
        require(items.isNotEmpty()) { "No food items detected in response." }

        return ScanDraft(
            mealName = mealObj.optString("mealName", "Scanned Meal"),
            emoji = mealObj.optString("emoji", "🍽️").ifBlank { "🍽️" },
            healthTag = mealObj.optString("healthTag", "Balanced"),
            coachTip = mealObj.optString("coachTip", "Looks delicious — enjoy mindfully!"),
            confidence = mealObj.optString("confidence", "High"),
            isDemo = isDemo,
            photoPath = photoPath,
            items = items
        )
    }

    private fun stripMarkdownFences(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.startsWith("```")) {
            val firstNewline = trimmed.indexOf('\n')
            val lastFence = trimmed.lastIndexOf("```")
            if (firstNewline != -1 && lastFence > firstNewline) {
                return trimmed.substring(firstNewline + 1, lastFence).trim()
            }
        }
        return trimmed
    }

    private fun buildRequestJson(prompt: String, base64Jpeg: String): String {
        val itemSchema = JSONObject().apply {
            put("type", "OBJECT")
            put(
                "properties",
                JSONObject().apply {
                    put("name", JSONObject().put("type", "STRING"))
                    put("emoji", JSONObject().put("type", "STRING"))
                    put("dietType", JSONObject().put("type", "STRING"))
                    put("portionDescription", JSONObject().put("type", "STRING"))
                    put("grams", JSONObject().put("type", "INTEGER"))
                    put("calories", JSONObject().put("type", "INTEGER"))
                    put("proteinG", JSONObject().put("type", "NUMBER"))
                    put("carbsG", JSONObject().put("type", "NUMBER"))
                    put("fatG", JSONObject().put("type", "NUMBER"))
                    put("fiberG", JSONObject().put("type", "NUMBER"))
                    put("sugarG", JSONObject().put("type", "NUMBER"))
                    put("sodiumMg", JSONObject().put("type", "INTEGER"))
                }
            )
            put(
                "required",
                JSONArray().apply {
                    put("name"); put("portionDescription"); put("grams")
                    put("calories"); put("proteinG"); put("carbsG"); put("fatG")
                }
            )
        }

        val responseSchema = JSONObject().apply {
            put("type", "OBJECT")
            put(
                "properties",
                JSONObject().apply {
                    put("mealName", JSONObject().put("type", "STRING"))
                    put("emoji", JSONObject().put("type", "STRING"))
                    put("healthTag", JSONObject().put("type", "STRING"))
                    put("confidence", JSONObject().put("type", "STRING"))
                    put("coachTip", JSONObject().put("type", "STRING"))
                    put(
                        "items",
                        JSONObject().apply {
                            put("type", "ARRAY")
                            put("items", itemSchema)
                        }
                    )
                }
            )
            put(
                "required",
                JSONArray().apply {
                    put("mealName"); put("emoji"); put("healthTag")
                    put("confidence"); put("coachTip"); put("items")
                }
            )
        }

        val parts = JSONArray().apply {
            put(JSONObject().put("text", prompt))
            put(
                JSONObject().put(
                    "inline_data",
                    JSONObject().apply {
                        put("mime_type", "image/jpeg")
                        put("data", base64Jpeg)
                    }
                )
            )
        }

        return JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().put("parts", parts)))
            // Note: Keep sampling defaults untouched for Gemini 3.x models.
            put(
                "generationConfig",
                JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("responseSchema", responseSchema)
                }
            )
        }.toString()
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun postJson(endpoint: String, apiKey: String, jsonBody: String): HttpResponse {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 45_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("x-goog-api-key", apiKey)
        }
        try {
            conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { BufferedReader(InputStreamReader(it)).use(BufferedReader::readText) }
                .orEmpty()
            return HttpResponse(code, body)
        } finally {
            conn.disconnect()
        }
    }

    private fun extractApiError(body: String): String {
        return runCatching {
            JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("").ifBlank { body.take(180) }
    }

    private data class PreparedImage(val jpegBytes: ByteArray, val savedPath: String?)

    private fun prepareImage(context: Context, uri: Uri): PreparedImage {
        val original = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: error("Unable to decode image")

        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            runCatching {
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL

        val rotated = rotateIfNeeded(original, orientation)
        val scaled = scaleDown(rotated, maxDimension = 1024)

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        val bytes = out.toByteArray()

        val savedPath = runCatching {
            val dir = File(context.filesDir, "meal_photos").apply { mkdirs() }
            val file = File(dir, "meal_${UUID.randomUUID()}.jpg")
            FileOutputStream(file).use { it.write(bytes) }
            file.absolutePath
        }.getOrNull()

        return PreparedImage(bytes, savedPath)
    }

    private fun rotateIfNeeded(bitmap: Bitmap, orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun scaleDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / maxSide.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    /**
     * Rich sample meals so non-tech users can test the full scanning, portion scaling,
     * and editing flow instantly before even adding a Gemini API key.
     */
    val SAMPLE_MEALS: List<ScanDraft> = listOf(
        ScanDraft(
            mealName = "Masala Dosa & Sambar",
            emoji = "🥞",
            healthTag = "Balanced",
            coachTip = "Classic South Indian comfort! Adding a boiled egg or extra sambar boosts protein for longer fullness.",
            confidence = "Demo Sample",
            isDemo = true,
            items = listOf(
                MealItem("s1", "Crispy Masala Dosa", "1 large dosa", 180, 320, 6.5, 48.0, 11.0, 3.5, 1.5, 460, "🌯", DietType.VEG, FoodCategory.SOUTH_INDIAN),
                MealItem("s2", "Vegetable Sambar", "1 medium katori", 150, 95, 4.5, 14.0, 2.2, 4.0, 2.1, 390, "🍲", DietType.VEG, FoodCategory.SOUTH_INDIAN),
                MealItem("s3", "Coconut Chutney", "2 tbsp", 35, 70, 1.0, 3.0, 6.0, 1.5, 0.8, 170, "🥥", DietType.VEG, FoodCategory.SOUTH_INDIAN)
            )
        ),
        ScanDraft(
            mealName = "Paneer Tikka & Roti Plate",
            emoji = "🧀",
            healthTag = "High Protein",
            coachTip = "Great protein punch from the paneer! Perfect for keeping muscles strong whether losing or gaining.",
            confidence = "Demo Sample",
            isDemo = true,
            items = listOf(
                MealItem("p1", "Grilled Paneer Tikka", "5 pieces", 150, 310, 24.0, 6.0, 21.0, 0.5, 2.0, 575, "🍢", DietType.VEG, FoodCategory.NORTH_INDIAN),
                MealItem("p2", "Whole Wheat Roti", "2 medium rotis", 80, 210, 6.8, 39.0, 2.0, 5.2, 0.4, 180, "🫓", DietType.VEG, FoodCategory.NORTH_INDIAN),
                MealItem("p3", "Mint Cucumber Salad", "1 bowl", 100, 32, 1.4, 6.0, 0.4, 2.2, 3.0, 15, "🥗", DietType.VEG, FoodCategory.EVERYDAY)
            )
        ),
        ScanDraft(
            mealName = "Chicken & Rice Power Bowl",
            emoji = "🍗",
            healthTag = "High Protein",
            coachTip = "Super balanced fuel — lean protein, steady carbs, and fresh greens. Slide to 1.5× if you're on a gain plan!",
            confidence = "Demo Sample",
            isDemo = true,
            items = listOf(
                MealItem("c1", "Grilled Chicken Breast", "150 g cooked", 150, 248, 46.5, 0.0, 5.4, 0.0, 0.0, 111, "🍗", DietType.NON_VEG, FoodCategory.PROTEIN),
                MealItem("c2", "Steamed Jasmine Rice", "1 cup", 160, 205, 4.2, 44.5, 0.4, 0.8, 0.1, 8, "🍚", DietType.VEG, FoodCategory.EVERYDAY),
                MealItem("c3", "Roasted Veggies & Drizzle", "1 cup", 120, 95, 2.8, 12.0, 4.2, 3.8, 4.5, 190, "🥗", DietType.VEG, FoodCategory.EVERYDAY)
            )
        ),
        ScanDraft(
            mealName = "Dal Tadka, Jeera Rice & Curd",
            emoji = "🍛",
            healthTag = "Comfort & Fiber",
            coachTip = "Great fiber and probiotics from curd! Swap half the rice for salad if you want a lighter deficit day.",
            confidence = "Demo Sample",
            isDemo = true,
            items = listOf(
                MealItem("d1", "Yellow Dal Tadka", "1 big bowl", 200, 210, 11.5, 27.0, 6.2, 6.5, 1.4, 465, "🍛", DietType.VEG, FoodCategory.NORTH_INDIAN),
                MealItem("d2", "Jeera Rice", "1 cup", 150, 225, 4.5, 41.0, 4.5, 1.2, 0.2, 180, "🍚", DietType.VEG, FoodCategory.EVERYDAY),
                MealItem("d3", "Plain Curd (Dahi)", "1 small katori", 100, 62, 3.5, 4.7, 3.3, 0.0, 4.5, 46, "🥛", DietType.VEG, FoodCategory.EVERYDAY)
            )
        ),
        ScanDraft(
            mealName = "Avocado Toast & Boiled Eggs",
            emoji = "🥑",
            healthTag = "Light & Fresh",
            coachTip = "Healthy fats + quality protein keep morning cravings quiet for hours.",
            confidence = "Demo Sample",
            isDemo = true,
            items = listOf(
                MealItem("a1", "Sourdough Toast", "2 slices", 70, 185, 7.0, 35.0, 1.8, 2.6, 2.8, 290, "🍞", DietType.VEG, FoodCategory.EVERYDAY),
                MealItem("a2", "Mashed Avocado", "1/2 medium", 75, 120, 1.5, 6.4, 11.0, 5.0, 0.5, 5, "🥑", DietType.VEG, FoodCategory.EVERYDAY),
                MealItem("a3", "Boiled Eggs", "2 large eggs", 100, 155, 12.6, 1.1, 10.6, 0.0, 1.1, 124, "🥚", DietType.EGG, FoodCategory.PROTEIN)
            )
        ),
        ScanDraft(
            mealName = "Banana Peanut Smoothie",
            emoji = "🥤",
            healthTag = "Energy Boost",
            coachTip = "Quick, delicious, and super easy for post-workout recovery or hitting your weight-gain target.",
            confidence = "Demo Sample",
            isDemo = true,
            items = listOf(
                MealItem("b1", "Ripe Banana", "1 large", 125, 112, 1.4, 28.5, 0.4, 3.2, 15.0, 1, "🍌", DietType.VEG, FoodCategory.FRUITS),
                MealItem("b2", "Peanut Butter", "1.5 tbsp", 24, 142, 6.0, 4.8, 12.0, 1.5, 2.1, 98, "🥜", DietType.VEG, FoodCategory.EVERYDAY),
                MealItem("b3", "Milk (Toned)", "250 ml", 250, 125, 8.2, 12.0, 4.8, 0.0, 12.0, 105, "🥛", DietType.VEG, FoodCategory.SNACKS_DRINKS)
            )
        )
    )
}
