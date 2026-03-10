package com.fittrack.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fittrack.app.models.Gender
import com.fittrack.app.models.UserProfile
import com.fittrack.app.ui.components.SessionCard
import com.fittrack.app.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

// ─────────────────────────────────────────────────────────────────────────────
// History Screen
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: MainViewModel) {
    val sessions by viewModel.allSessions.collectAsState()
    val dateFormat = remember { SimpleDateFormat("EEE, MMM d · h:mm a", Locale.getDefault()) }

    var showDeleteConfirm by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier            = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "History",
            style      = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )

        if (sessions.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👟", style = MaterialTheme.typography.displayMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("No sessions yet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Start tracking to see your history here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(sessions, key = { it.id }) { session ->
                    SessionCard(
                        steps      = session.steps,
                        distanceM  = session.distanceMeters,
                        calories   = session.caloriesBurned,
                        durationMs = session.endTime?.time?.minus(session.startTime.time) ?: 0L,
                        type       = session.activityType.label,
                        dateStr    = dateFormat.format(session.startTime),
                        onDelete   = { showDeleteConfirm = session.id }
                    )
                }
            }
        }
    }

    showDeleteConfirm?.let { id ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title            = { Text("Delete Session") },
            text             = { Text("Are you sure you want to delete this session? This cannot be undone.") },
            confirmButton    = {
                TextButton(onClick = {
                    viewModel.deleteSession(id)
                    showDeleteConfirm = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) { Text("Cancel") }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Profile Screen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val profile by viewModel.userProfile.collectAsState()

    var name         by remember(profile) { mutableStateOf(profile.name) }
    var weight       by remember(profile) { mutableStateOf(profile.weightKg.toString()) }
    var height       by remember(profile) { mutableStateOf(profile.heightCm.toString()) }
    var age          by remember(profile) { mutableStateOf(profile.age.toString()) }
    var stepGoal     by remember(profile) { mutableStateOf(profile.stepGoalDaily.toString()) }
    var calGoal      by remember(profile) { mutableStateOf(profile.calorieGoalDaily.toString()) }
    var distGoal     by remember(profile) { mutableStateOf(profile.distanceGoalDailyKm.toString()) }
    var gender       by remember(profile) { mutableStateOf(profile.gender) }
    var notifEnabled by remember(profile) { mutableStateOf(profile.notificationsEnabled) }
    var saved        by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)

        // ── Personal info ────────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Personal Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it; saved = false },
                    label         = { Text("Name") },
                    leadingIcon   = { Icon(Icons.Default.Person, null) },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value           = weight,
                        onValueChange   = { weight = it; saved = false },
                        label           = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier        = Modifier.weight(1f),
                        singleLine      = true
                    )
                    OutlinedTextField(
                        value           = height,
                        onValueChange   = { height = it; saved = false },
                        label           = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier        = Modifier.weight(1f),
                        singleLine      = true
                    )
                }
                OutlinedTextField(
                    value           = age,
                    onValueChange   = { age = it; saved = false },
                    label           = { Text("Age") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier        = Modifier.fillMaxWidth(),
                    singleLine      = true
                )

                Text("Gender", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // FIX #8: Gender.values() → Gender.entries
                    Gender.entries.forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick  = { gender = g; saved = false },
                            label    = {
                                Text(g.name.lowercase().replaceFirstChar { it.uppercase() })
                            }
                        )
                    }
                }
            }
        }

        // ── Daily Goals ──────────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Daily Goals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value           = stepGoal,
                    onValueChange   = { stepGoal = it; saved = false },
                    label           = { Text("Step Goal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier        = Modifier.fillMaxWidth(),
                    singleLine      = true
                )
                OutlinedTextField(
                    value           = calGoal,
                    onValueChange   = { calGoal = it; saved = false },
                    label           = { Text("Calorie Goal (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier        = Modifier.fillMaxWidth(),
                    singleLine      = true
                )
                OutlinedTextField(
                    value           = distGoal,
                    onValueChange   = { distGoal = it; saved = false },
                    label           = { Text("Distance Goal (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier        = Modifier.fillMaxWidth(),
                    singleLine      = true
                )
            }
        }

        // ── Notifications ────────────────────────────────────────────────────
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Row(
                modifier              = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Text("Notifications", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Text("Goal reminders and milestones",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked         = notifEnabled,
                    onCheckedChange = { notifEnabled = it; saved = false }
                )
            }
        }

        // ── Save button ──────────────────────────────────────────────────────
        AnimatedVisibility(visible = !saved) {
            Button(
                onClick        = {
                    viewModel.updateProfile(
                        profile.copy(
                            name                = name,
                            weightKg            = weight.toFloatOrNull() ?: profile.weightKg,
                            heightCm            = height.toFloatOrNull() ?: profile.heightCm,
                            age                 = age.toIntOrNull() ?: profile.age,
                            gender              = gender,
                            stepGoalDaily       = stepGoal.toIntOrNull() ?: profile.stepGoalDaily,
                            calorieGoalDaily    = calGoal.toIntOrNull() ?: profile.calorieGoalDaily,
                            distanceGoalDailyKm = distGoal.toFloatOrNull() ?: profile.distanceGoalDailyKm,
                            notificationsEnabled = notifEnabled
                        )
                    )
                    saved = true
                },
                modifier       = Modifier.fillMaxWidth(),
                shape          = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text("Save Profile", fontWeight = FontWeight.Bold)
            }
        }

        if (saved) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    Modifier.padding(12.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary)
                    Text("Profile saved!", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}
