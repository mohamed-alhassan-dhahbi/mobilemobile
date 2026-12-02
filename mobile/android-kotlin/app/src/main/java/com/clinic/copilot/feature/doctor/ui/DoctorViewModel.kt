package com.clinic.copilot.feature.doctor.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.core.model.LocalNotification
import com.clinic.copilot.core.network.AppointmentDto
import com.clinic.copilot.core.network.DoctorProfileDto
import com.clinic.copilot.core.network.DoctorProfileUpdateRequest
import com.clinic.copilot.core.network.DoctorRatingDto
import com.clinic.copilot.core.network.ReviewDto
import com.clinic.copilot.core.network.ScheduleRequestDto
import com.clinic.copilot.core.network.TimeSlotDto
import com.clinic.copilot.core.session.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DoctorUiState(
    val profile: DoctorProfileDto? = null,
    val appointments: List<AppointmentDto> = emptyList(),
    val slots: List<TimeSlotDto> = emptyList(),
    val reviews: List<ReviewDto> = emptyList(),
    val rating: DoctorRatingDto? = null,
    val notifications: List<LocalNotification> = emptyList(),
    val prenom: String = "Docteur",
    val email: String = "",
    val gatewayUrl: String = AppPreferences.DEFAULT_GATEWAY_URL,
    val isLoading: Boolean = false,
    val feedbackMessage: String? = null,
    val estDeconnecte: Boolean = false,
)

@HiltViewModel
class DoctorViewModel @Inject constructor(
    private val repository: ClinicRepository,
    private val appPreferences: AppPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorUiState())
    val uiState: StateFlow<DoctorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.doctorProfile.collect { profile ->
                _uiState.update {
                    it.copy(
                        profile = profile,
                        prenom = repository.prenomUtilisateur(),
                        email = repository.emailUtilisateur(),
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.doctorAppointments.collect { list ->
                _uiState.update { it.copy(appointments = list) }
            }
        }
        viewModelScope.launch {
            repository.doctorSlots.collect { slots ->
                _uiState.update { it.copy(slots = slots) }
            }
        }
        viewModelScope.launch {
            repository.doctorReviews.collect { reviews ->
                _uiState.update { it.copy(reviews = reviews) }
            }
        }
        viewModelScope.launch {
            repository.doctorRating.collect { rating ->
                _uiState.update { it.copy(rating = rating) }
            }
        }
        viewModelScope.launch {
            repository.notifications.collect { notifs ->
                _uiState.update { it.copy(notifications = notifs) }
            }
        }
        viewModelScope.launch {
            appPreferences.gatewayBaseUrl.collect { url ->
                _uiState.update { it.copy(gatewayUrl = url) }
            }
        }
        rafraichir()
    }

    fun rafraichir() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.chargerDonneesMedecin()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun changerStatutRdv(appointmentId: Long, status: String) {
        viewModelScope.launch {
            val res = repository.changerStatutRdvMedecin(appointmentId, status)
            _uiState.update {
                it.copy(
                    feedbackMessage = if (res.isSuccess) "Statut mis à jour ($status)" else "Impossible de mettre à jour le statut",
                )
            }
        }
    }

    fun ajouterHoraire(dayOfWeek: String, startTime: String, endTime: String, durationMinutes: Int) {
        viewModelScope.launch {
            val res = repository.ajouterHoraireMedecin(
                ScheduleRequestDto(
                    dayOfWeek = dayOfWeek,
                    startTime = startTime,
                    endTime = endTime,
                    slotDurationMinutes = durationMinutes,
                    isActive = true,
                ),
            )
            _uiState.update {
                it.copy(
                    feedbackMessage = if (res.isSuccess) "Créneaux générés avec succès" else "Erreur lors de l'ajout de l'horaire",
                )
            }
        }
    }

    fun mettreAJourProfil(
        firstName: String,
        lastName: String,
        title: String,
        licenseNumber: String,
        yearsExperience: Int?,
        phone: String,
        city: String,
        bio: String,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.mettreAJourProfilMedecin(
                DoctorProfileUpdateRequest(
                    firstName = firstName.trim(),
                    lastName = lastName.trim(),
                    title = title.trim().ifBlank { null },
                    licenseNumber = licenseNumber.trim(),
                    yearsExperience = yearsExperience,
                    phone = phone.trim().ifBlank { null },
                    city = city.trim().ifBlank { null },
                    bio = bio.trim().ifBlank { null },
                ),
            )
            _uiState.update {
                it.copy(
                    isLoading = false,
                    feedbackMessage = if (res.isSuccess) "Profil praticien enregistré" else "Vérifiez les champs obligatoires",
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
