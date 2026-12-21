package com.ganitdost.app.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.data.prefs.ReminderSlot
import com.ganitdost.app.data.prefs.UserPrefsState
import com.ganitdost.app.data.sync.GoogleSheetsSyncManager
import com.ganitdost.app.ui.components.GdResponsiveContainer
import com.ganitdost.app.ui.components.GdTopBar
import com.ganitdost.app.ui.i18n.AppStrings
import com.ganitdost.app.ui.i18n.tr
import com.ganitdost.app.ui.theme.EmeraldSuccess
import com.ganitdost.app.ui.theme.NavyPrimary
import com.ganitdost.app.ui.theme.RoseError
import com.ganitdost.app.ui.theme.RoyalBlue
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    strings: AppStrings,
    prefs: UserPrefsState,
    totalQuestions: Int,
    solvedCount: Int,
    mistakeCount: Int,
    unsyncedCount: Int,
    isSyncing: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onSyncNow: () -> Unit,
    onRestoreProgress: () -> Unit,
    onToggleMasterReminders: (Boolean) -> Unit,
    onUpdateReminder: (ReminderSlot) -> Unit,
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    var hasNotifPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) onToggleMasterReminders(true)
    }
    var showProfileDialog by remember { mutableStateOf(false) }
    var mobileInput by remember(prefs.userPhone) { mutableStateOf(prefs.userPhone) }
    var pinInput by remember(prefs.backupPin) { mutableStateOf(prefs.backupPin) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            GdTopBar(
                title = strings.settingsAndProfile,
                actions = {
                    IconButton(onClick = onSyncNow, enabled = !isSyncing) {
                        Icon(Icons.Rounded.CloudSync, contentDescription = "Sync Now")
                    }
                }
            )
        }
    ) { innerPadding ->
    GdResponsiveContainer(
        modifier = Modifier
            .padding(innerPadding)
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
    ) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Profile Card (matching Screenshot 3)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(NavyPrimary, RoyalBlue)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(0xFFFBBF24))
                            }
                            Column {
                                Text(
                                    text = prefs.userName,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (prefs.userPhone.isBlank()) {
                                        prefs.language.tr("Tap edit to add Mobile / Backup ID", "बैकअप आईडी / मोबाइल जोड़ने के लिए टैप करें")
                                    } else {
                                        prefs.userPhone
                                    },
                                    color = Color(0xFFFBBF24),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        IconButton(onClick = { showProfileDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = Color.White)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                                Text(prefs.rankTitle, color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
                                Text(
                                    prefs.language.tr("${prefs.streakDays} Day Streak", "${prefs.streakDays} दिन की स्ट्रीक"),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // Google Sheets Cloud Auto-Sync Card (Optional, collapsible for clean offline-first UX)
        item {
            var expandCloudBackup by remember { mutableStateOf(prefs.userPhone.isNotBlank() || unsyncedCount > 0) }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { expandCloudBackup = !expandCloudBackup },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(strings.progressCloudSync, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (prefs.userPhone.isNotBlank()) {
                                        prefs.language.tr("Backup ID: ${prefs.userPhone}", "बैकअप आईडी: ${prefs.userPhone}")
                                    } else {
                                        prefs.language.tr("Add mobile number to backup & restore", "बैकअप और रीस्टोर के लिए मोबाइल नंबर जोड़ें")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (prefs.userPhone.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (unsyncedCount > 0) Color(0xFFF59E0B).copy(alpha = 0.16f) else EmeraldSuccess.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (unsyncedCount > 0) {
                                        prefs.language.tr("$unsyncedCount Pending", "$unsyncedCount बाकी")
                                    } else {
                                        prefs.language.tr("Synced", "सिंक")
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (unsyncedCount > 0) Color(0xFFD97706) else EmeraldSuccess
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        Icon(
                            if (expandCloudBackup) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expandCloudBackup) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = expandCloudBackup) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            val lastSyncLabel = if (prefs.lastSyncTimeMs > 0L) {
                                java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                                    .format(java.util.Date(prefs.lastSyncTimeMs))
                            } else {
                                prefs.language.tr("Not synced yet", "अभी सिंक नहीं हुआ")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = prefs.language.tr("Last synced: $lastSyncLabel", "अंतिम सिंक: $lastSyncLabel"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (unsyncedCount > 0) {
                                        prefs.language.tr("$unsyncedCount pending", "$unsyncedCount बाकी")
                                    } else {
                                        prefs.language.tr("All backed up", "सब सुरक्षित")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unsyncedCount > 0) Color(0xFFD97706) else EmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            val phoneValidationError = remember(mobileInput) {
                                if (mobileInput.isBlank()) null else GoogleSheetsSyncManager.validateBackupPhone(mobileInput)
                            }
                            val pinValidationError = remember(pinInput, mobileInput) {
                                if (mobileInput.isBlank() && pinInput.isBlank()) null else GoogleSheetsSyncManager.validateBackupPin(pinInput)
                            }
                            val backupReady = phoneValidationError == null && pinValidationError == null && mobileInput.isNotBlank() && pinInput.length == 4
                            Text(
                                text = strings.optionalBackupNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = mobileInput,
                                onValueChange = { mobileInput = it },
                                label = { Text(prefs.language.tr("Mobile Number (Optional Backup ID)", "मोबाइल नंबर (वैकल्पिक बैकअप आईडी)")) },
                                placeholder = { Text("e.g. 9825012345") },
                                isError = phoneValidationError != null,
                                supportingText = if (phoneValidationError != null) {
                                    { Text(phoneValidationError) }
                                } else null,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { raw -> pinInput = raw.filter { it.isDigit() }.take(4) },
                                label = { Text(prefs.language.tr("4-Digit Backup PIN", "4-अंकीय बैकअप पिन")) },
                                placeholder = { Text("e.g. 2580") },
                                isError = pinValidationError != null,
                                supportingText = if (pinValidationError != null) {
                                    { Text(pinValidationError) }
                                } else null,
                                trailingIcon = {
                                    if ((mobileInput.trim() != prefs.userPhone || pinInput != prefs.backupPin) && backupReady) {
                                        TextButton(onClick = { onUpdateProfile(prefs.userName, mobileInput, pinInput) }) {
                                            Text(prefs.language.tr("Save", "सेव करें"), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            Text(
                                text = prefs.language.tr(
                                    "Auto-sync runs automatically when internet is connected.",
                                    "इंटरनेट कनेक्ट होने पर बैकअप अपने-आप सिंक होता है।"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onUpdateProfile(prefs.userName, mobileInput, pinInput)
                                        onRestoreProgress()
                                    },
                                    enabled = !isSyncing && backupReady,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NavyPrimary,
                                        contentColor = Color.White,
                                        disabledContainerColor = NavyPrimary.copy(alpha = 0.45f),
                                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                                    )
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.restoreProgress, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onUpdateProfile(prefs.userName, mobileInput, pinInput)
                                        onSyncNow()
                                    },
                                    enabled = !isSyncing && backupReady,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.syncNow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Progress & Performance Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(strings.yourProgress, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(strings.totalSolved, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$solvedCount / $totalQuestions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.mistakeVault, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$mistakeCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = RoseError)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { if (totalQuestions > 0) (solvedCount.toFloat() / totalQuestions).coerceIn(0f, 1f) else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    OutlinedButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.viewTestHistory, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Theme & Language Card (matching Screenshot 1)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.themeAndAppearance, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThemeChoiceCard(
                            modifier = Modifier.weight(1f),
                            label = strings.lightMode,
                            icon = Icons.Rounded.LightMode,
                            selected = !prefs.darkMode,
                            onClick = { onToggleDarkMode(false) }
                        )
                        ThemeChoiceCard(
                            modifier = Modifier.weight(1f),
                            label = strings.darkMode,
                            icon = Icons.Rounded.DarkMode,
                            selected = prefs.darkMode,
                            onClick = { onToggleDarkMode(true) }
                        )
                    }
                    Text(strings.languageSetting, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            ThemeChoiceCard(
                                modifier = Modifier.weight(1f),
                                label = lang.label,
                                icon = Icons.Rounded.Translate,
                                selected = prefs.language == lang,
                                onClick = { onSelectLanguage(lang) }
                            )
                        }
                    }
                }
            }
        }

        // Daily Study Notification Alerts (3 slots matching Screenshots 1 & 2)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val effectiveMasterEnabled = prefs.remindersMasterEnabled && hasNotifPermission
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = EmeraldSuccess)
                            Column {
                                Text(strings.dailyStudyAlerts, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (!hasNotifPermission) {
                                    Text(
                                        text = prefs.language.tr("Notification permission needed — tap switch", "सूचना अनुमति आवश्यक है — स्विच टैप करें"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoseError
                                    )
                                }
                            }
                        }
                        Switch(
                            checked = effectiveMasterEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    hasNotifPermission = hasPerm
                                    if (!hasPerm) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        return@Switch
                                    }
                                }
                                onToggleMasterReminders(enabled)
                            }
                        )
                    }

                    val slotMeta = listOf(
                        Triple(
                            prefs.morningReminder,
                            prefs.language.tr("1. Morning Speed Math", "1. सुबह स्पीड गणित"),
                            prefs.language.tr("Warmup practice before your day starts", "दिन की शुरुआत से पहले वार्मअप अभ्यास")
                        ),
                        Triple(
                            prefs.afternoonReminder,
                            prefs.language.tr("2. Afternoon Daily Quiz", "2. दोपहर दैनिक क्विज़"),
                            prefs.language.tr("Math & Reasoning mixed test", "गणित और रीजनिंग मिश्रित टेस्ट")
                        ),
                        Triple(
                            prefs.nightReminder,
                            prefs.language.tr("3. Night Revision & Mistake Vault", "3. रात दोहराव और गलती तिजोरी"),
                            prefs.language.tr("Revise failed questions before sleep", "सोने से पहले गलत प्रश्नों का दोहराव")
                        )
                    )

                    slotMeta.forEach { (slot, title, desc) ->
                        ReminderSlotCard(
                            slot = slot,
                            title = title,
                            desc = desc,
                            masterEnabled = prefs.remindersMasterEnabled && hasNotifPermission,
                            onToggle = { enabled -> onUpdateReminder(slot.copy(enabled = enabled)) },
                            onPickTime = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m -> onUpdateReminder(slot.copy(hour = h, minute = m)) },
                                    slot.hour,
                                    slot.minute,
                                    false
                                ).show()
                            }
                        )
                    }
                }
            }
        }

        // Exam Rules & Offline Bank (matching Screenshot 2)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(strings.examRulesAndModel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(strings.markingSchemeTitle, fontWeight = FontWeight.SemiBold)
                    Text(strings.markingSchemeDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(strings.offlineQuestionBank, fontWeight = FontWeight.SemiBold)
                    Text(
                        prefs.language.tr(
                            "$totalQuestions questions stored offline in local SQLite database",
                            "लोकल SQLite डेटाबेस में $totalQuestions प्रश्न ऑफलाइन उपलब्ध हैं"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            val mailto = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                                data = android.net.Uri.parse("mailto:sooryavanshi598@gmail.com")
                                putExtra(android.content.Intent.EXTRA_SUBJECT, "GanitDost App Doubt / Feedback")
                            }
                            runCatching {
                                context.startActivity(android.content.Intent.createChooser(mailto, "Contact Support"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            prefs.language.tr("Doubts & Support: sooryavanshi598@gmail.com", "संदेह एवं सहायता: sooryavanshi598@gmail.com"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val msg = "Prepare smarter for SSC, RRB, Banking & State exams with GanitDost — 34,000+ offline Math & Reasoning MCQs!\nhttps://play.google.com/store/apps/details?id=${context.packageName}"
                                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, msg)
                                }
                                runCatching {
                                    context.startActivity(android.content.Intent.createChooser(intent, "Share GanitDost"))
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(prefs.language.tr("Share App", "ऐप शेयर करें"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = {
                                val uri = android.net.Uri.parse("market://details?id=${context.packageName}")
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                                runCatching { context.startActivity(intent) }.onFailure {
                                    val webIntent = android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
                                    )
                                    runCatching { context.startActivity(webIntent) }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(prefs.language.tr("Rate App", "रेटिंग दें"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
    }
    }

    if (showProfileDialog) {
        var nameInput by remember { mutableStateOf(prefs.userName) }
        var phoneInput by remember { mutableStateOf(prefs.userPhone) }
        var dialogPinInput by remember { mutableStateOf(prefs.backupPin) }
        val dialogPhoneError = remember(phoneInput) {
            if (phoneInput.isBlank()) null else GoogleSheetsSyncManager.validateBackupPhone(phoneInput)
        }
        val dialogPinError = remember(dialogPinInput, phoneInput) {
            if (phoneInput.isBlank() && dialogPinInput.isBlank()) null else GoogleSheetsSyncManager.validateBackupPin(dialogPinInput)
        }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text(prefs.language.tr("Edit Profile & Backup ID", "प्रोफ़ाइल और बैकअप आईडी संपादित करें")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(prefs.language.tr("Display Name", "प्रदर्शित नाम")) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text(prefs.language.tr("Mobile / Backup Key (Optional)", "मोबाइल / बैकअप कुंजी (वैकल्पिक)")) },
                        isError = dialogPhoneError != null,
                        supportingText = if (dialogPhoneError != null) {
                            { Text(dialogPhoneError) }
                        } else null,
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = dialogPinInput,
                        onValueChange = { raw -> dialogPinInput = raw.filter { it.isDigit() }.take(4) },
                        label = { Text(prefs.language.tr("4-Digit Backup PIN", "4-अंकीय बैकअप पिन")) },
                        isError = dialogPinError != null,
                        supportingText = if (dialogPinError != null) {
                            { Text(dialogPinError) }
                        } else null,
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, phoneInput, dialogPinInput)
                        showProfileDialog = false
                    },
                    enabled = dialogPhoneError == null && dialogPinError == null
                ) { Text(prefs.language.tr("Save", "सेव करें")) }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text(prefs.language.tr("Cancel", "रद्द करें")) }
            }
        )
    }
}

@Composable
private fun ThemeChoiceCard(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ReminderSlotCard(
    slot: ReminderSlot,
    title: String,
    desc: String,
    masterEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    val amPm = if (slot.hour >= 12) "PM" else "AM"
    val h12 = when {
        slot.hour == 0 -> 12
        slot.hour > 12 -> slot.hour - 12
        else -> slot.hour
    }
    val timeLabel = String.format(Locale.US, "%02d:%02d %s", h12, slot.minute, amPm)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = slot.enabled && masterEnabled,
                    enabled = masterEnabled,
                    onCheckedChange = onToggle
                )
            }
            OutlinedButton(
                onClick = onPickTime,
                enabled = masterEnabled && slot.enabled,
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(timeLabel)
            }
        }
    }
}
