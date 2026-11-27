package com.doubtbridge.app.ui.settings

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doubtbridge.app.data.local.entity.UserEntity
import com.doubtbridge.app.data.local.entity.UserRole
import com.doubtbridge.app.ui.components.DoubtBridgeCard
import com.doubtbridge.app.ui.components.InitialsAvatar
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.viewmodel.SettingsUiState

/**
 * Settings: theme toggle, notification toggle, clear chat history, delete account and logout.
 * Everything is wired to [com.doubtbridge.app.viewmodel.SettingsViewModel].
 */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onThemeChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onClearChatClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onDismissClearChat: () -> Unit,
    onDismissDeleteAccount: () -> Unit,
    onConfirmClearChat: () -> Unit,
    onConfirmDeleteAccount: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(
                        name = state.currentUser?.name.orEmpty().ifBlank { "DoubtBridge" },
                        imageUri = state.currentUser?.profileImageUri,
                        size = 48.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.currentUser?.name.orEmpty().ifBlank { "Guest" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = state.currentUser?.role?.displayName.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = OrangePrimary
                        )
                    }
                    if (state.isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = OrangePrimary,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
        }

        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                SettingSwitchRow(
                    icon = Icons.Filled.Person,
                    title = "Dark mode",
                    subtitle = "LPU-Live style dark theme (default)",
                    checked = state.darkTheme,
                    onCheckedChange = onThemeChange
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingSwitchRow(
                    icon = Icons.Filled.Notifications,
                    title = "Notifications",
                    subtitle = "Badges for unread doubts and replies",
                    checked = state.notificationsEnabled,
                    onCheckedChange = onNotificationsChange
                )
            }
        }

        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Data",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                ActionRow(
                    icon = Icons.Filled.Email,
                    title = "Clear chat history",
                    subtitle = "Removes every message stored on this device",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onClearChatClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ActionRow(
                    icon = Icons.Filled.Delete,
                    title = "Delete account",
                    subtitle = "Deletes your profile, documents and chats",
                    tint = MaterialTheme.colorScheme.error,
                    onClick = onDeleteAccountClick
                )
            }
        }

        item {
            DoubtBridgeCard(modifier = Modifier.fillMaxWidth()) {
                ActionRow(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = "Logout",
                    subtitle = "Return to the login screen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = onLogout
                )
            }
        }

        item {
            Text(
                text = "DoubtBridge · FacultyLink v1.0\nOffline-first demo build. All data stays on this device.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    /* ------------------------------ Dialogs ------------------------------ */

    if (state.showClearChatDialog) {
        AlertDialog(
            onDismissRequest = onDismissClearChat,
            title = { Text(text = "Clear chat history?") },
            text = { Text(text = "Every conversation stored on this device will be removed. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = onConfirmClearChat) {
                    Text(text = "Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissClearChat) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    if (state.showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteAccount,
            title = { Text(text = "Delete account?") },
            text = {
                Text(
                    text = "Your profile, documents and chat history will be deleted and you will be " +
                        "signed out. This cannot be undone."
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteAccount) {
                    Text(text = "Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteAccount) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = OrangePrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = OrangePrimary
            )
        )
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = tint.copy(alpha = 0.12f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.padding(8.dp).size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = tint
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Previews                                                          */
/* ------------------------------------------------------------------ */

private val previewUser = UserEntity(
    id = "user-aarav",
    name = "Aarav Singh",
    role = UserRole.STUDENT,
    department = "Computer Science & Engineering",
    email = "aarav.singh@lpu.co.in",
    year = "3rd Year",
    section = "CSE-3A",
    rollNumber = "DB48213"
)

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 820, widthDp = 380)
@Composable
private fun SettingsScreenPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        SettingsScreen(
            state = SettingsUiState(
                darkTheme = true,
                notificationsEnabled = true,
                currentUser = previewUser
            ),
            onThemeChange = {},
            onNotificationsChange = {},
            onClearChatClick = {},
            onDeleteAccountClick = {},
            onDismissClearChat = {},
            onDismissDeleteAccount = {},
            onConfirmClearChat = {},
            onConfirmDeleteAccount = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 820, widthDp = 380)
@Composable
private fun SettingsScreenLightPreview() {
    DoubtBridgeTheme(darkTheme = false) {
        SettingsScreen(
            state = SettingsUiState(
                darkTheme = false,
                notificationsEnabled = false,
                currentUser = previewUser
            ),
            onThemeChange = {},
            onNotificationsChange = {},
            onClearChatClick = {},
            onDeleteAccountClick = {},
            onDismissClearChat = {},
            onDismissDeleteAccount = {},
            onConfirmClearChat = {},
            onConfirmDeleteAccount = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A, heightDp = 820, widthDp = 380)
@Composable
private fun SettingsDialogPreview() {
    DoubtBridgeTheme(darkTheme = true) {
        SettingsScreen(
            state = SettingsUiState(
                currentUser = previewUser,
                showDeleteAccountDialog = true
            ),
            onThemeChange = {},
            onNotificationsChange = {},
            onClearChatClick = {},
            onDeleteAccountClick = {},
            onDismissClearChat = {},
            onDismissDeleteAccount = {},
            onConfirmClearChat = {},
            onConfirmDeleteAccount = {},
            onLogout = {}
        )
    }
}