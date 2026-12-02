package com.clinic.copilot.core.network

import com.squareup.moshi.Json

// ── Auth & Utilisateurs ────────────────────────────────────────────────────────

data class KeycloakTokenResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    @Json(name = "expires_in") val expiresIn: Long? = null,
)

data class RegisterUserRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val role: String = "PATIENT",
)

data class RegisterUserResponse(
    val userId: String? = null,
    val email: String? = null,
    val role: String? = null,
)

data class UserSummaryDto(
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val dateOfBirth: String? = null,
    val createdAt: String? = null,
    val role: String = "PATIENT",
    val isActive: Boolean = true,
)

// ── Pagination générique Spring ────────────────────────────────────────────────

data class PageDto<T>(
    val content: List<T> = emptyList(),
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val number: Int = 0,
)

// ── Annuaire & Profil Médecin ──────────────────────────────────────────────────

data class SpecialtySummaryDto(
    val code: String = "",
    val name: String = "",
    val primary: Boolean = false,
)

data class LanguageSummaryDto(
    val code: String = "",
    val name: String = "",
)

data class DoctorSummaryDto(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val title: String? = null,
    val bio: String? = null,
    val city: String? = null,
    val governorate: String? = null,
    val addressLine: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val yearsExperience: Int? = null,
    val specialties: List<SpecialtySummaryDto> = emptyList(),
)

data class DoctorProfileDto(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val title: String? = null,
    val bio: String? = null,
    val licenseNumber: String? = null,
    val yearsExperience: Int? = null,
    val phone: String? = null,
    val addressLine: String? = null,
    val city: String? = null,
    val governorate: String? = null,
    val postalCode: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val verificationStatus: String = "PENDING",
    val professionalStatus: String = "ACTIVE",
    val specialties: List<SpecialtySummaryDto> = emptyList(),
    val languages: List<LanguageSummaryDto> = emptyList(),
)

data class DoctorProfileUpdateRequest(
    val firstName: String,
    val lastName: String,
    val title: String? = null,
    val bio: String? = null,
    val licenseNumber: String,
    val yearsExperience: Int? = null,
    val phone: String? = null,
    val addressLine: String? = null,
    val city: String? = null,
    val governorate: String? = null,
    val postalCode: String? = null,
)

// ── Profil Patient ─────────────────────────────────────────────────────────────

data class PatientProfileDto(
    val userId: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val dateOfBirth: String? = null,
    val bloodType: String? = null,
    val allergies: String? = null,
    val medicalHistory: String? = null,
)

data class PatientProfileUpdateRequest(
    val firstName: String,
    val lastName: String,
    val phone: String? = null,
    val dateOfBirth: String? = null,
    val bloodType: String? = null,
    val allergies: String? = null,
    val medicalHistory: String? = null,
)

// ── Rendez-vous & Disponibilités ───────────────────────────────────────────────

data class AppointmentDto(
    val id: Long = 0,
    val patientId: String = "",
    val doctorId: String = "",
    val timeSlotId: Long? = null,
    val startTime: String = "",
    val endTime: String = "",
    val status: String = "PENDING",
    val reason: String? = null,
)

data class BookAppointmentRequest(
    val patientId: String,
    val doctorId: String,
    val timeSlotId: Long,
    val reason: String? = null,
)

data class TimeSlotDto(
    val id: Long = 0,
    val doctorId: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val status: String = "AVAILABLE",
)

data class ScheduleRequestDto(
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String,
    val slotDurationMinutes: Int = 30,
    val isActive: Boolean = true,
)

data class ScheduleResponseDto(
    val id: Long? = null,
    val doctorId: String? = null,
    val dayOfWeek: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val slotDurationMinutes: Int? = null,
    val isActive: Boolean? = null,
)

// ── Notifications ──────────────────────────────────────────────────────────────

data class NotificationDto(
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val message: String = "",
    val seen: Boolean = false,
    val createdAt: String = "",
)

// ── Avis & Modération ──────────────────────────────────────────────────────────

data class CreateReviewRequest(
    val doctorId: String,
    val rating: Int,
    val comment: String,
    val authorName: String,
)

data class ReviewDto(
    val id: String = "",
    val doctorId: String = "",
    val rating: Int = 0,
    val comment: String? = null,
    val authorName: String? = null,
    val status: String = "PUBLISHED",
    val createdAt: String = "",
)

data class DoctorRatingDto(
    val doctorId: String = "",
    val averageRating: Double = 0.0,
    val totalReviews: Long = 0,
)

// ── Triage IA ──────────────────────────────────────────────────────────────────

data class TriageStartRequest(
    val symptoms: String,
    val language: String = "fr",
    val age: Int? = null,
    val sex: String? = null,
    val durationDays: Int? = null,
    val intensity: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

data class TriageAnswerRequest(
    val answers: List<String>,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

data class PossibleConditionDto(
    val name: String = "",
    val probability: Double? = null,
)

data class TriageAssessmentDto(
    @Json(name = "urgency_level") val urgencyLevel: String = "N3",
    val confidence: Double = 0.0,
    @Json(name = "possible_conditions") val possibleConditions: List<PossibleConditionDto> = emptyList(),
    @Json(name = "recommended_specialty") val recommendedSpecialty: String? = null,
    @Json(name = "red_flags_detected") val redFlagsDetected: List<String> = emptyList(),
    @Json(name = "patient_explanation") val patientExplanation: String? = null,
    @Json(name = "doctor_summary") val doctorSummary: String? = null,
    @Json(name = "followup_questions") val followupQuestions: List<String> = emptyList(),
)

data class DoctorSuggestionDto(
    val id: String = "",
    val displayName: String = "",
    val city: String? = null,
    val governorate: String? = null,
    val distanceKm: Double? = null,
)

data class TriageSessionDto(
    val sessionId: String = "",
    val status: String = "",
    val language: String = "fr",
    val clarificationQuestions: List<String> = emptyList(),
    val preliminaryExplanation: String? = null,
    val assessment: TriageAssessmentDto? = null,
    val source: String? = null,
    val emergency: Boolean = false,
    val bookingAllowed: Boolean = true,
    val interimAdvice: List<String> = emptyList(),
    val suggestedDoctors: List<DoctorSuggestionDto> = emptyList(),
    val disclaimer: String? = null,
)

// ── Administration & Audit ─────────────────────────────────────────────────────

data class AdminDoctorSummaryDto(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val licenseNumber: String? = null,
    val city: String? = null,
    val verificationStatus: String = "PENDING",
    val professionalStatus: String = "ACTIVE",
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

data class AdminStatusRequest(
    val status: String,
    val reason: String? = null,
)

data class AdminReviewDto(
    val id: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val rating: Int = 0,
    val comment: String? = null,
    val authorName: String? = null,
    val status: String = "PUBLISHED",
    val moderationReason: String? = null,
    val createdAt: String? = null,
)

data class HideReviewRequest(
    val reason: String,
)

data class AuditEntryDto(
    val id: String = "",
    val at: String = "",
    val actor: String = "",
    val kind: String = "",
    val action: String = "",
    val target: String = "",
)
