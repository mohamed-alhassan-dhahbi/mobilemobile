package com.clinic.copilot.feature.doctor.ui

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clinic.copilot.core.network.AppointmentDto
import com.clinic.copilot.core.session.UserRole
import com.clinic.copilot.core.ui.ClinicRoleTopBar
import com.clinic.copilot.core.ui.DoctorBottomBar
import com.clinic.copilot.core.ui.GatewayConfigDialog
import com.clinic.copilot.feature.notifications.ui.NotificationsDialog
import com.clinic.copilot.ui.theme.ChatColors
import java.util.Locale

@Composable
fun DoctorDashboardScreen(
    onAgenda: () -> Unit,
    onMessages: () -> Unit,
    onProfil: () -> Unit,
    onDeconnexion: () -> Unit,
    viewModel: DoctorViewModel = hiltViewModel(),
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

    val pendingOrConfirmed = uiState.appointments.filter {
        it.status.uppercase() in setOf("PENDING", "CONFIRMED", "SCHEDULED")
    }
    val completedCount = uiState.appointments.count { it.status.uppercase() == "COMPLETED" }
    val freeSlots = uiState.slots.count { it.status.uppercase() == "AVAILABLE" }
    val unreadCount = uiState.notifications.count { !it.estLue }

    Scaffold(
        containerColor = ChatColors.medicalBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ClinicRoleTopBar(
                subtitle = "Espace Praticien",
                role = UserRole.DOCTOR,
                unreadNotifications = unreadCount,
                onNotificationsClick = { showNotifications = true },
                onRefreshClick = { viewModel.rafraichir() },
                onConfigureGatewayClick = { showGatewayDialog = true },
                onLogoutClick = { viewModel.seDeconnecter() },
            )
        },
        bottomBar = {
            DoctorBottomBar(
                selected = "Dashboard",
                onDashboard = {},
                onSchedule = onAgenda,
                onMessages = onMessages,
                onProfile = onProfil,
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

            // Bannière d'accueil Médecin
            item {
                val verif = uiState.profile?.verificationStatus ?: "PENDING"
                val verifColor = when (verif.uppercase()) {
                    "VERIFIED" -> ChatColors.validationSucces
                    "REJECTED" -> ChatColors.urgenceCritique
                    else -> ChatColors.consultationUrgente
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ChatColors.primaryNavy, ChatColors.primaryBlue),
                                ),
                            )
                            .padding(18.dp),
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "Bonjour Dr ${uiState.prenom}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Surface(
                                    color = verifColor.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Default.VerifiedUser, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(verif, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                uiState.profile?.specialties?.firstOrNull()?.name
                                    ?: "Consultations & suivi patients via API Gateway",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            // Grille KPI
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DoctorKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "RDV à venir",
                        value = pendingOrConfirmed.size.toString(),
                        icon = Icons.Default.Schedule,
                        accent = ChatColors.primaryBlue,
                    )
                    DoctorKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Terminés",
                        value = completedCount.toString(),
                        icon = Icons.Default.CheckCircle,
                        accent = ChatColors.validationSucces,
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DoctorKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Créneaux libres",
                        value = freeSlots.toString(),
                        icon = Icons.Default.CalendarMonth,
                        accent = ChatColors.turquoiseAccent,
                    )
                    val avg = uiState.rating?.averageRating ?: 0.0
                    val totalRev = uiState.rating?.totalReviews ?: uiState.reviews.size.toLong()
                    DoctorKpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Note ($totalRev avis)",
                        value = String.format(Locale.FRANCE, "%.1f ★", avg),
                        icon = Icons.Default.Star,
                        accent = ChatColors.consultationUrgente,
                    )
                }
            }

            // Accès rapides
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Gérer l'agenda",
                        subtitle = "Créneaux & statuts",
                        icon = Icons.Default.CalendarMonth,
                        onClick = onAgenda,
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        title = "Messagerie",
                        subtitle = "Répondre aux patients",
                        icon = Icons.Default.ChatBubble,
                        onClick = onMessages,
                    )
                }
            }

            item {
                Text(
                    "Prochains rendez-vous",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChatColors.primaryNavy,
                )
            }

            if (pendingOrConfirmed.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    ) {
                        Text(
                            "Aucun rendez-vous en attente ou confirmé sur la période.",
                            modifier = Modifier.padding(16.dp),
                            color = ChatColors.textSecondary,
                            fontSize = 13.sp,
                        )
                    }
                }
            } else {
                items(pendingOrConfirmed.take(8), key = { it.id }) { appt ->
                    DoctorAppointmentCard(
                        appt = appt,
                        onConfirm = { viewModel.changerStatutRdv(appt.id, "CONFIRMED") },
                        onComplete = { viewModel.changerStatutRdv(appt.id, "COMPLETED") },
                        onCancel = { viewModel.changerStatutRdv(appt.id, "CANCELLED") },
                    )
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
private fun DoctorKpiCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
            Text(title, fontSize = 12.sp, color = ChatColors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.lightBlueSurface),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = ChatColors.primaryBlue, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy)
                Text(subtitle, fontSize = 11.sp, color = ChatColors.textSecondary)
            }
        }
    }
}

@Composable
fun DoctorAppointmentCard(
    appt: AppointmentDto,
    onConfirm: () -> Unit,
    onComplete: () -> Unit,
    onCancel: () -> Unit,
) {
    val statusUpper = appt.status.uppercase()
    val statusColor = when (statusUpper) {
        "CONFIRMED" -> ChatColors.primaryBlue
        "COMPLETED" -> ChatColors.validationSucces
        "CANCELLED" -> ChatColors.urgenceCritique
        else -> ChatColors.consultationUrgente
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "RDV #${appt.id}  •  Patient ${appt.patientId.take(8)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = ChatColors.primaryNavy,
                )
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        statusUpper,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            val date = appt.startTime.take(10)
            val heure = if (appt.startTime.length >= 16) appt.startTime.substring(11, 16) else ""
            Text("📅 $date  $heure", fontSize = 13.sp, color = ChatColors.textMain)
            if (!appt.reason.isNullOrBlank()) {
                Text("Motif : ${appt.reason}", fontSize = 12.sp, color = ChatColors.textSecondary)
            }

            if (statusUpper !in setOf("COMPLETED", "CANCELLED")) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (statusUpper == "PENDING") {
                        Button(
                            onClick = onConfirm,
                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text("Confirmer", fontSize = 12.sp)
                        }
                    }
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = ChatColors.validationSucces),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("Terminer", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("Annuler", fontSize = 12.sp, color = ChatColors.urgenceCritique)
                    }
                }
            }
        }
    }
}
