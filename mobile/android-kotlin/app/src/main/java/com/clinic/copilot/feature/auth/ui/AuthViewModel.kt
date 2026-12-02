package com.clinic.copilot.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.session.AppPreferences
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.core.session.UserRole
import com.clinic.copilot.feature.auth.domain.AuthRepository
import com.clinic.copilot.feature.auth.domain.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** État partagé des deux écrans d'authentification (connexion + inscription). */
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val utilisateurConnecteId: String? = null,
    val roleConnecte: UserRole = UserRole.PATIENT,
    val rememberedEmail: String = "",
    val rememberMe: Boolean = false,
    val gatewayUrl: String = AppPreferences.DEFAULT_GATEWAY_URL,
)

/**
 * ViewModel commun pour LoginScreen et RegisterScreen.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val appPreferences: AppPreferences,
    private val tokenProvider: SessionTokenProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            appPreferences.rememberedEmail.collect { email ->
                _uiState.update { it.copy(rememberedEmail = email) }
            }
        }
        viewModelScope.launch {
            appPreferences.rememberMe.collect { remember ->
                _uiState.update { it.copy(rememberMe = remember) }
            }
        }
        viewModelScope.launch {
            appPreferences.gatewayBaseUrl.collect { url ->
                _uiState.update { it.copy(gatewayUrl = url) }
            }
        }
    }

    fun seConnecter(email: String, motDePasse: String, rememberMe: Boolean = false) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            appPreferences.setRememberedCredentials(email, rememberMe)
            val result = repository.seConnecter(email, motDePasse)
            _uiState.update {
                when (result) {
                    is AuthResult.Succes -> it.copy(
                        isLoading = false,
                        utilisateurConnecteId = result.userId,
                        roleConnecte = tokenProvider.obtenirRole(),
                    )
                    is AuthResult.Erreur -> it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun sInscrire(
        prenom: String,
        nom: String,
        email: String,
        motDePasse: String,
        dateNaissance: String,
        telephone: String,
        adresse: String,
    ) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.sInscrire(
                prenom = prenom,
                nom = nom,
                email = email,
                motDePasse = motDePasse,
                dateNaissance = dateNaissance,
                telephone = telephone,
                adresse = adresse,
            )
            _uiState.update {
                when (result) {
                    is AuthResult.Succes -> it.copy(
                        isLoading = false,
                        utilisateurConnecteId = result.userId,
                        roleConnecte = tokenProvider.obtenirRole(),
                    )
                    is AuthResult.Erreur -> it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun sauvegarderGateway(url: String) {
        viewModelScope.launch {
            appPreferences.setGatewayBaseUrl(url)
        }
    }

    fun effacerErreur() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
