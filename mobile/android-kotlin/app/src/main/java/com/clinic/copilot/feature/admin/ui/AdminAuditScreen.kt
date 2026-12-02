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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.clinic.copilot.core.ui.AdminBottomBar
import com.clinic.copilot.core.ui.ClinicRoleTopBar
import com.clinic.copilot.core.ui.GatewayConfigDialog
import com.clinic.copilot.ui.theme.ChatColors

@Composable
fun AdminAuditScreen(
    onDashboard: () -> Unit,
    onDoctors: () -> Unit,
    onUsersReviews: () -> Unit,
    onDeconnexion: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var showGatewayDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.estDeconnecte) {
        if (uiState.estDeconnecte) onDeconnexion()
    }

    val filtered = uiState.auditLogs.filter {
        val q = query.trim()
        q.isBlank() ||
            it.action.contains(q, ignoreCase = true) ||
            it.actor.contains(q, ignoreCase = true) ||
            it.target.contains(q, ignoreCase = true) ||
            it.kind.contains(q, ignoreCase = true)
    }

    Scaffold(
        containerColor = ChatColors.medicalBackground,
        topBar = {
            ClinicRoleTopBar(
                subtitle = "Journal d'Audit & Système",
                role = UserRole.ADMIN,
                onRefreshClick = { viewModel.rafraichir() },
                onConfigureGatewayClick = { showGatewayDialog = true },
                onLogoutClick = { viewModel.seDeconnecter() },
            )
        },
        bottomBar = {
            AdminBottomBar(
                selected = "Audit",
                onDashboard = onDashboard,
                onDoctors = onDoctors,
                onUsersReviews = onUsersReviews,
                onAudit = {},
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Filtrer par acteur, action, cible...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id.ifBlank { "${it.at}-${it.action}-${it.target}" } }) { entry ->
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
                                Surface(
                                    color = Color(0xFF7C3AED).copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        entry.kind,
                                        color = Color(0xFF7C3AED),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                Text(entry.at.take(19).replace("T", " "), fontSize = 11.sp, color = ChatColors.textSecondary)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(entry.action, fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy, fontSize = 14.sp)
                            Text("Acteur : ${entry.actor}  •  Cible : ${entry.target}", fontSize = 12.sp, color = ChatColors.textSecondary)
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showGatewayDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Configurer API Gateway (${uiState.gatewayUrl})", fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { viewModel.seDeconnecter() },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Se déconnecter", color = ChatColors.urgenceCritique)
                    }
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
