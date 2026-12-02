package com.clinic.copilot.core.data

import com.clinic.copilot.core.model.LocalNotification
import com.clinic.copilot.core.model.LocalRendezVous
import com.clinic.copilot.core.model.NotificationType
import com.clinic.copilot.core.model.StatutRdv
import com.clinic.copilot.core.network.AdminDoctorSummaryDto
import com.clinic.copilot.core.network.AdminReviewDto
import com.clinic.copilot.core.network.AdminStatusRequest
import com.clinic.copilot.core.network.AppointmentDto
import com.clinic.copilot.core.network.AuditEntryDto
import com.clinic.copilot.core.network.BookAppointmentRequest
import com.clinic.copilot.core.network.ClinicApiService
import com.clinic.copilot.core.network.CreateReviewRequest
import com.clinic.copilot.core.network.DoctorProfileDto
import com.clinic.copilot.core.network.DoctorProfileUpdateRequest
import com.clinic.copilot.core.network.DoctorRatingDto
import com.clinic.copilot.core.network.DoctorSummaryDto
import com.clinic.copilot.core.network.HideReviewRequest
import com.clinic.copilot.core.network.PatientProfileDto
import com.clinic.copilot.core.network.PatientProfileUpdateRequest
import com.clinic.copilot.core.network.ReviewDto
import com.clinic.copilot.core.network.ScheduleRequestDto
import com.clinic.copilot.core.network.TimeSlotDto
import com.clinic.copilot.core.network.UserSummaryDto
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.core.session.UserRole
import com.clinic.copilot.feature.appointments.domain.DocumentMedical
import com.clinic.copilot.feature.appointments.domain.StatutPrise
import com.clinic.copilot.feature.appointments.domain.TraitementPilulier
import com.clinic.copilot.feature.doctors.domain.Doctor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dépôt central connecté à l'API Gateway (`ClinicApiService`) pour les 3 rôles :
 * Patient, Médecin et Administrateur.
 */
