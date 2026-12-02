package com.clinic.copilot.core.network

import com.clinic.copilot.core.session.AppPreferences
import com.clinic.copilot.core.session.TokenProvider
import com.clinic.copilot.data.remote.ChatApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Client réseau unique de l'application communiquant exclusivement avec l'API Gateway.
 *
 * Par défaut `http://10.0.2.2:8080/` (émulateur Android -> localhost:8080),
 * redirigé dynamiquement vers l'URL configurée dans [AppPreferences] via [DynamicGatewayInterceptor].
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val GATEWAY_BASE_URL = AppPreferences.DEFAULT_GATEWAY_URL
    private const val CHAT_BASE_URL = "${AppPreferences.DEFAULT_GATEWAY_URL}api/chat/"

    @Provides
    @Singleton
    fun fournirMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun fournirOkHttpClient(
        tokenProvider: TokenProvider,
        appPreferences: AppPreferences,
    ): OkHttpClient {
        val journalisation = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(DynamicGatewayInterceptor(appPreferences))
            .addInterceptor(AuthorizationInterceptor(tokenProvider))
            .addInterceptor(journalisation)
            .build()
    }

    @Provides
    @Singleton
    fun fournirRetrofit(moshi: Moshi, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(CHAT_BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    fun fournirChatApiService(retrofit: Retrofit): ChatApiService =
        retrofit.create(ChatApiService::class.java)

    @Provides
    @Singleton
    fun fournirClinicApiService(moshi: Moshi, client: OkHttpClient): ClinicApiService = Retrofit.Builder()
        .baseUrl(GATEWAY_BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(ClinicApiService::class.java)
}

/**
 * Réécrit dynamiquement le schéma, l'hôte et le port vers l'API Gateway mémorisée dans DataStore.
 */
internal class DynamicGatewayInterceptor(
    private val appPreferences: AppPreferences,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val targetBase = appPreferences.currentGatewayHttpUrl() ?: return chain.proceed(original)

        val rewrittenUrl = original.url.newBuilder()
            .scheme(targetBase.scheme)
            .host(targetBase.host)
            .port(targetBase.port)
            .build()

        return chain.proceed(
            original.newBuilder().url(rewrittenUrl).build(),
        )
    }
}

internal class AuthorizationInterceptor(
    private val tokenProvider: TokenProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider.obtenirToken()
        val request = chain.request()
        // Ne pas injecter d'ancien Bearer sur l'endpoint de login Keycloak ni sur l'inscription publique
        val path = request.url.encodedPath
        val isPublicAuthEndpoint = path.contains("/protocol/openid-connect/token") ||
            path.endsWith("/api/auth/register")
        val hasExplicitAuth = !request.header("Authorization").isNullOrBlank()
        val requete = if (token.isNullOrBlank() || isPublicAuthEndpoint || hasExplicitAuth) {
            request
        } else {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(requete)
    }
}
