package com.snapbite.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.snapbite.app.data.DayActivity
import com.snapbite.app.data.GoalMode
import com.snapbite.app.data.WeightLog
import com.snapbite.app.ui.theme.SnapColors
import java.util.Locale
import kotlin.math.abs

@Composable
fun CalorieBudgetRing(
    consumed: Int,
    target: Int,
    burned: Int,
    goalMode: GoalMode,
    modifier: Modifier = Modifier,
    size: Dp = 196.dp
) {
    val effectiveGoal = target + burned
    val remaining = effectiveGoal - consumed
    val progressRaw = if (effectiveGoal > 0) consumed.toFloat() / effectiveGoal.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressRaw.coerceIn(0f, 1.0f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )
    val isOver = remaining < 0
    val ringColors = when {
        isOver && goalMode == GoalMode.LOSE -> listOf(SnapColors.Citrus, SnapColors.CitrusDeep)
        goalMode == GoalMode.GAIN -> listOf(SnapColors.Protein, SnapColors.EmeraldBright)
        else -> listOf(SnapColors.Emerald, SnapColors.EmeraldBright)
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 17.dp.toPx()
            val inset = strokeWidth / 2f + 4.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Background track
            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            // Animated fill arc
            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(ringColors),
                    startAngle = 135f,
                    sweepAngle = 270f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = when {
                    isOver && goalMode == GoalMode.LOSE -> "OVER BY"
                    isOver && goalMode == GoalMode.GAIN -> "GOAL HIT +"
                    goalMode == GoalMode.GAIN -> "TO REACH GOAL"
                    else -> "CALORIES LEFT"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${abs(remaining)}",
                style = MaterialTheme.typography.displaySmall,
                color = if (isOver && goalMode == GoalMode.LOSE) {
                    SnapColors.CitrusDeep
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = "kcal of $effectiveGoal",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    currentG: Double,
    targetG: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val ratio = if (targetG > 0) (currentG / targetG.toDouble()).toFloat() else 0f
    val anim by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "macro_$label"
    )
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${currentG.toInt()}/${targetG}g",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { anim },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.16f)
        )
    }
}

@Composable
fun WeightLineChart(
    logs: List<WeightLog>,
    goalWeightKg: Double,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val goalColor = SnapColors.Citrus
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    if (logs.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(170.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Log your first weight to start your trend line.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val values = logs.map { it.weightKg } + goalWeightKg
    val rawMin = values.minOrNull() ?: 60.0
    val rawMax = values.maxOrNull() ?: 80.0
    val pad = ((rawMax - rawMin) * 0.25).coerceAtLeast(1.0)
    val minY = rawMin - pad
    val maxY = rawMax + pad
    val range = (maxY - minY).coerceAtLeast(1.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .padding(horizontal = 4.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftPad = 8.dp.toPx()
                val rightPad = 8.dp.toPx()
                val topPad = 14.dp.toPx()
                val bottomPad = 14.dp.toPx()
                val w = size.width - leftPad - rightPad
                val h = size.height - topPad - bottomPad

                fun yFor(kg: Double): Float {
                    val norm = ((kg - minY) / range).toFloat()
                    return topPad + h * (1f - norm)
                }

                // Subtle horizontal grid lines
                repeat(3) { i ->
                    val y = topPad + h * (i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(leftPad, y),
                        end = Offset(size.width - rightPad, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Goal weight dashed line
                val goalY = yFor(goalWeightKg)
                drawLine(
                    color = goalColor,
                    start = Offset(leftPad, goalY),
                    end = Offset(size.width - rightPad, goalY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                )

                val points = logs.mapIndexed { idx, log ->
                    val x = if (logs.size == 1) {
                        leftPad + w / 2f
                    } else {
                        leftPad + w * (idx.toFloat() / (logs.size - 1).toFloat())
                    }
                    Offset(x, yFor(log.weightKg))
                }

                if (points.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, topPad + h)
                        lineTo(points.first().x, topPad + h)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(primaryColor.copy(alpha = 0.25f), Color.Transparent),
                            startY = topPad,
                            endY = topPad + h
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                points.forEachIndexed { i, pt ->
                    val isLast = i == points.lastIndex
                    drawCircle(
                        color = Color.White,
                        radius = if (isLast) 7.dp.toPx() else 4.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = if (isLast) 4.8.dp.toPx() else 3.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Start: ${String.format(Locale.US, "%.1f", logs.first().weightKg)} kg",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Goal line: ${String.format(Locale.US, "%.1f", goalWeightKg)} kg",
                style = MaterialTheme.typography.labelSmall,
                color = SnapColors.CitrusDeep,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Now: ${String.format(Locale.US, "%.1f", logs.last().weightKg)} kg",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun WeeklyCalorieBarChart(
    days: List<DayActivity>,
    targetCalories: Int,
    maintenanceCalories: Int,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(
        days.maxOfOrNull { it.caloriesIn } ?: 0,
        targetCalories,
        maintenanceCalories,
        1500
    ) * 1.15f

    val hitColor = SnapColors.Emerald
    val loggedColor = SnapColors.Citrus
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val targetLineColor = MaterialTheme.colorScheme.primary

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .padding(horizontal = 6.dp)
        ) {
            val h = size.height
            val slotW = size.width / days.size.coerceAtLeast(1)
            val barW = slotW * 0.56f

            // Target reference dashed line
            val targetY = h * (1f - (targetCalories / maxVal))
            drawLine(
                color = targetLineColor.copy(alpha = 0.7f),
                start = Offset(0f, targetY),
                end = Offset(size.width, targetY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            )

            days.forEachIndexed { idx, day ->
                val x = idx * slotW + (slotW - barW) / 2f
                val barH = if (day.caloriesIn > 0) {
                    (h * (day.caloriesIn / maxVal)).coerceAtLeast(10.dp.toPx())
                } else {
                    8.dp.toPx()
                }
                val color = when {
                    !day.loggedMeals -> emptyColor
                    day.hitTarget -> hitColor
                    else -> loggedColor
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, h - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            days.forEach { day ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = day.dayLetter,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (day.loggedMeals) FontWeight.Bold else FontWeight.Normal,
                        color = if (day.loggedMeals) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = if (day.caloriesIn > 0) "${day.caloriesIn / 100}00" else "–",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