@Singleton
class ClinicRepository @Inject constructor(
    private val api: ClinicApiService,
    private val tokenProvider: SessionTokenProvider,
) {
    // ── État Patient ───────────────────────────────────────────────────────────
    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors.asStateFlow()

    private val _rendezVous = MutableStateFlow<List<LocalRendezVous>>(emptyList())
    val rendezVous: StateFlow<List<LocalRendezVous>> = _rendezVous.asStateFlow()

    private val _traitements = MutableStateFlow<List<TraitementPilulier>>(emptyList())
    val traitements: StateFlow<List<TraitementPilulier>> = _traitements.asStateFlow()

    private val _documents = MutableStateFlow<List<DocumentMedical>>(emptyList())
    val documents: StateFlow<List<DocumentMedical>> = _documents.asStateFlow()

    private val _notifications = MutableStateFlow<List<LocalNotification>>(emptyList())
    val notifications: StateFlow<List<LocalNotification>> = _notifications.asStateFlow()

    private val _patientProfile = MutableStateFlow<PatientProfileDto?>(null)
    val patientProfile: StateFlow<PatientProfileDto?> = _patientProfile.asStateFlow()

    // ── État Médecin ───────────────────────────────────────────────────────────
    private val _doctorProfile = MutableStateFlow<DoctorProfileDto?>(null)
    val doctorProfile: StateFlow<DoctorProfileDto?> = _doctorProfile.asStateFlow()

    private val _doctorAppointments = MutableStateFlow<List<AppointmentDto>>(emptyList())
    val doctorAppointments: StateFlow<List<AppointmentDto>> = _doctorAppointments.asStateFlow()

    private val _doctorSlots = MutableStateFlow<List<TimeSlotDto>>(emptyList())
    val doctorSlots: StateFlow<List<TimeSlotDto>> = _doctorSlots.asStateFlow()

    private val _doctorReviews = MutableStateFlow<List<ReviewDto>>(emptyList())
    val doctorReviews: StateFlow<List<ReviewDto>> = _doctorReviews.asStateFlow()

    private val _doctorRating = MutableStateFlow<DoctorRatingDto?>(null)
    val doctorRating: StateFlow<DoctorRatingDto?> = _doctorRating.asStateFlow()

    // ── État Admin ─────────────────────────────────────────────────────────────
    private val _adminUsers = MutableStateFlow<List<UserSummaryDto>>(emptyList())
    val adminUsers: StateFlow<List<UserSummaryDto>> = _adminUsers.asStateFlow()

    private val _adminDoctors = MutableStateFlow<List<AdminDoctorSummaryDto>>(emptyList())
    val adminDoctors: StateFlow<List<AdminDoctorSummaryDto>> = _adminDoctors.asStateFlow()

    private val _adminReviews = MutableStateFlow<List<AdminReviewDto>>(emptyList())
    val adminReviews: StateFlow<List<AdminReviewDto>> = _adminReviews.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditEntryDto>>(emptyList())
    val auditLogs: StateFlow<List<AuditEntryDto>> = _auditLogs.asStateFlow()

    // ── Identité courante ──────────────────────────────────────────────────────
    fun userRole(): UserRole = tokenProvider.obtenirRole()

    fun utilisateurId(): String = tokenProvider.obtenirUtilisateurId()

    fun prenomUtilisateur(): String =
        when (userRole()) {
            UserRole.DOCTOR -> _doctorProfile.value?.firstName
            UserRole.PATIENT -> tokenProvider.prenom
            UserRole.ADMIN -> tokenProvider.prenom
        }?.takeIf { it.isNotBlank() }
            ?: tokenProvider.prenom.takeIf { it.isNotBlank() }
            ?: userRole().libelle

    fun nomCompletUtilisateur(): String {
        val full = when (userRole()) {
            UserRole.DOCTOR -> _doctorProfile.value?.let { listOfNotNull(it.title, it.firstName, it.lastName).joinToString(" ").trim() }
            UserRole.PATIENT -> null
            UserRole.ADMIN -> null
        }
        if (!full.isNullOrBlank()) return full
        return listOf(tokenProvider.prenom, tokenProvider.nom)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { tokenProvider.email.ifBlank { userRole().libelle } }
    }

    fun emailUtilisateur(): String = tokenProvider.email

    // ── Chargement par rôle ────────────────────────────────────────────────────

    suspend fun chargerDonneesSelonRole() {
        when (userRole()) {
            UserRole.PATIENT -> {
                chargerAnnuaireMedecins()
                chargerDonneesPatient()
            }
            UserRole.DOCTOR -> {
                chargerDonneesMedecin()
            }
            UserRole.ADMIN -> {
                chargerDonneesAdmin()
            }
        }
    }

    suspend fun chargerAnnuaireMedecins(query: String? = null, specialty: String? = null) {
        try {
            val page = api.getDoctors(query = query, specialty = specialty, page = 0, size = 40)
            _doctors.value = page.content.map { it.toDoctor() }
        } catch (_: Exception) {
            // Conserve la liste actuelle en cas d'indisponibilité réseau
        }
    }

    suspend fun chargerDonneesPatient() {
        try {
            _patientProfile.value = api.getMyPatientProfile()
        } catch (_: Exception) { }

        val patientUuid = tokenProvider.obtenirUtilisateurId()
        if (patientUuid.isNotBlank()) {
            try {
                val appts = api.getPatientAppointments(patientUuid)
                val doctorsById = _doctors.value.associateBy { it.id }
                _rendezVous.value = appts.map { dto ->
                    val doc = doctorsById[dto.doctorId]
                    val statut = when (dto.status.uppercase()) {
                        "CANCELLED" -> StatutRdv.ANNULE
                        "COMPLETED" -> StatutRdv.PASSE
                        else -> StatutRdv.A_VENIR
                    }
                    val datePart = dto.startTime.take(10).ifBlank { "—" }
                    val timePart = if (dto.startTime.length >= 16) dto.startTime.substring(11, 16) else "—"
                    LocalRendezVous(
                        id = dto.id.toString(),
                        doctorId = dto.doctorId,
                        nomMedecin = doc?.nomComplet ?: "Dr #${dto.doctorId.take(6)}",
                        specialite = doc?.specialite ?: "",
                        dateTexte = datePart,
                        heure = timePart,
                        lieu = doc?.adresse ?: "Cabinet",
                        motif = dto.reason ?: "Consultation",
                        teleconsultation = false,
                        statut = statut,
                    )
                }
            } catch (_: Exception) { }
        }

        chargerNotifications()
    }

    suspend fun mettreAJourProfilPatient(request: PatientProfileUpdateRequest): Result<PatientProfileDto> {
        return try {
            val updated = api.updateMyPatientProfile(request)
            _patientProfile.value = updated
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun chargerCreneauxMedecin(doctorId: String, date: String? = null): List<TimeSlotDto> {
        return try {
            api.getDoctorSlots(doctorId = doctorId, date = date, status = "AVAILABLE")
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun chargerNotifications() {
        try {
            val page = api.getNotifications(page = 0, size = 30)
            _notifications.value = page.content.map { dto ->
                val nType = when {
                    dto.type.contains("REMINDER", ignoreCase = true) -> NotificationType.PILULIER
                    dto.type.contains("TRIAGE", ignoreCase = true) -> NotificationType.TRIAGE
                    dto.type.contains("CHAT", ignoreCase = true) || dto.type.contains("MESSAGE", ignoreCase = true) -> NotificationType.MESSAGE
                    else -> NotificationType.RAPPEL_RDV
                }
                LocalNotification(
                    id = dto.id,
                    titre = dto.title,
                    message = dto.message,
                    dateTexte = dto.createdAt.take(10).ifBlank { "Aujourd'hui" },
                    type = nType,
                    estLue = dto.seen,
                )
            }
        } catch (_: Exception) { }
    }

    suspend fun reserverRdv(
        doctor: Doctor,
        dateTexte: String,
        heure: String,
        motif: String,
        teleconsultation: Boolean,
        timeSlotId: Long? = null,
    ) {
        val patientUuid = tokenProvider.obtenirUtilisateurId()
        try {
            val resolvedSlotId = timeSlotId
                ?: api.getDoctorSlots(doctorId = doctor.id, status = "AVAILABLE").firstOrNull()?.id
                ?: 1L
            api.bookAppointment(
                BookAppointmentRequest(
                    patientId = patientUuid,
                    doctorId = doctor.id,
                    timeSlotId = resolvedSlotId,
                    reason = motif,
                ),
            )
            chargerDonneesPatient()
        } catch (_: Exception) {
            val local = LocalRendezVous(
                id = System.currentTimeMillis().toString(),
                doctorId = doctor.id,
                nomMedecin = doctor.nomComplet,
                specialite = doctor.specialite,
                dateTexte = dateTexte,
                heure = heure,
                lieu = if (teleconsultation) "Téléconsultation" else doctor.adresse,
                motif = motif,
                teleconsultation = teleconsultation,
                statut = StatutRdv.A_VENIR,
            )
            _rendezVous.value = listOf(local) + _rendezVous.value
        }
    }

    suspend fun annulerRdv(rdvId: String) {
        rdvId.toLongOrNull()?.let { numericId ->
            try {
                api.cancelAppointment(numericId)
            } catch (_: Exception) { }
        }
        _rendezVous.value = _rendezVous.value.map {
            if (it.id == rdvId) it.copy(statut = StatutRdv.ANNULE) else it
        }
    }

    suspend fun noterRdv(rdv: LocalRendezVous, note: Int, commentaire: String) {
        try {
            api.createReview(
                CreateReviewRequest(
                    doctorId = rdv.doctorId,
                    rating = note,
                    comment = commentaire,
                    authorName = nomCompletUtilisateur(),
                ),
            )
        } catch (_: Exception) { }
        _rendezVous.value = _rendezVous.value.map {
            if (it.id == rdv.id) it.copy(aUnAvis = true, notePatient = note, noteAttribuee = note, avisLaisse = commentaire) else it
        }
    }

    suspend fun marquerNotificationLue(id: String) {
        try {
            api.markNotificationRead(id)
        } catch (_: Exception) { }
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(estLue = true) else it
        }
    }

    suspend fun toutMarquerNotificationsLues() {
        try {
            api.markAllNotificationsRead()
        } catch (_: Exception) { }
        _notifications.value = _notifications.value.map { it.copy(estLue = true) }
    }

    fun validerPriseMedicament(id: String) {
        _traitements.value = _traitements.value.map {
            if (it.id == id) it.copy(statutPrise = StatutPrise.PRIS) else it
        }
    }

    // ── Actions Médecin ────────────────────────────────────────────────────────

    suspend fun chargerDonneesMedecin() {
        try {
            _doctorProfile.value = api.getMyDoctorProfile()
        } catch (_: Exception) { }

        val doctorId = _doctorProfile.value?.id?.takeIf { it.isNotBlank() }
            ?: tokenProvider.obtenirUtilisateurId()

        if (doctorId.isNotBlank()) {
            val fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME
            val from = LocalDateTime.now().minusDays(7).format(fmt)
            val to = LocalDateTime.now().plusDays(30).format(fmt)
            try {
                _doctorAppointments.value = api.getDoctorAppointments(doctorId, from, to)
            } catch (_: Exception) { }
            try {
                _doctorSlots.value = api.getDoctorSlots(doctorId)
            } catch (_: Exception) { }
            try {
                _doctorReviews.value = api.getDoctorReviews(doctorId).content
            } catch (_: Exception) { }
            try {
                _doctorRating.value = api.getDoctorRating(doctorId)
            } catch (_: Exception) { }
        }
        chargerNotifications()
    }

    suspend fun changerStatutRdvMedecin(appointmentId: Long, nouveauStatut: String): Result<Unit> {
        return try {
            val updated = api.updateAppointmentStatus(appointmentId, nouveauStatut)
            _doctorAppointments.value = _doctorAppointments.value.map {
                if (it.id == appointmentId) updated else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun ajouterHoraireMedecin(request: ScheduleRequestDto): Result<Unit> {
        val doctorId = _doctorProfile.value?.id?.takeIf { it.isNotBlank() }
            ?: tokenProvider.obtenirUtilisateurId()
        return try {
            api.createDoctorSchedule(doctorId, request)
            _doctorSlots.value = api.getDoctorSlots(doctorId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun mettreAJourProfilMedecin(request: DoctorProfileUpdateRequest): Result<DoctorProfileDto> {
        return try {
            val updated = api.updateMyDoctorProfile(request)
            _doctorProfile.value = updated
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Actions Administrateur ─────────────────────────────────────────────────

    suspend fun chargerDonneesAdmin() {
        try {
            _adminUsers.value = api.getAllUsers()
        } catch (_: Exception) { }
        try {
            _adminDoctors.value = api.getAdminDoctors().content
        } catch (_: Exception) { }
        try {
            _adminReviews.value = api.getAdminReviews().content
        } catch (_: Exception) { }
        try {
            _auditLogs.value = api.getAuditLogs()
        } catch (_: Exception) { }
        chargerNotifications()
    }

    suspend fun basculerActivationUtilisateur(userId: String, activer: Boolean): Result<Unit> {
        return try {
            if (activer) api.activateUser(userId) else api.deactivateUser(userId)
            _adminUsers.value = _adminUsers.value.map {
                if (it.userId == userId) it.copy(isActive = activer) else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun supprimerUtilisateur(userId: String): Result<Unit> {
        return try {
            api.deleteUser(userId)
            _adminUsers.value = _adminUsers.value.filterNot { it.userId == userId }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changerStatutMedecinAdmin(doctorId: String, status: String, reason: String? = null): Result<Unit> {
        return try {
            val updated = api.updateDoctorStatus(doctorId, AdminStatusRequest(status = status, reason = reason))
            _adminDoctors.value = _adminDoctors.value.map {
                if (it.id == doctorId) updated else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun masquerAvisAdmin(reviewId: String, reason: String): Result<Unit> {
        return try {
            val updated = api.hideReview(reviewId, HideReviewRequest(reason = reason))
            _adminReviews.value = _adminReviews.value.map {
                if (it.id == reviewId) updated else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun publierAvisAdmin(reviewId: String): Result<Unit> {
        return try {
            val updated = api.publishReview(reviewId)
            _adminReviews.value = _adminReviews.value.map {
                if (it.id == reviewId) updated else it
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Crée un compte médecin complet (Keycloak/Identity + fiche annuaire Médecin)
     * sans perturber la session administrateur courante.
     */
    suspend fun creerCompteMedecinAdmin(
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
    ): Result<Unit> {
        return try {
            val cleanEmail = email.trim().lowercase()
            api.register(
                com.clinic.copilot.core.network.RegisterUserRequest(
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    email = cleanEmail,
                    password = password,
                    dateOfBirth = dateOfBirth.trim(),
                    role = "DOCTOR",
                ),
            )
            val tokenRes = api.loginKeycloak(
                username = cleanEmail,
                password = password,
            )
            api.createDoctorProfileWithToken(
                authorization = "Bearer ${tokenRes.accessToken}",
                request = DoctorProfileUpdateRequest(
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    title = title.trim().ifBlank { null },
                    bio = bio.trim().ifBlank { null },
                    licenseNumber = licenseNumber.trim(),
                    yearsExperience = yearsExperience,
                    phone = phone.trim().ifBlank { null },
                    addressLine = addressLine.trim().ifBlank { null },
                    city = city.trim().ifBlank { null },
                    governorate = governorate.trim().ifBlank { null },
                    postalCode = postalCode.trim().ifBlank { null },
                ),
            )
            chargerDonneesAdmin()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Déconnexion ────────────────────────────────────────────────────────────

    fun seDeconnecter() {
        tokenProvider.effacerSession()
        _rendezVous.value = emptyList()
        _notifications.value = emptyList()
        _patientProfile.value = null
        _doctorProfile.value = null
        _doctorAppointments.value = emptyList()
        _doctorSlots.value = emptyList()
        _doctorReviews.value = emptyList()
        _doctorRating.value = null
        _adminUsers.value = emptyList()
        _adminDoctors.value = emptyList()
        _adminReviews.value = emptyList()
        _auditLogs.value = emptyList()
    }

    private fun DoctorSummaryDto.toDoctor(): Doctor {
        val fullName = listOfNotNull(title, firstName, lastName).joinToString(" ").trim()
        val primarySpec = specialties.firstOrNull { it.primary }?.name
            ?: specialties.firstOrNull()?.name
            ?: "Médecine générale"
        val fullAddress = listOfNotNull(addressLine, city, governorate).filter { it.isNotBlank() }.joinToString(", ")
        return Doctor(
            id = id,
            nomComplet = fullName.ifBlank { "Médecin" },
            specialite = primarySpec,
            adresse = fullAddress.ifBlank { "Tunisie" },
            bio = bio ?: "Praticien vérifié sur Clinic Copilot.",
            mapX = ((longitude ?: 10.18) - 9.5).toFloat().coerceIn(0.1f, 0.9f),
            mapY = (1.0 - ((latitude ?: 36.8) - 34.0) / 3.5).toFloat().coerceIn(0.1f, 0.9f),
        )
    }
}
