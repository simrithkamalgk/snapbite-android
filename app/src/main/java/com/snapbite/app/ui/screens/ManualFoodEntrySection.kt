package com.snapbite.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapbite.app.data.DietType
import com.snapbite.app.data.FoodCatalogItem
import com.snapbite.app.data.FoodCategory
import com.snapbite.app.data.FoodDatabase
import com.snapbite.app.data.MealItem
import com.snapbite.app.data.MealSlot
import com.snapbite.app.ui.components.DietDotBadge
import com.snapbite.app.ui.components.FoodThumbnail
import com.snapbite.app.ui.components.MacroSplitStrip
import com.snapbite.app.ui.components.NutritionGridBox
import com.snapbite.app.ui.components.SnapCard
import com.snapbite.app.ui.theme.SnapColors
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Rich manual food logger with:
 * - Instant search across 50+ Indian & global staples
 * - Category filter chips + small appetizing dish thumbnails + veg/egg/non-veg dots
 * - Live portion scaler by serving unit (0.5x..5x) OR exact grams
 * - Full nutrition breakdown (calories, P, C, F, fiber, sugar, sodium)
 * - Multi-item plate tray ("2 Idlis + 1 katori Sambar + 2 tbsp Chutney")
 * - Custom entry mode for foods not yet in the catalog
 */
@Composable
fun ManualFoodEntrySection(
    selectedSlot: MealSlot,
    onSlotChange: (MealSlot) -> Unit,
    onSaveCatalogItems: (List<MealItem>, MealSlot) -> Unit,
    onSaveCustomMeal: (String, Int, Double, Double, Double, MealSlot, String, DietType) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<FoodCategory?>(null) }
    var showCustomForm by remember { mutableStateOf(false) }
    var activeFood by remember { mutableStateOf<FoodCatalogItem?>(null) }
    val plateItems = remember { mutableStateListOf<MealItem>() }

    // Meal slot picker always visible at the top
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MealSlot.entries.forEach { slot ->
            FilterChip(
                selected = selectedSlot == slot,
                onClick = { onSlotChange(slot) },
                label = { Text("${slot.emoji} ${slot.label}") }
            )
        }
    }

    // Current Plate Tray (when user added 1+ items)
    if (plateItems.isNotEmpty() && activeFood == null) {
        val totalCals = plateItems.sumOf { it.calories }
        val totalP = plateItems.sumOf { it.proteinG }
        val totalC = plateItems.sumOf { it.carbsG }
        val totalF = plateItems.sumOf { it.fatG }
        SnapCard(containerColor = SnapColors.EmeraldDark) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "YOUR ${selectedSlot.label.uppercase()} PLATE (${plateItems.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = SnapColors.EmeraldSoft,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "$totalCals kcal  •  P ${totalP.toInt()}g  C ${totalC.toInt()}g  F ${totalF.toInt()}g",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    TextButton(onClick = { plateItems.clear() }) {
                        Text("Clear", color = SnapColors.EmeraldSoft)
                    }
                }
                plateItems.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodThumbnail(
                                emoji = item.emoji,
                                category = item.category,
                                dietType = item.dietType,
                                size = 34.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${item.portionDescription} (${item.grams}g)", style = MaterialTheme.typography.labelSmall, color = SnapColors.EmeraldSoft)
                            }
                            Text("${item.calories}", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { plateItems.remove(item) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = SnapColors.EmeraldSoft, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        onSaveCatalogItems(plateItems.toList(), selectedSlot)
                        plateItems.clear()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Plate to ${selectedSlot.label}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Toggle between Food Catalog & Custom Entry
    if (activeFood != null) {
        FoodPortionDetailCard(
            food = activeFood!!,
            selectedSlot = selectedSlot,
            onBack = { activeFood = null },
            onAddToPlate = { scaledItem ->
                plateItems.add(scaledItem)
                activeFood = null
            },
            onSaveNow = { scaledItem ->
                val all = plateItems.toList() + scaledItem
                onSaveCatalogItems(all, selectedSlot)
                plateItems.clear()
                activeFood = null
            }
        )
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = !showCustomForm,
            onClick = { showCustomForm = false },
            label = { Text("Food Catalog (${FoodDatabase.items.size})") },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            selected = showCustomForm,
            onClick = { showCustomForm = true },
            label = { Text("Custom Item") },
            modifier = Modifier.weight(1f)
        )
    }

    if (showCustomForm) {
        CustomFoodForm(selectedSlot = selectedSlot, onSave = onSaveCustomMeal)
        return
    }

    // Search Bar
    OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search food") },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                }
            }
        },
        placeholder = { Text("Search idli, dosa, dal, paneer, chicken, chai...") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    )

    // Category Chips
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { selectedCategory = null },
            label = { Text("All") }
        )
        FoodCategory.entries.forEach { cat ->
            FilterChip(
                selected = selectedCategory == cat,
                onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                label = { Text("${cat.emoji} ${cat.label}") }
            )
        }
    }

    val results = remember(searchQuery, selectedCategory) {
        FoodDatabase.search(searchQuery, selectedCategory)
    }

    if (results.isEmpty()) {
        SnapCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🔍", fontSize = 32.sp)
                Spacer(Modifier.height(6.dp))
                Text("No match for \"$searchQuery\"", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Switch to Custom Item to add it in seconds.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                FilledTonalButton(onClick = { showCustomForm = true }) {
                    Text("Add Custom Item")
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            results.forEach { food ->
                FoodCatalogRow(
                    food = food,
                    onClick = { activeFood = food },
                    onQuickAddOne = {
                        plateItems.add(food.toScaledMealItem(1.0))
                    }
                )
            }
        }
    }
}

