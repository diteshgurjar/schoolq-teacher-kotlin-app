package com.educore.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.educore.core.model.DeviceSessionInfo
import com.educore.core.model.NotificationItem
import com.educore.ui.components.EmptyStateCard
import com.educore.ui.components.EnterpriseCard
import com.educore.ui.components.ErrorStateBanner
import com.educore.ui.components.StatusChip
import com.educore.ui.theme.EduColors
import com.educore.ui.theme.Spacing

@Composable
fun EnterpriseLoginScreen(
    appTitle: String,
    appSubtitle: String,
    badgeIcon: ImageVector,
    defaultServerUrl: String,
    identifierLabel: String,
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (serverUrl: String, identifier: String, password: String) -> Unit,
    onDemoPreview: (() -> Unit)? = null,
    onForgotPassword: ((serverUrl: String, identifier: String) -> Unit)? = null
) {
    var serverUrl by remember(defaultServerUrl) { mutableStateOf(defaultServerUrl.ifEmpty { "https://your-school-erp-domain.com" }) }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.md),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EnterpriseCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(badgeIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(Spacing.sm))
                    Column {
                        Text(appTitle, style = MaterialTheme.typography.titleLarge)
                        Text(appSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(Spacing.md))

                if (!errorMessage.isNullOrEmpty()) {
                    ErrorStateBanner(errorMessage)
                    Spacer(Modifier.height(Spacing.sm))
                }

                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("School ERP Server URL") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))

                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text(identifierLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.sm))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Spacing.md))

                Button(
                    onClick = { onLogin(serverUrl, identifier, password) },
                    enabled = !isLoading && identifier.isNotBlank() && password.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text("Sign In")
                    }
                }

                if (onForgotPassword != null) {
                    Spacer(Modifier.height(Spacing.xs))
                    TextButton(
                        onClick = { onForgotPassword(serverUrl, identifier) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Forgot Password via OTP")
                    }
                }

                if (onDemoPreview != null) {
                    Spacer(Modifier.height(Spacing.sm))
                    OutlinedButton(
                        onClick = onDemoPreview,
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Offline Sample Workspace")
                    }
                    Spacer(Modifier.height(Spacing.xs))
                    Text(
                        "Sample Workspace is strictly separated from live school production servers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceSessionsList(
    sessions: List<DeviceSessionInfo>,
    onRevoke: (Int) -> Unit,
    onLogoutAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        if (sessions.isEmpty()) {
            EmptyStateCard(
                title = "No Active Token Sessions",
                description = "Sign in to a live school server to manage active device tokens.",
                icon = Icons.Outlined.Devices
            )
        } else {
            sessions.forEach { s ->
                EnterpriseCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${s.deviceName} (${s.devicePlatform})", style = MaterialTheme.typography.titleSmall)
                            Text("Client: ${s.appClient} · IP: ${s.ipAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Last active: ${s.lastUsedAt}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { onRevoke(s.id) }) {
                            Text("Revoke", color = EduColors.Error)
                        }
                    }
                }
            }
            OutlinedButton(onClick = onLogoutAll, modifier = Modifier.fillMaxWidth()) {
                Text("Sign Out From All Devices", color = EduColors.Error)
            }
        }
    }
}

@Composable
fun NotificationsFeed(
    items: List<NotificationItem>,
    onMarkRead: (Int) -> Unit,
    onMarkAllRead: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Notifications (${items.count { !it.isRead }} unread)", style = MaterialTheme.typography.titleMedium)
            if (items.any { !it.isRead }) {
                TextButton(onClick = onMarkAllRead) { Text("Mark All Read") }
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        if (items.isEmpty()) {
            EmptyStateCard(
                title = "All Caught Up",
                description = "No alerts or notifications at the moment.",
                icon = Icons.Outlined.Notifications
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                items(items, key = { it.id }) { n ->
                    EnterpriseCard(onClick = { if (!n.isRead) onMarkRead(n.id) }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(n.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            StatusChip(
                                label = if (n.isRead) "Read" else "New",
                                color = if (n.isRead) MaterialTheme.colorScheme.onSurfaceVariant else EduColors.Blue
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(n.body, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(4.dp))
                        Text("${n.category} · ${n.createdAt}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
