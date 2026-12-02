package com.clinic.copilot.feature.admin.ui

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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.clinic.copilot.core.session.UserRole
import com.clinic.copilot.core.ui.AdminBottomBar
import com.clinic.copilot.core.ui.ClinicRoleTopBar
import com.clinic.copilot.ui.theme.ChatColors

@Composable
fun AdminDoctorsScreen(
    onDashboard: () -> Unit,
    onUsersReviews: () -> Unit,
    onAudit: () -> Unit,
    onDeconnexion: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var searchQuery by remember { mutableStateOf("") }
    var verifFilter by remember { mutableStateOf("TOUS") }

    LaunchedEffect(uiState.estDeconnecte) {
        if (uiState.estDeconnecte) onDeconnexion()
    }
    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.effacerFeedback()
        }
    }

    val filtered = uiState.doctors.filter { doc ->
        val matchesVerif = verifFilter == "TOUS" || doc.verificationStatus.equals(verifFilter, ignoreCase = true)
        val q = searchQuery.trim()
        val matchesQuery = q.isBlank() ||
            doc.firstName.contains(q, ignoreCase = true) ||
            doc.lastName.contains(q, ignoreCase = true) ||
            (doc.city?.contains(q, ignoreCase = true) == true)
        matchesVerif && matchesQuery
    }

    Scaffold(
        containerColor = ChatColors.medicalBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ClinicRoleTopBar(
                subtitle = "Gestion des Praticiens",
                role = UserRole.ADMIN,
                onRefreshClick = { viewModel.rafraichir() },
                onLogoutClick = { viewModel.seDeconnecter() },
            )
        },
        bottomBar = {
            AdminBottomBar(
                selected = "Doctors",
                onDashboard = onDashboard,
                onDoctors = {},
                onUsersReviews = onUsersReviews,
                onAudit = onAudit,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Rechercher un médecin ou une ville...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(listOf("TOUS", "PENDING", "VERIFIED", "REJECTED")) { f ->
                    FilterChip(
                        selected = verifFilter == f,
                        onClick = { verifFilter = f },
                        label = { Text(f, fontSize = 12.sp) },
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Text("Aucun praticien trouvé.", color = ChatColors.textSecondary, modifier = Modifier.padding(8.dp))
                    }
                } else {
                    items(filtered, key = { it.id }) { doc ->
                        val profColor = when (doc.professionalStatus.uppercase()) {
                            "ACTIVE" -> ChatColors.validationSucces
                            "SUSPENDED" -> ChatColors.urgenceCritique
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
                                        "Dr ${doc.firstName} ${doc.lastName}",
                                        fontWeight = FontWeight.Bold,
                                        color = ChatColors.primaryNavy,
                                    )
                                    Surface(
                                        color = profColor.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            "${doc.verificationStatus} • ${doc.professionalStatus}",
                                            color = profColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Licence : ${doc.licenseNumber ?: "—"}  •  Ville : ${doc.city ?: "—"}",
                                    fontSize = 12.sp,
                                    color = ChatColors.textSecondary,
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!doc.professionalStatus.equals("ACTIVE", ignoreCase = true)) {
                                        Button(
                                            onClick = { viewModel.changerStatutMedecin(doc.id, "ACTIVE") },
                                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.validationSucces),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        ) { Text("Activer", fontSize = 12.sp) }
                                    }
                                    if (!doc.professionalStatus.equals("SUSPENDED", ignoreCase = true)) {
                                        OutlinedButton(
                                            onClick = { viewModel.changerStatutMedecin(doc.id, "SUSPENDED", "Suspension administrative") },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        ) { Text("Suspendre", fontSize = 12.sp, color = ChatColors.urgenceCritique) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
