package com.snapbite.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.snapbite.app.data.AppSettings
import com.snapbite.app.data.GeminiFoodScanner
import com.snapbite.app.data.UserProfile
import com.snapbite.app.data.WeightUnit
import com.snapbite.app.ui.components.SnapCard
import com.snapbite.app.ui.theme.SnapColors
import com.snapbite.app.viewmodel.SnapBiteUiState

@Composable
fun SettingsScreen(
    state: SnapBiteUiState,
    isTestingConnection: Boolean,
    connectionStatus: Pair<Boolean, String>?,
    onSaveSettings: (AppSettings) -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
    onTestConnection: (String, String) -> Unit,
    onClearData: () -> Unit
) {
    var apiKey by remember(state.settings.geminiApiKey) { mutableStateOf(state.settings.geminiApiKey) }
    var model by remember(state.settings.geminiModel) { mutableStateOf(state.settings.geminiModel) }
    var showKey by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Menu & Setup", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                "Simple settings — everything stays privately on your phone.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Gemini AI Setup Card
        item {
            SnapCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SnapColors.Emerald)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Gemini AI Photo Scanner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (state.settings.hasValidKey) "Connected key stored securely in Android Keystore"
                                else "Add your free Google AI Studio key to scan real photos",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.settings.hasValidKey) SnapColors.Emerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("Gemini API Key") },
                        placeholder = { Text("AIza...") },
                        singleLine = true,
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(
                                    if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showKey) "Hide key" else "Show key"
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Model", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GeminiFoodScanner.SUPPORTED_MODELS.forEach { preset ->
                            FilterChip(
                                selected = model == preset,
                                onClick = { model = preset },
                                label = { Text(preset) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model ID (editable)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onSaveSettings(
                                    state.settings.copy(
                                        geminiApiKey = apiKey.trim(),
                                        geminiModel = model.trim().ifEmpty { "gemini-3.6-flash" }
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save Key", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onTestConnection(apiKey, model) },
                            enabled = !isTestingConnection && apiKey.isNotBlank(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isTestingConnection) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text("Test")
                        }
                    }

                    connectionStatus?.let { (ok, msg) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (ok) SnapColors.EmeraldSoft else MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (ok) SnapColors.EmeraldDark else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (ok) SnapColors.EmeraldDark else MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SnapColors.MintTint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "How to get a key: Open aistudio.google.com → Create API key → paste it above. Your key never leaves your phone except when calling Gemini directly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SnapColors.EmeraldDark,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Profile & Units
        item {
            SnapCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Units & Display", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WeightUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = state.profile.weightUnit == unit,
                                onClick = { onUpdateProfile(state.profile.copy(weightUnit = unit)) },
                                label = { Text(unit.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = state.profile.name,
                        onValueChange = { onUpdateProfile(state.profile.copy(name = it)) },
                        label = { Text("Your name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Friendly Daily Reminders
        item {
            SnapCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Habit Reminders (Preferences)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    ReminderToggleRow(
                        title = "Meal snap reminder",
                        subtitle = "Friendly nudge at meal times",
                        checked = state.settings.breakfastReminderEnabled,
                        onChange = { onSaveSettings(state.settings.copy(breakfastReminderEnabled = it)) }
                    )
                    ReminderToggleRow(
                        title = "Water check-in",
                        subtitle = "Stay on top of daily glasses",
                        checked = state.settings.waterReminderEnabled,
                        onChange = { onSaveSettings(state.settings.copy(waterReminderEnabled = it)) }
                    )
                    ReminderToggleRow(
                        title = "Weekly weigh-in",
                        subtitle = "Powers your smart calorie check-in",
                        checked = state.settings.weighInReminderEnabled,
                        onChange = { onSaveSettings(state.settings.copy(weighInReminderEnabled = it)) }
                    )
                }
            }
        }

        // Data & Reset
        item {
            SnapCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Your Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Stored 100% offline in SQLite on this phone. Meals logged: ${state.allMeals.size}  •  Weight entries: ${state.weights.size}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset All Logs & Start Fresh")
                    }
                }
            }
        }

        item {
            Text(
                "SnapBite v1.0  •  Simple food tracking powered by Gemini",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all data?") },
            text = { Text("This clears your meals, weights, water, and activities and restarts the welcome setup. Your Gemini API key is kept.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onClearData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ReminderToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
