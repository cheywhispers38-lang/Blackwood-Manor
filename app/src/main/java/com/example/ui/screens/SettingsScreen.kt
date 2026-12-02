package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.domain.GameDifficulty
import com.example.notifications.ManorNotificationHelper
import com.example.ui.ManorHubState
import com.example.ui.SyncStatus
import com.example.ui.auth.signOutSafely
import com.example.ui.theme.CandlelightGold
import com.example.ui.theme.CrimsonBlood
import com.example.ui.theme.EctoplasmTeal
import com.example.ui.theme.IronBorder
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PaleAmber
import com.example.ui.theme.ShadowManor
import com.example.ui.theme.VelvetPlum

@Composable
fun SettingsScreen(
    hubState: ManorHubState,
    syncStatus: SyncStatus,
    playerName: String,
    playerEmail: String?,
    onSelectDifficulty: (GameDifficulty) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var notificationStatus by remember { mutableStateOf<String?>(null) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingNotificationAction?.invoke()
            notificationStatus = "Midnight manor reminders enabled."
        } else {
            onToggleNotifications(false)
            notificationStatus = "Notification permission denied. Reminders remain off."
        }
        pendingNotificationAction = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = null,
                    tint = CandlelightGold,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "SANCTUARY SETTINGS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Audio, difficulty, local reminders, and cross-device cloud sync",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Difficulty & Audio Card
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowManor),
                border = BorderStroke(1.dp, IronBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Gameplay & Atmosphere", style = MaterialTheme.typography.titleLarge, color = PaleAmber)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = hubState.difficulty == diff,
                                onClick = { onSelectDifficulty(diff) },
                                label = {
                                    Text(
                                        diff.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Atmospheric Sound & SFX", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Gothic ambient drone, lock clicks, and spectral chimes",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = hubState.soundEnabled,
                            onCheckedChange = onToggleSound,
                            modifier = Modifier.testTag("sound_toggle_switch")
                        )
                    }
                }
            }

            // Local Push Notifications Card
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowManor),
                border = BorderStroke(1.dp, IronBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Local Event Reminders", style = MaterialTheme.typography.titleLarge, color = PaleAmber)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Midnight Manor Alerts", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Daily 9:00 PM local reminder for special crypt events",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = hubState.notificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    val action = {
                                        ManorNotificationHelper.scheduleDailyReminder(context)
                                        onToggleNotifications(true)
                                        notificationStatus = "Daily 9:00 PM manor reminder scheduled."
                                    }
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !ManorNotificationHelper.hasNotificationPermission(context)
                                    ) {
                                        pendingNotificationAction = action
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        action()
                                    }
                                } else {
                                    ManorNotificationHelper.cancelDailyReminder(context)
                                    onToggleNotifications(false)
                                    notificationStatus = "Daily reminders cancelled."
                                }
                            },
                            modifier = Modifier.testTag("notifications_toggle_switch")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val sendAlert = {
                                ManorNotificationHelper.showManorEventNotification(context, eventIndex = 1)
                                notificationStatus = "Midnight special event notification dispatched."
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !ManorNotificationHelper.hasNotificationPermission(context)
                            ) {
                                pendingNotificationAction = sendAlert
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                sendAlert()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_notification_button")
                    ) {
                        Icon(imageVector = Icons.Filled.NotificationsActive, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Midnight Event Alert Now")
                    }
                    if (notificationStatus != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = notificationStatus!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = EctoplasmTeal
                        )
                    }
                }
            }

            // Account & Cloud Sync Card
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowManor),
                border = BorderStroke(1.dp, IronBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cloud Sync & Account", style = MaterialTheme.typography.titleLarge, color = PaleAmber)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = VelvetPlum,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, IronBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(playerName, style = MaterialTheme.typography.titleMedium)
                            if (!playerEmail.isNullOrBlank()) {
                                Text(
                                    playerEmail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Local Room DB active • Synced to Cloud Firestore",
                                style = MaterialTheme.typography.labelSmall,
                                color = EctoplasmTeal,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    if (syncStatus.message != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = syncStatus.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (syncStatus.isError) MaterialTheme.colorScheme.error else EctoplasmTeal
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onSyncNow,
                        enabled = !syncStatus.isSyncing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_sync_button")
                    ) {
                        Icon(imageVector = Icons.Filled.CloudSync, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (syncStatus.isSyncing) "Syncing…" else "Sync Progress Across Devices")
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            signOutSafely(credentialManager, scope, onSignOutComplete = onSignedOut)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, CrimsonBlood),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }
}
