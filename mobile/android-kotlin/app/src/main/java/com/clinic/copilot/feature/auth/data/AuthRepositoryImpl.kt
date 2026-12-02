package com.clinic.copilot.feature.auth.data

import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.core.network.ClinicApiService
import com.clinic.copilot.core.network.PatientProfileUpdateRequest
import com.clinic.copilot.core.network.RegisterUserRequest
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.feature.auth.domain.AuthRepository
import com.clinic.copilot.feature.auth.domain.AuthResult
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implémentation réelle de [AuthRepository] connectée à Keycloak (`/realms/clinic/...`),
 * `identity-profile-service` (`/api/auth/register`) et `patient-profile-service` (`/api/patient-profiles/me`)
 * via l'API Gateway.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: ClinicApiService,
    private val tokenProvider: SessionTokenProvider,
    private val clinicRepository: ClinicRepository,
) : AuthRepository {

    override suspend fun seConnecter(email: String, motDePasse: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || motDePasse.isBlank()) {
            return AuthResult.Erreur("Veuillez saisir votre e-mail et votre mot de passe.")
        }
        return try {
            val tokenRes = api.loginKeycloak(
                username = cleanEmail,
                password = motDePasse,
            )
            tokenProvider.enregistrerToken(tokenRes.accessToken)
            clinicRepository.chargerDonneesSelonRole()
            AuthResult.Succes(tokenProvider.obtenirUtilisateurId().ifBlank { cleanEmail })
        } catch (e: HttpException) {
            val msg = when (e.code()) {
                400, 401 -> "E-mail ou mot de passe incorrect."
                403 -> "Ce compte est désactivé."
                else -> "Erreur serveur (${e.code()})."
            }
            AuthResult.Erreur(msg)
        } catch (e: Exception) {
            AuthResult.Erreur("Impossible de joindre l'API Gateway (${e.javaClass.simpleName}). Vérifiez l'URL et le réseau.")
        }
    }

    override suspend fun sInscrire(
        prenom: String,
        nom: String,
        email: String,
        motDePasse: String,
        dateNaissance: String,
        telephone: String,
        adresse: String,
    ): AuthResult {
        val cleanEmail = email.trim().lowercase()
        val cleanDob = dateNaissance.trim()
        if (prenom.isBlank() || nom.isBlank() || cleanEmail.isBlank() || motDePasse.length < 8) {
            return AuthResult.Erreur("Vérifiez les champs (mot de passe de 8 caractères minimum).")
        }
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(cleanDob)) {
            return AuthResult.Erreur("Date de naissance invalide (format attendu : AAAA-MM-JJ).")
        }
        return try {
            api.register(
                RegisterUserRequest(
                    firstName = prenom.trim(),
                    lastName = nom.trim(),
                    email = cleanEmail,
                    password = motDePasse,
                    dateOfBirth = cleanDob,
                    role = "PATIENT",
                ),
            )
            val tokenRes = api.loginKeycloak(
                username = cleanEmail,
                password = motDePasse,
            )
            tokenProvider.enregistrerToken(tokenRes.accessToken)

            if (telephone.isNotBlank() || adresse.isNotBlank()) {
                try {
                    api.updateMyPatientProfile(
                        PatientProfileUpdateRequest(
                            phoneNumber = telephone.trim().ifBlank { null },
                            address = adresse.trim().ifBlank { null },
                        ),
                    )
                } catch (_: Exception) {
                    // Le compte est créé ; la mise à jour du profil patient reste non bloquante
                }
            }

            clinicRepository.chargerDonneesSelonRole()
            AuthResult.Succes(tokenProvider.obtenirUtilisateurId().ifBlank { cleanEmail })
        } catch (e: HttpException) {
            val msg = when (e.code()) {
                409 -> "Un compte existe déjà avec cet e-mail."
                400 -> "Vérifiez les informations saisies (date de naissance, mot de passe)."
                else -> "Erreur lors de l'inscription (${e.code()})."
            }
            AuthResult.Erreur(msg)
        } catch (e: Exception) {
            AuthResult.Erreur("Impossible de joindre l'API Gateway (${e.javaClass.simpleName}).")
        }
    }
}
