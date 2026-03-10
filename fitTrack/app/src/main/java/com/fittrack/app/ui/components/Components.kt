package com.fittrack.app.ui.components

// FIX #1: Removed custom Modifier.clip() – use androidx.compose.ui.draw.clip everywhere
// FIX #2: animateFloatAsState → rememberInfiniteTransition for LiveMetricCard beat animation
// FIX #3: LinearProgressIndicator uses lambda progress = { progress } (non-deprecated Material3 API)
// FIX #4: Removed unused import kotlinx.coroutines.delay
// FIX #19: Removed graphicsLayer clip helper (graphicsLayer has no .shape property)

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StepRing(
    steps:    Int,
    goal:     Int,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val primaryColor   = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 24.dp.toPx()
            val radius      = (size.minDimension - strokeWidth) / 2f
            val topLeft     = Offset(
                (size.width  - radius * 2) / 2f,
                (size.height - radius * 2) / 2f
            )
            drawArc(
                color      = surfaceVariant,
                startAngle = -220f,
                sweepAngle = 260f,
                useCenter  = false,
                topLeft    = topLeft,
                size       = Size(radius * 2, radius * 2),
                style      = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            if (progress > 0f) {
                drawArc(
                    brush      = Brush.sweepGradient(
                        listOf(primaryColor.copy(alpha = 0.7f), primaryColor)
                    ),
                    startAngle = -220f,
                    sweepAngle = 260f * progress,
                    useCenter  = false,
                    topLeft    = topLeft,
                    size       = Size(radius * 2, radius * 2),
                    style      = Stroke(strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text       = steps.toString(),
                fontSize   = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = MaterialTheme.colorScheme.primary
            )
            Text(
                text  = "STEPS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text  = "Goal: $goal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            if (progress >= 1f) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text       = "🏆 Goal Reached!",
                    style      = MaterialTheme.typography.labelMedium,
                    color      = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun QuickMetric(label: String, value: String, icon: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 20.sp)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// FIX #2: use rememberInfiniteTransition — animateFloatAsState does NOT support infiniteRepeatable
@Composable
fun LiveMetricCard(
    title:       String,
    value:       String,
    unit:        String,
    icon:        ImageVector,
    color:       Color,
    zone:        String,
    isAnimating: Boolean,
    modifier:    Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "beat")
    val scale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = 1.12f,
        animationSpec = infiniteRepeatable(
            animation  = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Card(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(
            modifier            = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector        = icon,
                contentDescription = null,
                tint               = color,
                modifier           = Modifier
                    .size(24.dp)
                    .scale(if (isAnimating) scale else 1f)
            )
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(unit, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.15f)) {
                Text(
                    text       = zone,
                    modifier   = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style      = MaterialTheme.typography.labelSmall,
                    color      = color,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(title, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// FIX #3: progress = { progressAnimated } — lambda form; Float overload is deprecated in Material3
@Composable
fun GoalProgressRow(
    label:   String,
    current: Float,
    goal:    Float,
    unit:    String,
    color:   Color
) {
    val progressAnimated by animateFloatAsState(
        targetValue   = (current / goal.coerceAtLeast(1f)).coerceIn(0f, 1f),
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label         = "goalProgress"
    )

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text(
                text  = "${current.toInt()} / ${goal.toInt()} $unit",
                style = MaterialTheme.typography.bodySmall,
                color = color
            )
        }
        LinearProgressIndicator(
            progress   = { progressAnimated },         // FIX #3: lambda, not Float
            modifier   = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),        // FIX #1: draw.clip
            color      = color,
            trackColor = color.copy(alpha = 0.2f),
            strokeCap  = StrokeCap.Round
        )
        Text(
            text  = "${(progressAnimated * 100).toInt()}% complete",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PulsingDot() {
    val alpha by rememberInfiniteTransition(label = "pulse")
        .animateFloat(
            initialValue  = 1f,
            targetValue   = 0.3f,
            animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
            label         = "alpha"
        )
    Box(
        modifier = Modifier
            .size(8.dp)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha), CircleShape)
    )
}

@Composable
fun SensorWarningCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Row(
            modifier              = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
            Text(message, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

@Composable
fun SessionCard(
    steps:      Int,
    distanceM:  Float,
    calories:   Float,
    durationMs: Long,
    type:       String,
    dateStr:    String,
    onDelete:   () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Text(type, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(dateStr, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                SessionStat(steps.toString(), "steps", "👟")
                SessionStat(String.format("%.2f", distanceM / 1000f), "km", "📍")
                SessionStat(calories.toInt().toString(), "kcal", "🔥")
                SessionStat(formatMs(durationMs), "duration", "⏱")
            }
        }
    }
}

@Composable
private fun SessionStat(value: String, label: String, icon: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 16.sp)
        Text(value, style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun formatMs(ms: Long): String {
    if (ms <= 0L) return "--"
    val totalSec = ms / 1000L
    val minutes  = totalSec / 60L
    val hours    = minutes  / 60L
    return if (hours > 0L) "${hours}h ${minutes % 60}m" else "${minutes}m"
}
