package com.clinic.copilot.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palette moderne et contrastée du design system Clinic Copilot.
 */
object ChatColors {

    /** Fondations structurelles, headers, texte haute importance. */
    val primaryNavy: Color = Color(0xFF0B2545)

    /** Boutons d'action, états actifs, navigation sélectionnée. */
    val primaryBlue: Color = Color(0xFF1565D8)

    /** Exclusivement pour l'IA Copilot, badges de triage, glow. */
    val turquoiseAccent: Color = Color(0xFF0EA5A4)

    /** Fond des prompts IA, cartes sélectionnées. */
    val lightBlueSurface: Color = Color(0xFFEFF6FF)

    /** Fond de tous les écrans. */
    val medicalBackground: Color = Color(0xFFF4F8FC)

    /** Surface des cartes. */
    val cardSurface: Color = Color(0xFFFFFFFF)

    /** Texte principal. */
    val textMain: Color = Color(0xFF0F172A)

    /** Texte secondaire. */
    val textSecondary: Color = Color(0xFF64748B)

    /** Niveau de triage critique. */
    val urgenceCritique: Color = Color(0xFFDC2626)

    /** Niveau de triage consultation urgente. */
    val consultationUrgente: Color = Color(0xFFD97706)

    /** Niveau de triage routine médicale. */
    val routineMedicale: Color = Color(0xFF1565D8)

    /** Niveau de triage accompagnement IA. */
    val accompagnementIA: Color = Color(0xFF0EA5A4)

    /** État de validation réussie. */
    val validationSucces: Color = Color(0xFF059669)

    /** Teinte des badges confirmés. */
    val badgeTintConfirme: Color = Color(0xFFEFF6FF)

    /** Teinte des badges IA (12 % d'opacité). */
    val badgeTintIA: Color = Color(0x1F0EA5A4)
}
