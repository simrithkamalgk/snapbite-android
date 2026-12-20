package com.snapbite.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.snapbite.app.data.ExerciseLog
import com.snapbite.app.data.StreakInfo
import com.snapbite.app.ui.theme.SnapColors
import java.util.UUID

@Composable
fun SnapCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
fun StreakPill(
    streakDays: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(99.dp))
            .clickable(onClick = onClick),
        color = SnapColors.CitrusSoft,
        border = BorderStroke(1.dp, SnapColors.Citrus.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(99.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = "Streak",
                tint = SnapColors.CitrusDeep,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "$streakDays day${if (streakDays == 1) "" else "s"}",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF7C2D12),
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun WaterTrackerCard(
    glasses: Int,
    target: Int,
    onAdjust: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val hit = glasses >= target
    SnapCard(
        modifier = modifier,
        containerColor = if (hit) SnapColors.WaterSoft.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💧", fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Water",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "$glasses of $target glasses (${glasses * 250} ml)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = { onAdjust(glasses - 1) },
                        enabled = glasses > 0,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Remove water", modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    FilledTonalIconButton(
                        onClick = { onAdjust(glasses + 1) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add water", modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val dots = target.coerceIn(4, 12)
                for (i in 1..dots) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                if (i <= glasses) SnapColors.Water
                                else SnapColors.Water.copy(alpha = 0.16f)
                            )
                            .clickable { onAdjust(i) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreakSheet(
    streak: StreakInfo,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(SnapColors.CitrusSoft),
                contentAlignment = Alignment.Center
            ) {
                Text("🔥", fontSize = 36.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "${streak.currentStreak}-Day Streak!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Best: ${streak.bestStreak} days  •  ${streak.freezeTokensAvailable} Streak Freeze left",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                streak.last7Days.forEach { day ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        day.loggedMeals -> SnapColors.Citrus
                                        day.usedFreeze -> SnapColors.Water
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    day.loggedMeals -> "🔥"
                                    day.usedFreeze -> "❄️"
                                    else -> "·"
                                },
                                fontSize = if (day.loggedMeals || day.usedFreeze) 16.sp else 20.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            day.dayLetter,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SnapColors.MintTint,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Log any meal each day to grow your flame. Every 7 days logged earns a free Streak Freeze for busy days!",
                    style = MaterialTheme.typography.bodySmall,
                    color = SnapColors.EmeraldDark,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Keep it going!")
            }
        }
    }
}

private data class ExercisePreset(val name: String, val emoji: String, val kcalPerMin: Double)

private val EXERCISE_PRESETS = listOf(
    ExercisePreset("Brisk Walk", "🚶", 5.0),
    ExercisePreset("Running", "🏃", 10.0),
    ExercisePreset("Gym / Weights", "🏋️", 6.5),
    ExercisePreset("Cycling", "🚴", 8.0),
    ExercisePreset("Yoga", "🧘", 3.5),
    ExercisePreset("Sports", "⚽", 8.5)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExerciseSheet(
    dateStr: String,
    onAdd: (ExerciseLog) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(EXERCISE_PRESETS.first()) }
    var minutes by remember { mutableIntStateOf(30) }
    var customName by remember { mutableStateOf("") }
    val burned = (selected.kcalPerMin * minutes).toInt()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                "Log Activity",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Burned calories add room to your daily budget.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EXERCISE_PRESETS.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { preset ->
                            FilterChip(
                                selected = selected == preset,
                                onClick = { selected = preset },
                                label = {
                                    Text(
                                        "${preset.emoji} ${preset.name.substringBefore(" ")}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = customName,
                onValueChange = { customName = it },
                label = { Text("Activity name (optional)") },
                placeholder = { Text(selected.name) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Duration", style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = { minutes = (minutes - 5).coerceAtLeast(5) }
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                    }
                    Text(
                        "$minutes min",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    FilledTonalIconButton(
                        onClick = { minutes = (minutes + 5).coerceAtMost(240) }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase")
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SnapColors.EmeraldSoft.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Estimated burn", style = MaterialTheme.typography.bodyMedium, color = SnapColors.EmeraldDark)
                    Text(
                        "+$burned kcal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SnapColors.EmeraldDark
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        onAdd(
                            ExerciseLog(
                                id = UUID.randomUUID().toString(),
                                date = dateStr,
                                name = customName.trim().ifEmpty { selected.name },
                                emoji = selected.emoji,
                                minutes = minutes,
                                caloriesBurned = burned
                            )
                        )
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Add Activity")
                }
            }
        }
    }
}
