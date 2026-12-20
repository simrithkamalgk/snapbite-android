package com.snapbite.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapbite.app.data.DietType
import com.snapbite.app.data.FoodCategory
import com.snapbite.app.data.MealEntry
import com.snapbite.app.ui.theme.SnapColors
import java.io.File
import java.util.Locale

private fun categoryGradient(category: FoodCategory): List<Color> = when (category) {
    FoodCategory.SOUTH_INDIAN -> listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A))
    FoodCategory.NORTH_INDIAN -> listOf(Color(0xFFFFEDD5), Color(0xFFFED7AA))
    FoodCategory.PROTEIN -> listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD))
    FoodCategory.EVERYDAY -> listOf(Color(0xFFDCFCE7), Color(0xFFBBF7D0))
    FoodCategory.FRUITS -> listOf(Color(0xFFFFE4E6), Color(0xFFFECDD3))
    FoodCategory.SNACKS_DRINKS -> listOf(Color(0xFFEDE9FE), Color(0xFFDDD6FE))
}

/**
 * Small appetizing dish thumbnail:
 * - Renders the real saved meal photo when [photoPath] exists on disk.
 * - Otherwise renders a warm category-gradient dish tile with a subtle inner plate highlight
 *   and an optional Indian veg/egg/non-veg indicator dot.
 */
@Composable
fun FoodThumbnail(
    emoji: String,
    category: FoodCategory = FoodCategory.EVERYDAY,
    dietType: DietType? = null,
    photoPath: String? = null,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(photoPath) {
        if (!photoPath.isNullOrBlank()) {
            runCatching {
                val f = File(photoPath)
                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
            }.getOrNull()
        } else null
    }

    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(categoryGradient(category)))
            .border(1.dp, Color.Black.copy(alpha = 0.06f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Meal photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Subtle white plate ring behind dish icon
            Box(
                modifier = Modifier
                    .size(size * 0.74f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.62f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji.ifBlank { "🍽️" },
                    fontSize = (size.value * 0.44f).sp
                )
            }
        }

        if (dietType != null) {
            DietDotBadge(
                dietType = dietType,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            )
        }
    }
}

/** Standard Indian Veg (green), Egg (amber), Non-Veg (red) square indicator badge. */
@Composable
fun DietDotBadge(
    dietType: DietType,
    modifier: Modifier = Modifier
) {
    val color = when (dietType) {
        DietType.VEG -> Color(0xFF15803D)
        DietType.EGG -> Color(0xFFD97706)
        DietType.NON_VEG -> Color(0xFFB91C1C)
    }
    Box(
        modifier = modifier
            .size(12.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color.White)
            .border(1.2.dp, color, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(5.5.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun MacroSplitStrip(
    proteinG: Double,
    carbsG: Double,
    fatG: Double,
    modifier: Modifier = Modifier
) {
    val pCal = (proteinG * 4.0).coerceAtLeast(0.0)
    val cCal = (carbsG * 4.0).coerceAtLeast(0.0)
    val fCal = (fatG * 9.0).coerceAtLeast(0.0)
    val total = (pCal + cCal + fCal).coerceAtLeast(1.0)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (pCal > 0) Box(Modifier.weight((pCal / total).toFloat().coerceAtLeast(0.01f)).fillMaxSize().background(SnapColors.Protein))
        if (cCal > 0) Box(Modifier.weight((cCal / total).toFloat().coerceAtLeast(0.01f)).fillMaxSize().background(SnapColors.Carbs))
        if (fCal > 0) Box(Modifier.weight((fCal / total).toFloat().coerceAtLeast(0.01f)).fillMaxSize().background(SnapColors.Fat))
    }
}

@Composable
fun NutritionGridBox(
    proteinG: Double,
    carbsG: Double,
    fatG: Double,
    fiberG: Double,
    sugarG: Double,
    sodiumMg: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailTile("Protein", "${fmt1(proteinG)} g", SnapColors.Protein, Modifier.weight(1f))
            DetailTile("Carbs", "${fmt1(carbsG)} g", SnapColors.Carbs, Modifier.weight(1f))
            DetailTile("Fat", "${fmt1(fatG)} g", SnapColors.Fat, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DetailTile("Fiber", "${fmt1(fiberG)} g", SnapColors.Emerald, Modifier.weight(1f))
            DetailTile("Sugar", "${fmt1(sugarG)} g", Color(0xFF9333EA), Modifier.weight(1f))
            DetailTile("Sodium", "$sodiumMg mg", Color(0xFF475569), Modifier.weight(1f))
        }
    }
}

@Composable
private fun DetailTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Full breakdown sheet shown when a user taps any logged meal on Home.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealDetailsSheet(
    meal: MealEntry,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val firstCategory = meal.items.firstOrNull()?.category ?: FoodCategory.EVERYDAY
    val firstDiet = meal.items.firstOrNull()?.dietType
    val totalGrams = meal.items.sumOf { it.grams }
    val fiberVal = if (meal.fiberG > 0) meal.fiberG else meal.items.sumOf { it.fiberG }
    val sugarVal = if (meal.sugarG > 0) meal.sugarG else meal.items.sumOf { it.sugarG }
    val sodiumVal = if (meal.sodiumMg > 0) meal.sodiumMg else meal.items.sumOf { it.sodiumMg }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FoodThumbnail(
                    emoji = meal.emoji,
                    category = firstCategory,
                    dietType = firstDiet,
                    photoPath = meal.photoPath,
                    size = 64.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(meal.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "${meal.slot.emoji} ${meal.slot.label}  •  ${meal.healthTag}${if (totalGrams > 0) "  •  ~$totalGrams g" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${meal.calories}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = SnapColors.EmeraldDark)
                    Text("kcal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            MacroSplitStrip(meal.proteinG, meal.carbsG, meal.fatG)

            NutritionGridBox(
                proteinG = meal.proteinG,
                carbsG = meal.carbsG,
                fatG = meal.fatG,
                fiberG = fiberVal,
                sugarG = sugarVal,
                sodiumMg = sodiumVal
            )

            if (meal.coachTip.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SnapColors.MintTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SnapColors.Emerald, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(meal.coachTip, style = MaterialTheme.typography.bodySmall, color = SnapColors.EmeraldDark)
                    }
                }
            }

            if (meal.items.isNotEmpty()) {
                Text("Items in this meal (${meal.items.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                SnapCard {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        meal.items.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FoodThumbnail(
                                    emoji = item.emoji,
                                    category = item.category,
                                    dietType = item.dietType,
                                    size = 42.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${item.portionDescription} (${item.grams} g)  •  P ${fmt1(item.proteinG)}g  C ${fmt1(item.carbsG)}g  F ${fmt1(item.fatG)}g",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${item.calories} kcal",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            if (idx < meal.items.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    onDelete()
                    onDismiss()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Remove Meal")
            }
        }
    }
}

private fun fmt1(v: Double): String {
    return if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
}
