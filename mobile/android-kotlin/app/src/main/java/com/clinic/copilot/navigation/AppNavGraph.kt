package com.clinic.copilot.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.core.session.UserRole
import com.clinic.copilot.core.ui.DoctorBottomBar
import com.clinic.copilot.feature.admin.ui.AdminAuditScreen
import com.clinic.copilot.feature.admin.ui.AdminDashboardScreen
import com.clinic.copilot.feature.admin.ui.AdminDoctorsScreen
import com.clinic.copilot.feature.admin.ui.AdminUsersReviewsScreen
import com.clinic.copilot.feature.appointments.ui.AppointmentsScreen
import com.clinic.copilot.feature.auth.ui.AuthNavigation
import com.clinic.copilot.feature.doctor.ui.DoctorDashboardScreen
import com.clinic.copilot.feature.doctor.ui.DoctorProfileScreen
import com.clinic.copilot.feature.doctor.ui.DoctorScheduleScreen
import com.clinic.copilot.feature.doctors.ui.DoctorsScreen
import com.clinic.copilot.feature.home.ui.HomeScreen
import com.clinic.copilot.feature.profile.ui.ProfileScreen
import com.clinic.copilot.feature.triage.ui.TriageScreen
import com.clinic.copilot.ui.chat.ChatScreen
import com.clinic.copilot.ui.conversations.ConversationListScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel léger fournissant l'identité et le rôle courant au graphe de navigation.
 */
@HiltViewModel
class AppSessionViewModel @Inject constructor(
    private val tokenProvider: SessionTokenProvider,
) : ViewModel() {
    fun role(): UserRole = tokenProvider.obtenirRole()
    fun userId(): String = tokenProvider.obtenirUtilisateurId().ifBlank { "user" }
}

/**
 * Routes du graphe global de l'application Clinic Copilot (Patient, Médecin, Admin).
 */
object AppRoutes {
    const val AUTH = "app/auth"

    // Espace Patient
    const val HOME = "app/home"
    const val TRIAGE = "app/triage"
    const val DOCTORS = "app/doctors"
    const val APPOINTMENTS = "app/appointments"
    const val MESSAGES = "app/messages"
    const val CHAT = "app/chat/{conversationId}/{nomContact}/{currentUserId}"
    const val PROFILE = "app/profile"

    // Espace Médecin
    const val DOCTOR_DASHBOARD = "doctor/dashboard"
    const val DOCTOR_SCHEDULE = "doctor/schedule"
    const val DOCTOR_MESSAGES = "doctor/messages"
    const val DOCTOR_PROFILE = "doctor/profile"

    // Espace Administrateur
    const val ADMIN_DASHBOARD = "admin/dashboard"
    const val ADMIN_DOCTORS = "admin/doctors"
    const val ADMIN_USERS = "admin/users"
    const val ADMIN_AUDIT = "admin/audit"

    fun chat(conversationId: String, nomContact: String, currentUserId: String) =
        "app/chat/${Uri.encode(conversationId)}/${Uri.encode(nomContact)}/${Uri.encode(currentUserId)}"
}

/**
 * Graphe de navigation unifié et adaptatif selon le rôle Keycloak (`PATIENT`, `DOCTOR`, `ADMIN`).
 */
