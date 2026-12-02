package com.clinic.copilot.feature.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.core.model.LocalNotification
import com.clinic.copilot.core.network.AdminDoctorSummaryDto
import com.clinic.copilot.core.network.AdminReviewDto
import com.clinic.copilot.core.network.AuditEntryDto
import com.clinic.copilot.core.network.UserSummaryDto
import com.clinic.copilot.core.session.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminUiState(
    val users: List<UserSummaryDto> = emptyList(),
    val doctors: List<AdminDoctorSummaryDto> = emptyList(),
    val reviews: List<AdminReviewDto> = emptyList(),
    val auditLogs: List<AuditEntryDto> = emptyList(),
    val notifications: List<LocalNotification> = emptyList(),
    val gatewayUrl: String = AppPreferences.DEFAULT_GATEWAY_URL,
    val isLoading: Boolean = false,
    val feedbackMessage: String? = null,
    val estDeconnecte: Boolean = false,
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repository: ClinicRepository,
    private val appPreferences: AppPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { repository.adminUsers.collect { u -> _uiState.update { it.copy(users = u) } } }
        viewModelScope.launch { repository.adminDoctors.collect { d -> _uiState.update { it.copy(doctors = d) } } }
        viewModelScope.launch { repository.adminReviews.collect { r -> _uiState.update { it.copy(reviews = r) } } }
        viewModelScope.launch { repository.auditLogs.collect { a -> _uiState.update { it.copy(auditLogs = a) } } }
        viewModelScope.launch { repository.notifications.collect { n -> _uiState.update { it.copy(notifications = n) } } }
        viewModelScope.launch { appPreferences.gatewayBaseUrl.collect { url -> _uiState.update { it.copy(gatewayUrl = url) } } }
        rafraichir()
    }

    fun rafraichir() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.chargerDonneesAdmin()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun basculerActivationUtilisateur(userId: String, activer: Boolean) {
        viewModelScope.launch {
            val res = repository.basculerActivationUtilisateur(userId, activer)
            _uiState.update {
                it.copy(
                    feedbackMessage = if (res.isSuccess) {
                        if (activer) "Compte activé" else "Compte désactivé"
                    } else {
                        "Erreur lors de la mise à jour du compte"
                    },
                )
            }
        }
    }

    fun supprimerUtilisateur(userId: String) {
        viewModelScope.launch {
            val res = repository.supprimerUtilisateur(userId)
            _uiState.update {
                it.copy(
                    feedbackMessage = if (res.isSuccess) "Compte supprimé" else "Impossible de supprimer ce compte",
                )
            }
        }
    }

    fun changerStatutMedecin(doctorId: String, status: String, reason: String? = null) {
        viewModelScope.launch {
            val res = repository.changerStatutMedecinAdmin(doctorId, status, reason)
            _uiState.update {
                it.copy(
                    feedbackMessage = if (res.isSuccess) "Statut praticien : $status" else "Erreur lors du changement de statut",
                )
            }
        }
    }

    fun masquerAvis(reviewId: String, reason: String) {
        viewModelScope.launch {
            val res = repository.masquerAvisAdmin(reviewId, reason.ifBlank { "Modéré par l'administrateur" })
            _uiState.update {
                it.copy(
                    feedbackMessage = if (res.isSuccess) "Avis masqué" else "Erreur lors de la modération",
                )
            }
        }
    }

    fun publierAvis(reviewId: String) {
        viewModelScope.launch {
            val res = repository.publierAvisAdmin(reviewId)
            _uiState.update {
                it.copy(
                    feedbackMessage = if (res.isSuccess) "Avis publié" else "Erreur lors de la publication",
                )
            }
        }
    }

    fun creerCompteMedecin(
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
    ) {
        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || password.length < 8 || dateOfBirth.isBlank() || licenseNumber.isBlank()) {
            _uiState.update {
                it.copy(feedbackMessage = "Champs requis : Prénom, Nom, E-mail, Mot de passe (8+), Naissance (AAAA-MM-JJ), N° Licence")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.creerCompteMedecinAdmin(
                firstName = firstName,
                lastName = lastName,
                email = email,
                password = password,
                dateOfBirth = dateOfBirth,
                title = title,
                licenseNumber = licenseNumber,
                yearsExperience = yearsExperience,
                phone = phone,
                addressLine = addressLine,
                city = city,
                governorate = governorate,
                postalCode = postalCode,
                bio = bio,
            )
            _uiState.update {
                it.copy(
                    isLoading = false,
                    feedbackMessage = if (res.isSuccess) {
                        "Compte médecin créé avec succès"
                    } else {
                        "Échec création médecin : ${res.exceptionOrNull()?.message ?: "vérifiez les champs"}"
                    },
                )
            }
        }
    }

    fun sauvegarderGateway(url: String) {
        viewModelScope.launch {
            appPreferences.setGatewayBaseUrl(url)
            _uiState.update { it.copy(feedbackMessage = "URL Gateway mise à jour") }
        }
    }

    fun marquerNotificationLue(id: String) {
        viewModelScope.launch { repository.marquerNotificationLue(id) }
    }

    fun toutMarquerNotificationsLues() {
        viewModelScope.launch { repository.toutMarquerNotificationsLues() }
    }

    fun effacerFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun seDeconnecter() {
        repository.seDeconnecter()
        _uiState.update { it.copy(estDeconnecte = true) }
    }
}
