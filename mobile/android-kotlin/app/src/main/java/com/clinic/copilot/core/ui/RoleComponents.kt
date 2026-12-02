package com.clinic.copilot.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clinic.copilot.core.session.UserRole
import com.clinic.copilot.ui.theme.ChatColors

/**
 * Barre supérieure unifiée avec badge de rôle, compteur de notifications
 * et menu contextuel (critère C : Gestion des menus).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClinicRoleTopBar(
    subtitle: String,
    role: UserRole,
    unreadNotifications: Int = 0,
    onNotificationsClick: (() -> Unit)? = null,
    onRefreshClick: (() -> Unit)? = null,
    onConfigureGatewayClick: (() -> Unit)? = null,
    onLogoutClick: (() -> Unit)? = null,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val badgeColor = when (role) {
        UserRole.PATIENT -> ChatColors.turquoiseAccent
        UserRole.DOCTOR -> ChatColors.primaryBlue
        UserRole.ADMIN -> Color(0xFF7C3AED)
    }

    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("CC", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Clinic Copilot",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChatColors.primaryNavy,
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = badgeColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = role.libelle,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        subtitle,
                        fontSize = 11.sp,
                        color = ChatColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        actions = {
            if (onNotificationsClick != null) {
                IconButton(onClick = onNotificationsClick) {
                    if (unreadNotifications > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = ChatColors.urgenceCritique) {
                                    Text(unreadNotifications.coerceAtMost(99).toString(), fontSize = 10.sp)
                                }
                            },
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = ChatColors.primaryNavy)
                        }
                    } else {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = ChatColors.primaryNavy)
                    }
                }
            }
            if (onRefreshClick != null || onConfigureGatewayClick != null || onLogoutClick != null) {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = ChatColors.primaryNavy)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        if (onRefreshClick != null) {
                            DropdownMenuItem(
                                text = { Text("Actualiser les données") },
                                leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onRefreshClick()
                                },
                            )
                        }
                        if (onConfigureGatewayClick != null) {
                            DropdownMenuItem(
                                text = { Text("URL API Gateway") },
                                leadingIcon = { Icon(Icons.Default.SettingsEthernet, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onConfigureGatewayClick()
                                },
                            )
                        }
                        if (onLogoutClick != null) {
                            DropdownMenuItem(
                                text = { Text("Se déconnecter", color = ChatColors.urgenceCritique) },
                                leadingIcon = {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = ChatColors.urgenceCritique)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onLogoutClick()
                                },
                            )
                        }
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = ChatColors.cardSurface),
    )
}

/**
 * Dialogue de configuration dynamique de l'URL de l'API Gateway (persistée dans DataStore).
 */
@Composable
fun GatewayConfigDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var urlText by remember(currentUrl) { mutableStateOf(currentUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("API Gateway", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy) },
        text = {
            Column {
                Text(
                    "Adresse de la passerelle Spring Cloud Gateway (port 8080 par défaut).",
                    fontSize = 13.sp,
                    color = ChatColors.textSecondary,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("URL Gateway") },
                    placeholder = { Text("http://10.0.2.2:8080/") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Émulateur : http://10.0.2.2:8080/  •  Appareil réel : http://<IP-PC>:8080/",
                    fontSize = 11.sp,
                    color = ChatColors.textSecondary,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(urlText) },
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        },
    )
}

private data class NavTab(val key: String, val label: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
fun DoctorBottomBar(
    selected: String,
    onDashboard: () -> Unit,
    onSchedule: () -> Unit,
    onMessages: () -> Unit,
    onProfile: () -> Unit,
) {
    RoleNavigationBar(
        selected = selected,
        accentColor = ChatColors.primaryBlue,
        tabs = listOf(
            NavTab("Dashboard", "Accueil", Icons.Default.Dashboard, onDashboard),
            NavTab("Agenda", "Agenda", Icons.Default.CalendarMonth, onSchedule),
            NavTab("Messages", "Messages", Icons.Default.ChatBubble, onMessages),
            NavTab("Profil", "Praticien", Icons.Default.Person, onProfile),
        ),
    )
}

@Composable
fun AdminBottomBar(
    selected: String,
    onDashboard: () -> Unit,
    onDoctors: () -> Unit,
    onUsersReviews: () -> Unit,
    onAudit: () -> Unit,
) {
    RoleNavigationBar(
        selected = selected,
        accentColor = Color(0xFF7C3AED),
        tabs = listOf(
            NavTab("Dashboard", "Pilotage", Icons.Default.AdminPanelSettings, onDashboard),
            NavTab("Doctors", "Médecins", Icons.Default.MedicalServices, onDoctors),
            NavTab("Users", "Comptes", Icons.Default.People, onUsersReviews),
            NavTab("Audit", "Audit", Icons.Default.Security, onAudit),
        ),
    )
}

@Composable
private fun RoleNavigationBar(
    selected: String,
    accentColor: Color,
    tabs: List<NavTab>,
) {
    NavigationBar(containerColor = ChatColors.cardSurface) {
        tabs.forEach { tab ->
            val isSelected = selected == tab.key
            NavigationBarItem(
                selected = isSelected,
                onClick = tab.onClick,
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = {
                    Text(
                        tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = accentColor,
                    selectedTextColor = accentColor,
                    indicatorColor = accentColor.copy(alpha = 0.12f),
                    unselectedIconColor = ChatColors.textSecondary,
                    unselectedTextColor = ChatColors.textSecondary,
                ),
            )
        }
    }
}
