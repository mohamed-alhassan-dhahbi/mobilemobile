package com.clinic.copilot.core.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrat Retrofit unifié vers l'API Gateway (`http://10.0.2.2:8080/` par défaut).
 * Couvre l'ensemble des 3 espaces : Patient, Médecin et Administrateur.
 */
interface ClinicApiService {

    // ── Authentification (Keycloak + identity-profile-service) ───────────────

    @FormUrlEncoded
    @POST("realms/clinic/protocol/openid-connect/token")
    suspend fun loginKeycloak(
        @Field("grant_type") grantType: String = "password",
        @Field("client_id") clientId: String = "clinic-web",
        @Field("username") username: String,
        @Field("password") password: String,
    ): KeycloakTokenResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterUserRequest): RegisterUserResponse

    // ── Annuaire & Profils Patient ───────────────────────────────────────────

    @GET("api/directory/doctors")
    suspend fun getDoctors(
        @Query("q") query: String? = null,
        @Query("specialty") specialty: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 30,
    ): PageDto<DoctorSummaryDto>

    @GET("api/patient-profiles/me")
    suspend fun getMyPatientProfile(): PatientProfileDto

    @PUT("api/patient-profiles/me")
    suspend fun updateMyPatientProfile(@Body request: PatientProfileUpdateRequest): PatientProfileDto

    // ── Rendez-vous & Disponibilités ─────────────────────────────────────────

    @GET("api/appointments/patient/{patientId}")
    suspend fun getPatientAppointments(@Path("patientId") patientId: String): List<AppointmentDto>

    @GET("api/appointments/doctor/{doctorId}")
    suspend fun getDoctorAppointments(
        @Path("doctorId") doctorId: String,
        @Query("from") from: String,
        @Query("to") to: String,
    ): List<AppointmentDto>

    @POST("api/appointments")
    suspend fun bookAppointment(@Body request: BookAppointmentRequest): AppointmentDto

    @POST("api/appointments/{id}/cancel")
    suspend fun cancelAppointment(
        @Path("id") id: Long,
        @Query("reason") reason: String = "Annulé depuis l'application mobile",
    ): AppointmentDto

    @PATCH("api/appointments/{id}/status")
    suspend fun updateAppointmentStatus(
        @Path("id") id: Long,
        @Query("status") status: String,
    ): AppointmentDto

    @GET("api/availability/doctors/{doctorId}/slots")
    suspend fun getDoctorSlots(
        @Path("doctorId") doctorId: String,
        @Query("date") date: String? = null,
        @Query("status") status: String? = null,
    ): List<TimeSlotDto>

    @POST("api/availability/doctors/{doctorId}/schedule")
    suspend fun createDoctorSchedule(
        @Path("doctorId") doctorId: String,
        @Body request: ScheduleRequestDto,
    ): ScheduleResponseDto

    // ── Espace Médecin ───────────────────────────────────────────────────────

    @GET("api/doctors/me")
    suspend fun getMyDoctorProfile(): DoctorProfileDto

    @POST("api/doctors/me")
    suspend fun createDoctorProfileWithToken(
        @retrofit2.http.Header("Authorization") authorization: String,
        @Body request: DoctorProfileUpdateRequest,
    ): DoctorProfileDto

    @PUT("api/doctors/me")
    suspend fun updateMyDoctorProfile(@Body request: DoctorProfileUpdateRequest): DoctorProfileDto

    @GET("api/doctors/{id}/reviews")
    suspend fun getDoctorReviews(
        @Path("id") doctorId: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageDto<ReviewDto>

    @GET("api/doctors/{id}/rating")
    suspend fun getDoctorRating(@Path("id") doctorId: String): DoctorRatingDto

    // ── Notifications ────────────────────────────────────────────────────────

    @GET("api/notifications")
    suspend fun getNotifications(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 30,
        @Query("unreadOnly") unreadOnly: Boolean = false,
    ): PageDto<NotificationDto>

    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String)

    @PATCH("api/notifications/read-all")
    suspend fun markAllNotificationsRead()

    // ── Avis Patient ─────────────────────────────────────────────────────────

    @POST("api/reviews")
    suspend fun createReview(@Body request: CreateReviewRequest): ReviewDto

    // ── Triage IA ────────────────────────────────────────────────────────────

    @POST("api/triage/sessions")
    suspend fun startTriage(@Body request: TriageStartRequest): TriageSessionDto

    @POST("api/triage/sessions/{id}/answers")
    suspend fun answerTriage(
        @Path("id") id: String,
        @Body request: TriageAnswerRequest,
    ): TriageSessionDto

    // ── Espace Administrateur ────────────────────────────────────────────────

    @GET("api/users")
    suspend fun getAllUsers(): List<UserSummaryDto>

    @PATCH("api/users/{userId}/activate")
    suspend fun activateUser(@Path("userId") userId: String)

    @PATCH("api/users/{userId}/deactivate")
    suspend fun deactivateUser(@Path("userId") userId: String)

    @DELETE("api/users/{userId}")
    suspend fun deleteUser(@Path("userId") userId: String)

    @GET("api/admin/doctors")
    suspend fun getAdminDoctors(
        @Query("verificationStatus") verificationStatus: String? = null,
        @Query("professionalStatus") professionalStatus: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50,
    ): PageDto<AdminDoctorSummaryDto>

    @PATCH("api/admin/doctors/{id}/status")
    suspend fun updateDoctorStatus(
        @Path("id") doctorId: String,
        @Body request: AdminStatusRequest,
    ): AdminDoctorSummaryDto

    @GET("api/admin/reviews")
    suspend fun getAdminReviews(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50,
    ): PageDto<AdminReviewDto>

    @PATCH("api/admin/reviews/{id}/hide")
    suspend fun hideReview(
        @Path("id") reviewId: String,
        @Body request: HideReviewRequest,
    ): AdminReviewDto

    @PATCH("api/admin/reviews/{id}/publish")
    suspend fun publishReview(@Path("id") reviewId: String): AdminReviewDto

    @GET("api/admin/audit")
    suspend fun getAuditLogs(): List<AuditEntryDto>
}