@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    sessionViewModel: AppSessionViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()

    val onLogout: () -> Unit = {
        navController.navigate(AppRoutes.AUTH) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.AUTH,
        modifier = modifier,
    ) {
        // ── 1. Authentification & routage adaptatif par rôle ────────────────
        composable(AppRoutes.AUTH) {
            AuthNavigation(
                onAuthentifie = { _ ->
                    val target = when (sessionViewModel.role()) {
                        UserRole.DOCTOR -> AppRoutes.DOCTOR_DASHBOARD
                        UserRole.ADMIN -> AppRoutes.ADMIN_DASHBOARD
                        UserRole.PATIENT -> AppRoutes.HOME
                    }
                    navController.navigate(target) {
                        popUpTo(AppRoutes.AUTH) { inclusive = true }
                    }
                },
            )
        }

        // ── 2. Espace Patient ───────────────────────────────────────────────
        composable(AppRoutes.HOME) {
            HomeScreen(
                onAllerTriage = { navController.navigate(AppRoutes.TRIAGE) },
                onAllerMessages = { navController.navigate(AppRoutes.MESSAGES) },
                onAllerMedecins = { navController.navigate(AppRoutes.DOCTORS) },
                onAllerRdv = { navController.navigate(AppRoutes.APPOINTMENTS) },
                onAllerProfil = { navController.navigate(AppRoutes.PROFILE) },
            )
        }

        composable(AppRoutes.TRIAGE) {
            TriageScreen(
                onRetour = { navController.popBackStack() },
                onAllerAnnuaire = { _ -> navController.navigate(AppRoutes.DOCTORS) },
            )
        }

        composable(AppRoutes.DOCTORS) {
            DoctorsScreen(
                onDoctorMessageClick = { doc ->
                    navController.navigate(
                        AppRoutes.chat(
                            conversationId = "conv-${doc.id}",
                            nomContact = doc.nomComplet,
                            currentUserId = sessionViewModel.userId(),
                        ),
                    )
                },
                onAccueil = { navController.navigate(AppRoutes.HOME) },
                onRdv = { navController.navigate(AppRoutes.APPOINTMENTS) },
                onMessages = { navController.navigate(AppRoutes.MESSAGES) },
                onProfil = { navController.navigate(AppRoutes.PROFILE) },
            )
        }

        composable(AppRoutes.APPOINTMENTS) {
            AppointmentsScreen(
                onAccueil = { navController.navigate(AppRoutes.HOME) },
                onMedecins = { navController.navigate(AppRoutes.DOCTORS) },
                onMessages = { navController.navigate(AppRoutes.MESSAGES) },
                onProfil = { navController.navigate(AppRoutes.PROFILE) },
            )
        }

        composable(AppRoutes.MESSAGES) {
            ConversationListScreen(
                onConversationClick = { conversation ->
                    navController.navigate(
                        AppRoutes.chat(
                            conversationId = conversation.id,
                            nomContact = conversation.nomContact,
                            currentUserId = sessionViewModel.userId(),
                        ),
                    )
                },
                onAccueil = { navController.navigate(AppRoutes.HOME) },
                onMedecins = { navController.navigate(AppRoutes.DOCTORS) },
                onRdv = { navController.navigate(AppRoutes.APPOINTMENTS) },
                onProfil = { navController.navigate(AppRoutes.PROFILE) },
            )
        }

        composable(
            route = AppRoutes.CHAT,
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType },
                navArgument("nomContact") { type = NavType.StringType },
                navArgument("currentUserId") { type = NavType.StringType },
            ),
        ) {
            ChatScreen(onRetour = { navController.popBackStack() })
        }

        composable(AppRoutes.PROFILE) {
            ProfileScreen(
                onDeconnexion = onLogout,
                onAccueil = { navController.navigate(AppRoutes.HOME) },
                onMedecins = { navController.navigate(AppRoutes.DOCTORS) },
                onRdv = { navController.navigate(AppRoutes.APPOINTMENTS) },
                onMessages = { navController.navigate(AppRoutes.MESSAGES) },
            )
        }

        // ── 3. Espace Médecin ───────────────────────────────────────────────
        composable(AppRoutes.DOCTOR_DASHBOARD) {
            DoctorDashboardScreen(
                onAgenda = { navController.navigate(AppRoutes.DOCTOR_SCHEDULE) },
                onMessages = { navController.navigate(AppRoutes.DOCTOR_MESSAGES) },
                onProfil = { navController.navigate(AppRoutes.DOCTOR_PROFILE) },
                onDeconnexion = onLogout,
            )
        }

        composable(AppRoutes.DOCTOR_SCHEDULE) {
            DoctorScheduleScreen(
                onDashboard = { navController.navigate(AppRoutes.DOCTOR_DASHBOARD) },
                onMessages = { navController.navigate(AppRoutes.DOCTOR_MESSAGES) },
                onProfil = { navController.navigate(AppRoutes.DOCTOR_PROFILE) },
                onDeconnexion = onLogout,
            )
        }

        composable(AppRoutes.DOCTOR_MESSAGES) {
            ConversationListScreen(
                onConversationClick = { conversation ->
                    navController.navigate(
                        AppRoutes.chat(
                            conversationId = conversation.id,
                            nomContact = conversation.nomContact,
                            currentUserId = sessionViewModel.userId(),
                        ),
                    )
                },
                customBottomBar = {
                    DoctorBottomBar(
                        selected = "Messages",
                        onDashboard = { navController.navigate(AppRoutes.DOCTOR_DASHBOARD) },
                        onSchedule = { navController.navigate(AppRoutes.DOCTOR_SCHEDULE) },
                        onMessages = {},
                        onProfile = { navController.navigate(AppRoutes.DOCTOR_PROFILE) },
                    )
                },
            )
        }

        composable(AppRoutes.DOCTOR_PROFILE) {
            DoctorProfileScreen(
                onDashboard = { navController.navigate(AppRoutes.DOCTOR_DASHBOARD) },
                onAgenda = { navController.navigate(AppRoutes.DOCTOR_SCHEDULE) },
                onMessages = { navController.navigate(AppRoutes.DOCTOR_MESSAGES) },
                onDeconnexion = onLogout,
            )
        }

        // ── 4. Espace Administrateur ────────────────────────────────────────
        composable(AppRoutes.ADMIN_DASHBOARD) {
            AdminDashboardScreen(
                onDoctors = { navController.navigate(AppRoutes.ADMIN_DOCTORS) },
                onUsersReviews = { navController.navigate(AppRoutes.ADMIN_USERS) },
                onAudit = { navController.navigate(AppRoutes.ADMIN_AUDIT) },
                onDeconnexion = onLogout,
            )
        }

        composable(AppRoutes.ADMIN_DOCTORS) {
            AdminDoctorsScreen(
                onDashboard = { navController.navigate(AppRoutes.ADMIN_DASHBOARD) },
                onUsersReviews = { navController.navigate(AppRoutes.ADMIN_USERS) },
                onAudit = { navController.navigate(AppRoutes.ADMIN_AUDIT) },
                onDeconnexion = onLogout,
            )
        }

        composable(AppRoutes.ADMIN_USERS) {
            AdminUsersReviewsScreen(
                onDashboard = { navController.navigate(AppRoutes.ADMIN_DASHBOARD) },
                onDoctors = { navController.navigate(AppRoutes.ADMIN_DOCTORS) },
                onAudit = { navController.navigate(AppRoutes.ADMIN_AUDIT) },
                onDeconnexion = onLogout,
            )
        }

        composable(AppRoutes.ADMIN_AUDIT) {
            AdminAuditScreen(
                onDashboard = { navController.navigate(AppRoutes.ADMIN_DASHBOARD) },
                onDoctors = { navController.navigate(AppRoutes.ADMIN_DOCTORS) },
                onUsersReviews = { navController.navigate(AppRoutes.ADMIN_USERS) },
                onDeconnexion = onLogout,
            )
        }
    }
}
