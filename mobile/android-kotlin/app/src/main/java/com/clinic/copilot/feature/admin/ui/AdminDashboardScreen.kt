package com.clinic.copilot.feature.admin.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clinic.copilot.core.session.UserRole
import com.clinic.copilot.core.ui.AdminBottomBar
import com.clinic.copilot.core.ui.ClinicRoleTopBar
import com.clinic.copilot.core.ui.GatewayConfigDialog
import com.clinic.copilot.feature.notifications.ui.NotificationsDialog
import com.clinic.copilot.ui.theme.ChatColors

private val AdminPurple = Color(0xFF7C3AED)

@Composable
fun AdminDashboardScreen(
    onDoctors: () -> Unit,
    onUsersReviews: () -> Unit,
    onAudit: () -> Unit,
    onDeconnexion: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showNotifications by remember { mutableStateOf(false) }
    var showGatewayDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.estDeconnecte) {
        if (uiState.estDeconnecte) onDeconnexion()
    }
    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.effacerFeedback()
        }
    }

    val activeUsers = uiState.users.count { it.isActive }
    val pendingDoctors = uiState.doctors.count { it.verificationStatus.equals("PENDING", ignoreCase = true) }
    val hiddenReviews = uiState.reviews.count { it.status.equals("HIDDEN", ignoreCase = true) }
    val unreadNotifs = uiState.notifications.count { !it.estLue }

    Scaffold(
        containerColor = ChatColors.medicalBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ClinicRoleTopBar(
                subtitle = "Administration & Gouvernance",
                role = UserRole.ADMIN,
                unreadNotifications = unreadNotifs,
                onNotificationsClick = { showNotifications = true },
                onRefreshClick = { viewModel.rafraichir() },
                onConfigureGatewayClick = { showGatewayDialog = true },
                onLogoutClick = { viewModel.seDeconnecter() },
            )
        },
        bottomBar = {
            AdminBottomBar(
                selected = "Dashboard",
                onDashboard = {},
                onDoctors = onDoctors,
                onUsersReviews = onUsersReviews,
                onAudit = onAudit,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (uiState.isLoading) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Color(0xFF4C1D95), AdminPurple)))
                            .padding(18.dp),
                    ) {
                        Column {
                            Text(
                                "Centre de Pilotage Admin",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Supervision des praticiens, comptes, avis et journaux d'audit.",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Utilisateurs actifs",
                        value = "$activeUsers / ${uiState.users.size}",
                        icon = Icons.Default.People,
                        accent = ChatColors.primaryBlue,
                        onClick = onUsersReviews,
                    )
                    AdminKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Médecins à valider",
                        value = "$pendingDoctors / ${uiState.doctors.size}",
                        icon = Icons.Default.MedicalServices,
                        accent = ChatColors.consultationUrgente,
                        onClick = onDoctors,
                    )
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Avis (masqués: $hiddenReviews)",
                        value = uiState.reviews.size.toString(),
                        icon = Icons.Default.RateReview,
                        accent = ChatColors.turquoiseAccent,
                        onClick = onUsersReviews,
                    )
                    AdminKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Entrées d'audit",
                        value = uiState.auditLogs.size.toString(),
                        icon = Icons.Default.Security,
                        accent = AdminPurple,
                        onClick = onAudit,
                    )
                }
            }

            item {
                Text(
                    "Derniers événements d'audit",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChatColors.primaryNavy,
                )
            }

            if (uiState.auditLogs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    ) {
                        Text(
                            "Aucune trace d'audit disponible pour le moment.",
                            modifier = Modifier.padding(16.dp),
                            color = ChatColors.textSecondary,
                            fontSize = 13.sp,
                        )
                    }
                }
            } else {
                items(uiState.auditLogs.take(6), key = { it.id.ifBlank { "${it.at}-${it.action}" } }) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "${entry.kind} • ${entry.action}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = ChatColors.primaryNavy,
                            )
                            Text(
                                "Par ${entry.actor} → ${entry.target}",
                                fontSize = 12.sp,
                                color = ChatColors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = uiState.notifications,
            onDismiss = { showNotifications = false },
            onMarquerLue = { viewModel.marquerNotificationLue(it) },
            onToutMarquerLu = { viewModel.toutMarquerNotificationsLues() },
        )
    }

    if (showGatewayDialog) {
        GatewayConfigDialog(
            currentUrl = uiState.gatewayUrl,
            onDismiss = { showGatewayDialog = false },
            onSave = {
                viewModel.sauvegarderGateway(it)
                showGatewayDialog = false
            },
        )
    }
}

@Composable
private fun AdminKpiCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
            Text(title, fontSize = 12.sp, color = ChatColors.textSecondary)
        }
    }
}
