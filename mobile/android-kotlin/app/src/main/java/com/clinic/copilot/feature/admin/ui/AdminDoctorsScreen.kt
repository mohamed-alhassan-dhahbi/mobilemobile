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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
    var showCreateDoctorDialog by remember { mutableStateOf(false) }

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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDoctorDialog = true },
                containerColor = ChatColors.primaryBlue,
                contentColor = androidx.compose.ui.graphics.Color.White,
            ) {
                Icon(Icons.Default.Add, contentDescription = "Créer un compte médecin")
            }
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

    if (showCreateDoctorDialog) {
        CreateDoctorAccountDialog(
            onDismiss = { showCreateDoctorDialog = false },
            onCreate = { fn, ln, em, pw, dob, title, lic, exp, phone, addr, city, gov, cp, bio ->
                viewModel.creerCompteMedecin(fn, ln, em, pw, dob, title, lic, exp, phone, addr, city, gov, cp, bio)
                showCreateDoctorDialog = false
            },
        )
    }
}

@Composable
private fun CreateDoctorAccountDialog(
    onDismiss: () -> Unit,
    onCreate: (
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        dateOfBirth: String,
        title: String,
        licenseNumber: String,
        yearsExperience: Int?,
        phone: String,
        addressLine: String,
        city: String,
        governorate: String,
        postalCode: String,
        bio: String,
    ) -> Unit,
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("1985-05-15") }
    var title by remember { mutableStateOf("Dr") }
    var licenseNumber by remember { mutableStateOf("") }
    var yearsExp by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var addressLine by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Tunis") }
    var governorate by remember { mutableStateOf("Tunis") }
    var postalCode by remember { mutableStateOf("1000") }
    var bio by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Créer un compte Médecin", fontWeight = FontWeight.Bold, color = ChatColors.primaryNavy) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titre") },
                        modifier = Modifier.weight(0.32f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text("Prénom *") },
                        modifier = Modifier.weight(0.68f),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Nom *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mot de passe (8+ car.) *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = { dateOfBirth = it },
                    label = { Text("Date naissance (AAAA-MM-JJ) *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = licenseNumber,
                    onValueChange = { licenseNumber = it },
                    label = { Text("N° Ordre / Licence *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = yearsExp,
                        onValueChange = { yearsExp = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Expérience (ans)") },
                        modifier = Modifier.weight(0.45f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Téléphone") },
                        modifier = Modifier.weight(0.55f),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = addressLine,
                    onValueChange = { addressLine = it },
                    label = { Text("Adresse du cabinet") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Ville") },
                        modifier = Modifier.weight(0.5f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = governorate,
                        onValueChange = { governorate = it },
                        label = { Text("Gouvernorat") },
                        modifier = Modifier.weight(0.5f),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = postalCode,
                    onValueChange = { postalCode = it },
                    label = { Text("Code postal") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Présentation / Bio") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        firstName,
                        lastName,
                        email,
                        password,
                        dateOfBirth,
                        title,
                        licenseNumber,
                        yearsExp.toIntOrNull(),
                        phone,
                        addressLine,
                        city,
                        governorate,
                        postalCode,
                        bio,
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.primaryBlue),
            ) {
                Text("Créer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        },
    )
}
