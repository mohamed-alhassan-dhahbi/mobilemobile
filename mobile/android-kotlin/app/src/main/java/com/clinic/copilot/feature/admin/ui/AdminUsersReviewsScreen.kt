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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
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
fun AdminUsersReviewsScreen(
    onDashboard: () -> Unit,
    onDoctors: () -> Unit,
    onAudit: () -> Unit,
    onDeconnexion: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var roleFilter by remember { mutableStateOf("TOUS") }
    var hideTargetReviewId by remember { mutableStateOf<String?>(null) }
    var hideReason by remember { mutableStateOf("") }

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
                subtitle = "Comptes & Modération Avis",
                role = UserRole.ADMIN,
                onRefreshClick = { viewModel.rafraichir() },
                onLogoutClick = { viewModel.seDeconnecter() },
            )
        },
        bottomBar = {
            AdminBottomBar(
                selected = "Users",
                onDashboard = onDashboard,
                onDoctors = onDoctors,
                onUsersReviews = {},
                onAudit = onAudit,
            )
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
                    text = { Text("Comptes (${uiState.users.size})") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Avis (${uiState.reviews.size})") },
                )
            }

            if (selectedTab == 0) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(listOf("TOUS", "PATIENT", "DOCTOR", "ADMIN")) { r ->
                        FilterChip(
                            selected = roleFilter == r,
                            onClick = { roleFilter = r },
                            label = { Text(r, fontSize = 12.sp) },
                        )
                    }
                }
                val filteredUsers = if (roleFilter == "TOUS") {
                    uiState.users
                } else {
                    uiState.users.filter { it.role.equals(roleFilter, ignoreCase = true) }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredUsers, key = { it.userId }) { user ->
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
                                        "${user.firstName} ${user.lastName}".trim().ifBlank { user.email },
                                        fontWeight = FontWeight.Bold,
                                        color = ChatColors.primaryNavy,
                                    )
                                    Surface(
                                        color = (if (user.isActive) ChatColors.validationSucces else ChatColors.urgenceCritique).copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            "${user.role} • ${if (user.isActive) "Actif" else "Désactivé"}",
                                            color = if (user.isActive) ChatColors.validationSucces else ChatColors.urgenceCritique,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Text(user.email, fontSize = 12.sp, color = ChatColors.textSecondary)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.basculerActivationUtilisateur(user.userId, !user.isActive) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (user.isActive) ChatColors.consultationUrgente else ChatColors.validationSucces,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text(if (user.isActive) "Désactiver" else "Activer", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.supprimerUtilisateur(user.userId) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text("Supprimer", fontSize = 12.sp, color = ChatColors.urgenceCritique)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(uiState.reviews, key = { it.id }) { rev ->
                        val isHidden = rev.status.equals("HIDDEN", ignoreCase = true)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = ChatColors.cardSurface),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        "${rev.authorName ?: "Patient"} (${rev.rating}/5 ★)",
                                        fontWeight = FontWeight.Bold,
                                        color = ChatColors.primaryNavy,
                                    )
                                    Text(
                                        rev.status,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isHidden) ChatColors.urgenceCritique else ChatColors.validationSucces,
                                    )
                                }
                                if (!rev.comment.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(rev.comment, fontSize = 13.sp, color = ChatColors.textMain)
                                }
                                Spacer(Modifier.height(8.dp))
                                if (isHidden) {
                                    Button(
                                        onClick = { viewModel.publierAvis(rev.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChatColors.validationSucces),
                                    ) { Text("Publier l'avis", fontSize = 12.sp) }
                                } else {
                                    OutlinedButton(
                                        onClick = { hideTargetReviewId = rev.id; hideReason = "" },
                                    ) { Text("Masquer", fontSize = 12.sp, color = ChatColors.urgenceCritique) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    hideTargetReviewId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { hideTargetReviewId = null },
            title = { Text("Masquer cet avis", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = hideReason,
                    onValueChange = { hideReason = it },
                    label = { Text("Motif de modération") },
                    placeholder = { Text("Propos inappropriés...") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.masquerAvis(targetId, hideReason)
                        hideTargetReviewId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChatColors.urgenceCritique),
                ) { Text("Confirmer") }
            },
            dismissButton = {
                TextButton(onClick = { hideTargetReviewId = null }) { Text("Annuler") }
            },
        )
    }
}
