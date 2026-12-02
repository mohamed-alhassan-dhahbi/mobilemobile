package com.clinic.copilot.core.session

import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Rôles applicatifs Keycloak extraits du jeton JWT (`realm_access.roles`).
 */
enum class UserRole(val libelle: String) {
    PATIENT("Patient"),
    DOCTOR("Médecin"),
    ADMIN("Administrateur"),
}

/**
 * Source unique du jeton JWT utilisé par les appels réseau de l'application.
 */
interface TokenProvider {
    fun obtenirToken(): String?
    fun obtenirUtilisateurId(): String
    fun obtenirRole(): UserRole
}

/**
 * Implémentation sécurisée en mémoire de la session JWT Keycloak.
 *
 * Ne persiste jamais le jeton en clair dans les logs et réinitialise
 * l'état complet lors de la déconnexion (critère H).
 */
@Singleton
class SessionTokenProvider @Inject constructor() : TokenProvider {

    @Volatile
    private var token: String? = null

    @Volatile
    private var userId: String = ""

    @Volatile
    var email: String = ""
        private set

    @Volatile
    var prenom: String = ""
        private set

    @Volatile
    var nom: String = ""
        private set

    @Volatile
    var role: UserRole = UserRole.PATIENT
        private set

    private val _roleFlow = MutableStateFlow(UserRole.PATIENT)
    val roleFlow: StateFlow<UserRole> = _roleFlow.asStateFlow()

    fun enregistrerToken(nouveauToken: String?) {
        val clean = nouveauToken?.takeIf { it.isNotBlank() }
        token = clean
        if (clean == null) {
            userId = ""
            email = ""
            prenom = ""
            nom = ""
            role = UserRole.PATIENT
            _roleFlow.value = UserRole.PATIENT
            return
        }
        try {
            val parts = clean.split(".")
            if (parts.size >= 2) {
                val payloadJson = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP))
                val obj = JSONObject(payloadJson)
                userId = obj.optString("sub", "")
                email = obj.optString("email", obj.optString("preferred_username", ""))
                prenom = obj.optString("given_name", "")
                nom = obj.optString("family_name", "")

                val rolesArray = obj.optJSONObject("realm_access")?.optJSONArray("roles")
                val roles = buildList {
                    if (rolesArray != null) {
                        for (i in 0 until rolesArray.length()) {
                            add(rolesArray.optString(i).uppercase())
                        }
                    }
                }
                val detectedRole = when {
                    "ADMIN" in roles -> UserRole.ADMIN
                    "DOCTOR" in roles -> UserRole.DOCTOR
                    else -> UserRole.PATIENT
                }
                role = detectedRole
                _roleFlow.value = detectedRole
            }
        } catch (_: Exception) {
            // JWT illisible : on conserve le token brut et le rôle par défaut
        }
    }

    fun effacerSession() {
        enregistrerToken(null)
    }

    fun estConnecte(): Boolean = !token.isNullOrBlank()

    override fun obtenirToken(): String? = token

    override fun obtenirUtilisateurId(): String = userId

    override fun obtenirRole(): UserRole = role
}