@Composable
private fun FoodCatalogRow(
    food: FoodCatalogItem,
    onClick: () -> Unit,
    onQuickAddOne: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoodThumbnail(
                emoji = food.emoji,
                category = food.category,
                dietType = food.dietType,
                size = 54.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    food.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "1 ${food.unitName} (${food.gramsPerUnit}g)  •  ${food.healthTag}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniMacroTag("P ${fmtG(food.proteinPerUnit)}g", SnapColors.Protein)
                    MiniMacroTag("C ${fmtG(food.carbsPerUnit)}g", SnapColors.Carbs)
                    MiniMacroTag("F ${fmtG(food.fatPerUnit)}g", SnapColors.Fat)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${food.caloriesPerUnit}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = SnapColors.EmeraldSoft,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable(onClick = onQuickAddOne)
                ) {
                    Text(
                        "+ Add",
                        style = MaterialTheme.typography.labelSmall,
                        color = SnapColors.EmeraldDark,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniMacroTag(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.11f)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun FoodPortionDetailCard(
    food: FoodCatalogItem,
    selectedSlot: MealSlot,
    onBack: () -> Unit,
    onAddToPlate: (MealItem) -> Unit,
    onSaveNow: (MealItem) -> Unit
) {
    var byGrams by remember(food.id) { mutableStateOf(false) }
    var units by remember(food.id) { mutableDoubleStateOf(1.0) }
    var grams by remember(food.id) { mutableIntStateOf(food.gramsPerUnit) }

    val scaled = if (byGrams) food.toScaledMealItemByGrams(grams) else food.toScaledMealItem(units)

    SnapCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FoodThumbnail(
                    emoji = food.emoji,
                    category = food.category,
                    dietType = food.dietType,
                    size = 66.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(
                        "${food.category.label}  •  ${food.dietType.label}  •  ${food.healthTag}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${scaled.calories} kcal for ${scaled.portionDescription} (${scaled.grams} g)",
                        style = MaterialTheme.typography.labelLarge,
                        color = SnapColors.EmeraldDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                TextButton(onClick = onBack) { Text("Back") }
            }

            // Toggle unit vs exact grams
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !byGrams,
                    onClick = {
                        byGrams = false
                        units = (grams.toDouble() / food.gramsPerUnit.coerceAtLeast(1)).coerceIn(0.5, 10.0)
                        units = (units * 2).roundToInt() / 2.0
                    },
                    label = { Text("By ${food.unitName}") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = byGrams,
                    onClick = {
                        byGrams = true
                        grams = (food.gramsPerUnit * units).roundToInt().coerceAtLeast(10)
                    },
                    label = { Text("By grams (g)") },
                    modifier = Modifier.weight(1f)
                )
            }

            if (!byGrams) {
                // Quick unit presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0.5 to "½", 1.0 to "1", 1.5 to "1½", 2.0 to "2", 3.0 to "3").forEach { (u, lbl) ->
                        FilterChip(
                            selected = units == u,
                            onClick = { units = u },
                            label = { Text(lbl, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Servings (${food.unitPlural})", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            onClick = { units = (units - 0.5).coerceAtLeast(0.5) },
                            modifier = Modifier.size(36.dp)
                        ) { Icon(Icons.Rounded.Remove, contentDescription = "Less") }
                        Text(
                            scaled.portionDescription,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        FilledTonalIconButton(
                            onClick = { units = (units + 0.5).coerceAtMost(10.0) },
                            modifier = Modifier.size(36.dp)
                        ) { Icon(Icons.Rounded.Add, contentDescription = "More") }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Exact weight", style = MaterialTheme.typography.labelLarge)
                    Text("${grams} g", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = SnapColors.EmeraldDark)
                }
                Slider(
                    value = grams.toFloat(),
                    onValueChange = { grams = ((it / 5f).roundToInt() * 5).coerceAtLeast(10) },
                    valueRange = 10f..(food.gramsPerUnit * 5).coerceAtLeast(300).toFloat()
                )
            }

            // Live Macro Split Bar & Full Nutrition Grid
            MacroSplitStrip(scaled.proteinG, scaled.carbsG, scaled.fatG)
            NutritionGridBox(
                proteinG = scaled.proteinG,
                carbsG = scaled.carbsG,
                fatG = scaled.fatG,
                fiberG = scaled.fiberG,
                sugarG = scaled.sugarG,
                sodiumMg = scaled.sodiumMg
            )

            if (food.tip.isNotBlank()) {
                Surface(shape = RoundedCornerShape(12.dp), color = SnapColors.MintTint, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "💡 ${food.tip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SnapColors.EmeraldDark,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onAddToPlate(scaled) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("+ Add to Plate", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onSaveNow(scaled) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Log ${selectedSlot.label}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CustomFoodForm(
    selectedSlot: MealSlot,
    onSave: (String, Int, Double, Double, Double, MealSlot, String, DietType) -> Unit
) {
    val emojiOptions = listOf("🍽️", "🍛", "🥗", "🥪", "🍜", "🍕", "🥤", "🍰", "🥚", "🍗")
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🍽️") }
    var dietType by remember { mutableStateOf(DietType.VEG) }

    SnapCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FoodThumbnail(emoji = emoji, dietType = dietType, size = 54.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Custom Food Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Pick a thumbnail & type your values.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                emojiOptions.forEach { e ->
                    FilterChip(
                        selected = emoji == e,
                        onClick = { emoji = e },
                        label = { Text(e, fontSize = 18.sp) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DietType.entries.forEach { dt ->
                    FilterChip(
                        selected = dietType == dt,
                        onClick = { dietType = dt },
                        leadingIcon = { DietDotBadge(dt) },
                        label = { Text(dt.label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Meal name") },
                placeholder = { Text("e.g., Homemade Khichdi") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = calories,
                onValueChange = { calories = it.filter(Char::isDigit) },
                label = { Text("Calories (kcal)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it },
                    label = { Text("Protein g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it },
                    label = { Text("Carbs g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it },
                    label = { Text("Fat g") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    val calVal = calories.toIntOrNull() ?: 0
                    if (calVal > 0) {
                        onSave(
                            name, calVal,
                            protein.toDoubleOrNull() ?: 0.0,
                            carbs.toDoubleOrNull() ?: 0.0,
                            fat.toDoubleOrNull() ?: 0.0,
                            selectedSlot, emoji, dietType
                        )
                    }
                },
                enabled = (calories.toIntOrNull() ?: 0) > 0,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Add to ${selectedSlot.label}", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun fmtG(v: Double): String {
    return if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
}
