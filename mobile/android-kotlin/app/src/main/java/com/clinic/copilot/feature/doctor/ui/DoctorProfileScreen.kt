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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.clinic.copilot.core.ui.GatewayConfigDialog
import com.clinic.copilot.ui.theme.ChatColors

@Composable
fun DoctorProfileScreen(
    onDashboard: () -> Unit,
    onAgenda: () -> Unit,
    onMessages: () -> Unit,
    onDeconnexion: () -> Unit,
    viewModel: DoctorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showGatewayDialog by remember { mutableStateOf(false) }

    val p = uiState.profile
    var firstName by remember(p) { mutableStateOf(p?.firstName ?: "") }
    var lastName by remember(p) { mutableStateOf(p?.lastName ?: "") }
    var title by remember(p) { mutableStateOf(p?.title ?: "Dr") }
    var licenseNumber by remember(p) { mutableStateOf(p?.licenseNumber ?: "") }
    var yearsExp by remember(p) { mutableStateOf(p?.yearsExperience?.toString() ?: "") }
    var phone by remember(p) { mutableStateOf(p?.phone ?: "") }
    var city by remember(p) { mutableStateOf(p?.city ?: "") }
    var bio by remember(p) { mutableStateOf(p?.bio ?: "") }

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
                subtitle = "Profil Praticien & Avis",
                role = UserRole.DOCTOR,
                onRefreshClick = { viewModel.rafraichir() },
                onConfigureGatewayClick = { showGatewayDialog = true },
                onLogoutClick = { viewModel.seDeconnecter() },
            )
        },
        bottomBar = {
            DoctorBottomBar(
                selected = "Profil",
                onDashboard = onDashboard,
                onSchedule = onAgenda,
                onMessages = onMessages,
                onProfile = {},
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Informations professionnelles",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = ChatColors.primaryNavy,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Titre") },
                                modifier = Modifier.weight(0.3f),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = firstName,
                                onValueChange = { firstName = it },
                                label = { Text("Prénom") },
                                modifier = Modifier.weight(0.7f),
                                singleLine = true,
                            )
                        }
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it },
                            label = { Text("Nom") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = licenseNumber,
                            onValueChange = { licenseNumber = it },
                            label = { Text("N° Ordre / Licence") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = yearsExp,
                                onValueChange = { yearsExp = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Années exp.") },
                                modifier = Modifier.weight(0.45f),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("Ville") },
                                modifier = Modifier.weight(0.55f),
                                singleLine = true,
                            )
                        }
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Téléphone cabinet") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Présentation") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                        )
                        Button(
                            onClick = {
                                viewModel.mettreAJourProfil(
                                    firstName,
                                    lastName,
                                    title,
                                    licenseNumber,
                                    yearsExp.toIntOrNull(),
                                    phone,
                                    city,
                                    bio,
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
                        ) {
                            Text("Enregistrer mon profil")
                        }
                    }
                }
            }

            item {
                Text(
                    "Avis patients (${uiState.reviews.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = ChatColors.primaryNavy,
                )
            }

            if (uiState.reviews.isEmpty()) {
                item {
                    Text("Aucun avis publié pour le moment.", color = ChatColors.textSecondary, fontSize = 13.sp)
                }
            } else {
                items(uiState.reviews, key = { it.id }) { rev ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(rev.authorName ?: "Patient", fontWeight = FontWeight.SemiBold, color = ChatColors.primaryNavy)
                                Text("★".repeat(rev.rating.coerceIn(1, 5)), color = ChatColors.consultationUrgente)
                            }
                            if (!rev.comment.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(rev.comment, fontSize = 13.sp, color = ChatColors.textMain)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { viewModel.seDeconnecter() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Se déconnecter", color = ChatColors.urgenceCritique)
                }
            }
        }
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
