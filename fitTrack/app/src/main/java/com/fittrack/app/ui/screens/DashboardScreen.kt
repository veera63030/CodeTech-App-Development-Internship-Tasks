package com.fittrack.app.ui.screens

// FIX #5: Removed unused imports: android.graphics.Color, android.view.ViewGroup,
//          androidx.compose.ui.graphics.Brush, drawscope.Stroke, LocalContext, MPChart imports
// FIX #6: Removed unused `recentSessions` collection
// FIX #7: ActivityType.values() → ActivityType.entries (Kotlin 1.9 deprecation)

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fittrack.app.models.*
import com.fittrack.app.ui.components.*
import com.fittrack.app.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val liveState  by viewModel.liveState.collectAsState()
    val todaySteps by viewModel.todaySteps.collectAsState()
    val profile    by viewModel.userProfile.collectAsState()
    // FIX #6: removed unused recentSessions

    var elapsedDisplay by remember { mutableStateOf("00:00") }
    LaunchedEffect(liveState.isTracking, liveState.sessionStartMs) {
        while (liveState.isTracking) {
            elapsedDisplay = viewModel.formatDuration(liveState.sessionStartMs)
            delay(1000L)
        }
    }

    val displaySteps = if (liveState.isTracking) liveState.sessionSteps else todaySteps
    val displayDist  = if (liveState.isTracking) liveState.distanceMeters else 0f
    val displayCals  = if (liveState.isTracking) liveState.caloriesBurned else 0f
    val stepGoal     = profile.stepGoalDaily
    val goalProgress = (displaySteps.toFloat() / stepGoal.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)

    val animProgress by animateFloatAsState(
        targetValue   = goalProgress,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label         = "stepProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Header ──────────────────────────────────────────────────────────
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text       = "FitTrack",
                    style      = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color      = MaterialTheme.colorScheme.primary
                )
                Text(
                    text  = java.text.SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
                        .format(java.util.Date()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(visible = liveState.isTracking) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier              = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PulsingDot()
                        Text(
                            "LIVE",
                            style      = MaterialTheme.typography.labelSmall,
                            color      = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // ── Step Ring ────────────────────────────────────────────────────────
        Card(
            modifier  = Modifier.fillMaxWidth(),
            shape     = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier            = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StepRing(
                    steps    = displaySteps,
                    goal     = stepGoal,
                    progress = animProgress,
                    modifier = Modifier.size(220.dp)
                )

                AnimatedVisibility(visible = liveState.isTracking) {
                    Text(
                        text  = "⏱  $elapsedDisplay",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QuickMetric(
                        label = "Distance",
                        value = viewModel.formatDistance(displayDist),
                        icon  = "📍"
                    )
                    QuickMetric(
                        label = "Calories",
                        value = "${displayCals.toInt()} kcal",
                        icon  = "🔥"
                    )
                    QuickMetric(
                        label = "Pace",
                        value = viewModel.formatPace(liveState.paceSecPerKm),
                        icon  = "⚡"
                    )
                }
            }
        }

        // ── Heart Rate + Cadence ─────────────────────────────────────────────
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiveMetricCard(
                modifier    = Modifier.weight(1f),
                title       = "Heart Rate",
                value       = "${liveState.heartRate}",
                unit        = "BPM",
                icon        = Icons.Default.Favorite,
                color       = MaterialTheme.colorScheme.error,
                zone        = HeartRateZone.fromBpm(liveState.heartRate).label,
                isAnimating = liveState.isTracking
            )
            LiveMetricCard(
                modifier    = Modifier.weight(1f),
                title       = "Cadence",
                value       = "${liveState.cadence}",
                unit        = "SPM",
                icon        = Icons.Default.DirectionsWalk,
                color       = MaterialTheme.colorScheme.tertiary,
                zone        = when {
                    liveState.cadence > 100 -> "Brisk"
                    liveState.cadence > 0   -> "Moderate"
                    else                    -> "Idle"
                },
                isAnimating = liveState.isTracking
            )
        }

        // ── Goals Progress ───────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier            = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Daily Goals",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                GoalProgressRow(
                    label   = "Steps",
                    current = displaySteps.toFloat(),
                    goal    = profile.stepGoalDaily.toFloat(),
                    unit    = "steps",
                    color   = MaterialTheme.colorScheme.primary
                )
                GoalProgressRow(
                    label   = "Calories",
                    current = displayCals,
                    goal    = profile.calorieGoalDaily.toFloat(),
                    unit    = "kcal",
                    color   = MaterialTheme.colorScheme.error
                )
                GoalProgressRow(
                    label   = "Distance",
                    current = displayDist / 1000f,
                    goal    = profile.distanceGoalDailyKm,
                    unit    = "km",
                    color   = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        // ── Activity Type Selector ───────────────────────────────────────────
        if (!liveState.isTracking) {
            val selectedType by viewModel.selectedActivityType.collectAsState()
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Activity Type",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color      = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    // FIX #7: .entries replaces deprecated .values() in Kotlin 1.9
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActivityType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick  = { viewModel.setActivityType(type) },
                                label    = {
                                    Text(type.label, style = MaterialTheme.typography.labelSmall)
                                }
                            )
                        }
                    }
                }
            }
        }

        // ── Control Buttons ──────────────────────────────────────────────────
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                !liveState.isTracking && liveState.sessionStartMs == 0L -> {
                    Button(
                        onClick        = viewModel::startTracking,
                        modifier       = Modifier.fillMaxWidth(),
                        shape          = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Start Tracking", fontWeight = FontWeight.Bold)
                    }
                }
                liveState.isTracking -> {
                    OutlinedButton(
                        onClick        = viewModel::pauseTracking,
                        modifier       = Modifier.weight(1f),
                        shape          = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        Icon(Icons.Default.Pause, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Pause")
                    }
                    Button(
                        onClick        = viewModel::stopTracking,
                        modifier       = Modifier.weight(1f),
                        shape          = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        colors         = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Stop, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Stop")
                    }
                }
                else -> {
                    Button(
                        onClick        = viewModel::resumeTracking,
                        modifier       = Modifier.weight(1f),
                        shape          = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Resume")
                    }
                    OutlinedButton(
                        onClick        = viewModel::stopTracking,
                        modifier       = Modifier.weight(1f),
                        shape          = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        Icon(Icons.Default.Stop, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Finish")
                    }
                }
            }
        }

        // ── Sensor availability notice ───────────────────────────────────────
        val sensors = liveState.sensorAvailable
        if (!sensors.stepCounter) {
            SensorWarningCard(
                message = if (sensors.accelerometer)
                    "Step counter not available — using accelerometer (less accurate)"
                else
                    "No step sensor detected on this device"
            )
        }
    }
}
