package com.clinic.copilot.feature.doctor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clinic.copilot.core.session.UserRole
import com.clinic.copilot.core.ui.ClinicRoleTopBar
import com.clinic.copilot.core.ui.DoctorBottomBar
import com.clinic.copilot.ui.theme.ChatColors

@Composable
fun DoctorScheduleScreen(
    onDashboard: () -> Unit,
    onMessages: () -> Unit,
    onProfil: () -> Unit,
    onDeconnexion: () -> Unit,
    viewModel: DoctorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var statusFilter by remember { mutableStateOf("TOUS") }
    var showAddScheduleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.estDeconnecte) {
        if (uiState.estDeconnecte) onDeconnexion()
    }
    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.effacerFeedback()
        }
    }

    Scaffold(
        containerColor = ChatColors.medicalBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ClinicRoleTopBar(
                subtitle = "Agenda & Créneaux",
                role = UserRole.DOCTOR,
                onRefreshClick = { viewModel.rafraichir() },
                onLogoutClick = { viewModel.seDeconnecter() },
            )
        },
        bottomBar = {
            DoctorBottomBar(
                selected = "Agenda",
                onDashboard = onDashboard,
                onSchedule = {},
                onMessages = onMessages,
                onProfile = onProfil,
            )
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddScheduleDialog = true },
                    containerColor = ChatColors.primaryBlue,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ajouter un horaire")
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(selectedTabIndex = selectedTab, containerColor = ChatColors.cardSurface) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Rendez-vous (${uiState.appointments.size})") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Créneaux (${uiState.slots.size})") },
                )
            }

            if (selectedTab == 0) {
                val filters = listOf("TOUS", "PENDING", "CONFIRMED", "COMPLETED", "CANCELLED")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filters) { f ->
                        FilterChip(
                            selected = statusFilter == f,
                            onClick = { statusFilter = f },
                            label = { Text(f, fontSize = 12.sp) },
                        )
                    }
                }
                val filtered = if (statusFilter == "TOUS") {
                    uiState.appointments
                } else {
                    uiState.appointments.filter { it.status.equals(statusFilter, ignoreCase = true) }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                "Aucun rendez-vous pour ce filtre.",
                                color = ChatColors.textSecondary,
                                modifier = Modifier.padding(8.dp),
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { appt ->
                            DoctorAppointmentCard(
                                appt = appt,
                                onConfirm = { viewModel.changerStatutRdv(appt.id, "CONFIRMED") },
                                onComplete = { viewModel.changerStatutRdv(appt.id, "COMPLETED") },
                                onCancel = { viewModel.changerStatutRdv(appt.id, "CANCELLED") },
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (uiState.slots.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                            ) {
                                Text(
                                    "Aucun créneau généré. Appuyez sur + pour définir un horaire hebdomadaire.",
                                    modifier = Modifier.padding(16.dp),
                                    color = ChatColors.textSecondary,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    } else {
                        items(uiState.slots, key = { it.id }) { slot ->
                            val isFree = slot.status.equals("AVAILABLE", ignoreCase = true)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            slot.startTime.replace("T", " ").take(16),
                                            fontWeight = FontWeight.SemiBold,
                                            color = ChatColors.primaryNavy,
                                        )
                                        Text(
                                            "Fin : ${slot.endTime.replace("T", " ").take(16)}",
                                            fontSize = 12.sp,
                                            color = ChatColors.textSecondary,
                                        )
                                    }
                                    Surface(
                                        color = (if (isFree) ChatColors.validationSucces else ChatColors.consultationUrgente).copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            slot.status,
                                            color = if (isFree) ChatColors.validationSucces else ChatColors.consultationUrgente,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddScheduleDialog) {
        AddScheduleDialog(
            onDismiss = { showAddScheduleDialog = false },
            onSave = { day, start, end, duration ->
                viewModel.ajouterHoraire(day, start, end, duration)
                showAddScheduleDialog = false
            },
        )
    }
}

@Composable
private fun AddScheduleDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int) -> Unit,
) {
    var day by remember { mutableStateOf("MONDAY") }
    var start by remember { mutableStateOf("09:00:00") }
    var end by remember { mutableStateOf("12:00:00") }
    var duration by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouvel horaire", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = day,
                    onValueChange = { day = it.uppercase() },
                    label = { Text("Jour (MONDAY..SUNDAY)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Début (HH:mm:ss)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("Fin (HH:mm:ss)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Durée créneau (min)") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(day, start, end, duration.toIntOrNull() ?: 30) },
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
            ) { Text("Créer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        },
    )
}
