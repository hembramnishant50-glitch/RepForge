package com.repforge.app.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.BuildConfig
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.MonoTopBar
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.components.SharpProgressBar
import com.repforge.app.ui.components.SharpToggle
import com.repforge.app.ui.components.formatTime12Hour
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.LightGrayBox
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    state: MainUiState,
    statusMessage: String?,
    onDisplayNameChange: (String) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onProximityChange: (Boolean) -> Unit,
    onReminderChange: (Boolean, Int, Int) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onResetAll: () -> Unit,
    onStatusMessage: (String) -> Unit,
    onClearStatus: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showNameDialog by remember { mutableStateOf(false) }
    var showBadgesDialog by remember { mutableStateOf(false) }
    var showSafetyDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            onReminderChange(true, state.prefs.reminderHour, state.prefs.reminderMinute)
        } else {
            onReminderChange(false, state.prefs.reminderHour, state.prefs.reminderMinute)
            onStatusMessage("Notification permission denied. Enable notifications in Android Settings.")
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val res = runCatching {
                    val json = onExportJson()
                    val out = context.contentResolver.openOutputStream(uri)
                        ?: error("Could not open file for writing.")
                    out.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }
                res.fold(
                    onSuccess = { onStatusMessage("Backup exported successfully.") },
                    onFailure = { onStatusMessage("Export failed: ${it.message ?: "unknown error"}") }
                )
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val res = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read selected file.")
            }
            res.fold(
                onSuccess = { text ->
                    if (text.isBlank()) onStatusMessage("Selected backup file is empty.")
                    else pendingImportJson = text
                },
                onFailure = { onStatusMessage("Could not open file: ${it.message ?: "unknown error"}") }
            )
        }
    }

    val issuesUrl = "https://github.com/hembramnishant50-glitch/RepForge/issues"

    fun openExternalUrl(url: String) {
        val opened = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
        if (opened.isFailure) {
            onStatusMessage("No browser available. Visit: $url")
        }
    }

    val initials = state.prefs.displayName
        .split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
        .ifBlank { "RF" }

    Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        MonoTopBar(title = "PROFILE")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (statusMessage != null) {
                item {
                    SharpCard(
                        padding = 12.dp,
                        backgroundColor = SoftGrayBg,
                        modifier = Modifier.clickable { onClearStatus() }
                    ) {
                        Text(statusMessage, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Centered black circle avatar matching reference Screenshot_20261225_093300
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(PureBlack)
                            .clickable { showNameDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            initials,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = PureWhite
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(state.prefs.displayName, style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("100% OFFLINE • PUSH-UP CHALLENGE", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SharpOutlinedButton("Export JSON", { exportLauncher.launch("repforge_backup.json") }, height = 42.dp)
                        SharpOutlinedButton("Import JSON", { importLauncher.launch(arrayOf("application/json", "*/*")) }, height = 42.dp)
                    }
                }
            }

            // LVL / Rank card matching reference!
            item {
                SharpCard(padding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .background(PureBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("LVL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                                Text("${state.userLevel}", fontSize = 26.sp, fontWeight = FontWeight.Black, color = PureWhite)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.rankTitle, style = MaterialTheme.typography.headlineMedium)
                            Text("LEVEL ${state.userLevel}", style = MaterialTheme.typography.labelSmall, color = TextGray)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    SharpProgressBar(progress = state.levelProgress, height = 6.dp, bordered = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${state.levelBandCurrent} / ${state.levelBandTotal} XP", style = MaterialTheme.typography.labelSmall)
                        Text("${state.xpToNextLevel} XP TO NEXT", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    }
                }
            }

            // 5-Column hairline stats strip matching reference!
            item {
                SharpCard(
                    padding = 14.dp,
                    backgroundColor = SoftGrayBg,
                    borderColor = HairlineGray
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        StripStat("${state.progress.totalReps}", "REPS", Modifier.weight(1f))
                        StripStat("${state.streak.currentStreak}d", "STREAK", Modifier.weight(1f))
                        StripStat("${state.bestSingleSet}", "MAX", Modifier.weight(1f))
                        StripStat("${state.records.size}", "PRS", Modifier.weight(1f))
                        StripStat("${state.unlockedBadges.size}", "BADGES", Modifier.weight(1f))
                    }
                }
            }

            // SETTINGS Section matching reference Screenshot_20261225_093302
            item {
                Text("SETTINGS", style = MaterialTheme.typography.labelLarge, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                Column(modifier = Modifier.fillMaxWidth().background(SoftGrayBg)) {
                    SettingsRow(
                        icon = Icons.Rounded.Edit,
                        label = "Edit display name",
                        value = state.prefs.displayName,
                        onClick = { showNameDialog = true }
                    )
                    MonoDivider()
                    SettingsRow(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "Badges unlocked",
                        value = "${state.unlockedBadges.size} / ${BadgeId.entries.size}",
                        onClick = { showBadgesDialog = true }
                    )
                    MonoDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Notifications,
                        label = "Daily reminder",
                        value = if (state.prefs.reminderEnabled) formatTime12Hour(state.prefs.reminderHour, state.prefs.reminderMinute) else "Off",
                        onClick = { showReminderDialog = true }
                    )
                    MonoDivider()
                    SettingsToggleRow(Icons.Rounded.Vibration, "Haptics", state.prefs.hapticsEnabled, onHapticsChange)
                    MonoDivider()
                    SettingsToggleRow(Icons.AutoMirrored.Rounded.VolumeUp, "Sound effects", state.prefs.soundEnabled, onSoundChange)
                    MonoDivider()
                    SettingsToggleRow(Icons.Rounded.Sensors, "Proximity default", state.prefs.proximityDefaultEnabled, onProximityChange)
                    MonoDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).background(LightGrayBox),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = PureBlack, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Daily rep goal: ${state.prefs.dailyRepGoal}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        SharpOutlinedButton("-5", { onDailyGoalChange((state.prefs.dailyRepGoal - 5).coerceAtLeast(10)) }, height = 38.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        SharpOutlinedButton("+5", { onDailyGoalChange((state.prefs.dailyRepGoal + 5).coerceAtMost(500)) }, height = 38.dp)
                    }
                }
            }

            // SUPPORT / REPORT BUG (opens GitHub Issues in device browser — zero INTERNET permission in app)
            item {
                Text("SUPPORT & FEEDBACK", style = MaterialTheme.typography.labelLarge, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                Column(modifier = Modifier.fillMaxWidth().background(SoftGrayBg)) {
                    SettingsRow(
                        icon = Icons.Rounded.BugReport,
                        label = "Report a bug",
                        value = "GitHub",
                        onClick = { openExternalUrl("$issuesUrl/new?labels=bug") }
                    )
                    MonoDivider()
                    SettingsRow(
                        icon = Icons.Rounded.Feedback,
                        label = "Feature request / Issues",
                        value = "Issues",
                        onClick = { openExternalUrl(issuesUrl) }
                    )
                }
            }

            // MORE section
            item {
                Text("MORE", style = MaterialTheme.typography.labelLarge, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                Column(modifier = Modifier.fillMaxWidth().background(SoftGrayBg)) {
                    SettingsRow(Icons.Rounded.HealthAndSafety, "Safety notice", "", onClick = { showSafetyDialog = true })
                    MonoDivider()
                    SettingsRow(Icons.Rounded.Upload, "Export backup JSON", "", onClick = { exportLauncher.launch("repforge_backup.json") })
                    MonoDivider()
                    SettingsRow(Icons.Rounded.Download, "Import backup JSON", "", onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) })
                    MonoDivider()
                    SettingsRow(Icons.Rounded.DeleteForever, "Reset all data", "", onClick = { showResetDialog = true })
                }
            }

            item {
                Text(
                    text = "RepForge ${BuildConfig.VERSION_NAME.removeSuffix("-debug")} • Push-Up Challenge • Zero INTERNET Permission",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            }
        }
    }

    if (showNameDialog) {
        var text by remember { mutableStateOf(state.prefs.displayName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = PureWhite,
            title = { Text("EDIT NAME", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("Display name") }
                )
            },
            confirmButton = {
                TextButton(onClick = { onDisplayNameChange(text); showNameDialog = false }) {
                    Text("SAVE", color = PureBlack, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = { TextButton(onClick = { showNameDialog = false }) { Text("CANCEL", color = TextGray) } }
        )
    }

    if (showReminderDialog) {
        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            containerColor = PureWhite,
            title = { Text("DAILY REMINDER", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (state.prefs.reminderEnabled) formatTime12Hour(state.prefs.reminderHour, state.prefs.reminderMinute)
                            else "Off (${formatTime12Hour(state.prefs.reminderHour, state.prefs.reminderMinute)})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                        )
                        SharpToggle(
                            checked = state.prefs.reminderEnabled,
                            onCheckedChange = { en ->
                                if (en && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else onReminderChange(en, state.prefs.reminderHour, state.prefs.reminderMinute)
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SharpOutlinedButton("-1H", {
                            onReminderChange(state.prefs.reminderEnabled, (state.prefs.reminderHour + 23) % 24, state.prefs.reminderMinute)
                        }, Modifier.weight(1f), height = 40.dp)
                        SharpOutlinedButton("+1H", {
                            onReminderChange(state.prefs.reminderEnabled, (state.prefs.reminderHour + 1) % 24, state.prefs.reminderMinute)
                        }, Modifier.weight(1f), height = 40.dp)
                        SharpOutlinedButton("+15M", {
                            onReminderChange(state.prefs.reminderEnabled, state.prefs.reminderHour, (state.prefs.reminderMinute + 15) % 60)
                        }, Modifier.weight(1f), height = 40.dp)
                        SharpOutlinedButton(
                            if (state.prefs.reminderHour < 12) "PM" else "AM",
                            { onReminderChange(state.prefs.reminderEnabled, (state.prefs.reminderHour + 12) % 24, state.prefs.reminderMinute) },
                            Modifier.weight(0.9f),
                            height = 40.dp
                        )
                    }
                    SharpOutlinedButton("SEND TEST NOTIFICATION", onSendTestNotification, Modifier.fillMaxWidth(), height = 42.dp)
                }
            },
            confirmButton = { TextButton(onClick = { showReminderDialog = false }) { Text("DONE", color = PureBlack, fontWeight = FontWeight.Black) } }
        )
    }

    if (showBadgesDialog) {
        AlertDialog(
            onDismissRequest = { showBadgesDialog = false },
            containerColor = PureWhite,
            title = { Text("BADGES (${state.unlockedBadges.size}/${BadgeId.entries.size})", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(
                    modifier = Modifier
                        .height(340.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BadgeId.entries.forEach { badge ->
                        val unlocked = state.unlockedBadges.contains(badge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (unlocked) PureBlack else SoftGrayBg)
                                .border(1.dp, if (unlocked) PureBlack else HairlineGray)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    badge.title.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) PureWhite else PureBlack
                                )
                                Text(
                                    badge.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (unlocked) PureWhite.copy(alpha = 0.78f) else TextGray
                                )
                            }
                            Text(
                                if (unlocked) "UNLOCKED" else badge.requirementLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) PureWhite else TextGray
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBadgesDialog = false }) {
                    Text("CLOSE", color = PureBlack, fontWeight = FontWeight.Black)
                }
            }
        )
    }

    if (showSafetyDialog) {
        AlertDialog(
            onDismissRequest = { showSafetyDialog = false },
            containerColor = PureWhite,
            title = { Text("SAFETY NOTICE", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "• Always warm up wrists, shoulders, and chest.\n\n" +
                        "• Stop immediately on sharp pain, dizziness, or chest discomfort.\n\n" +
                        "• Consult a doctor first if you have any health condition.",
                    color = TextGray
                )
            },
            confirmButton = { TextButton(onClick = { showSafetyDialog = false }) { Text("OK", color = PureBlack, fontWeight = FontWeight.Black) } }
        )
    }

    if (pendingImportJson != null) {
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            containerColor = PureWhite,
            title = { Text("IMPORT BACKUP?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Replaces current local push-up logs, plan, and badges.", color = TextGray) },
            confirmButton = {
                TextButton(onClick = {
                    val data = pendingImportJson ?: ""
                    pendingImportJson = null
                    onImportJson(data)
                }) { Text("RESTORE", color = PureBlack, fontWeight = FontWeight.Black) }
            },
            dismissButton = { TextButton(onClick = { pendingImportJson = null }) { Text("CANCEL", color = TextGray) } }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = PureWhite,
            title = { Text("RESET EVERYTHING?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Erases all push-up history, badges, and restarts setup.", color = TextGray) },
            confirmButton = {
                TextButton(onClick = { showResetDialog = false; onResetAll() }) {
                    Text("ERASE", color = PureBlack, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("CANCEL", color = TextGray) } }
        )
    }
}

@Composable
private fun StripStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black))
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextGray)
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(LightGrayBox),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PureBlack, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (value.isNotBlank()) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = TextGray)
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextGray, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SettingsToggleRow(icon: ImageVector, label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(LightGrayBox),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PureBlack, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        SharpToggle(checked = checked, onCheckedChange = onToggle)
    }
}
