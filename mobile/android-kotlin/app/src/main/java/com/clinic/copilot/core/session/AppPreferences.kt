package com.clinic.copilot.core.session

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.appPreferencesStore by preferencesDataStore(name = "clinic_app_preferences")

/**
 * Préférences globales persistées localement avec Jetpack DataStore (critère F).
 *
 * Stocke notamment :
 * - l'URL de l'API Gateway (par défaut `http://10.0.2.2:8080/` pour l'émulateur Android) ;
 * - l'e-mail mémorisé pour la connexion rapide ;
 * - les préférences d'interface (mode compact, alertes).
 */
@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.appPreferencesStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var cachedGatewayUrl: String = DEFAULT_GATEWAY_URL

    init {
        scope.launch {
            gatewayBaseUrl.collect { url ->
                cachedGatewayUrl = url
            }
        }
    }

    val gatewayBaseUrl: Flow<String> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs -> normalizeBaseUrl(prefs[KEY_GATEWAY_URL] ?: DEFAULT_GATEWAY_URL) }

    val rememberedEmail: Flow<String> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs -> prefs[KEY_REMEMBERED_EMAIL].orEmpty() }

    val rememberMe: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs -> prefs[KEY_REMEMBER_ME] ?: false }

    val alertsEnabled: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs -> prefs[KEY_ALERTS_ENABLED] ?: true }

    val compactCards: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs -> prefs[KEY_COMPACT_CARDS] ?: false }

    fun currentGatewayHttpUrl(): HttpUrl? = normalizeBaseUrl(cachedGatewayUrl).toHttpUrlOrNull()

    fun currentGatewayUrlString(): String = normalizeBaseUrl(cachedGatewayUrl)

    suspend fun setGatewayBaseUrl(url: String) {
        val normalized = normalizeBaseUrl(url)
        cachedGatewayUrl = normalized
        dataStore.edit { prefs -> prefs[KEY_GATEWAY_URL] = normalized }
    }

    suspend fun setRememberedCredentials(email: String, remember: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_REMEMBER_ME] = remember
            if (remember && email.isNotBlank()) {
                prefs[KEY_REMEMBERED_EMAIL] = email.trim()
            } else if (!remember) {
                prefs.remove(KEY_REMEMBERED_EMAIL)
            }
        }
    }

    suspend fun setAlertsEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_ALERTS_ENABLED] = enabled }
    }

    suspend fun setCompactCards(compact: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_COMPACT_CARDS] = compact }
    }

    companion object {
        const val DEFAULT_GATEWAY_URL = "http://10.0.2.2:8080/"

        private val KEY_GATEWAY_URL = stringPreferencesKey("gateway_base_url")
        private val KEY_REMEMBERED_EMAIL = stringPreferencesKey("remembered_email")
        private val KEY_REMEMBER_ME = booleanPreferencesKey("remember_me")
        private val KEY_ALERTS_ENABLED = booleanPreferencesKey("alerts_enabled")
        private val KEY_COMPACT_CARDS = booleanPreferencesKey("compact_cards")

        fun normalizeBaseUrl(raw: String): String {
            val trimmed = raw.trim().ifBlank { DEFAULT_GATEWAY_URL }
            val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "http://$trimmed"
            }
            return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
        }
    }
}
