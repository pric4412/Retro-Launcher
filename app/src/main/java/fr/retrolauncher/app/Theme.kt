package fr.retrolauncher.app

import androidx.compose.ui.graphics.Color

/** Couleurs d'un écran LCD : le fond éclairé et les pixels sombres. */
data class ThemeLcd(val nom: String, val fond: Color, val pixel: Color)

val THEMES = listOf(
    ThemeLcd("Classique", Color(0xFFC3C95B), Color(0xFF1E2410)),
    ThemeLcd("Bleu", Color(0xFF9CC3E6), Color(0xFF0B1B2B)),
    ThemeLcd("Ambre", Color(0xFFE8B04A), Color(0xFF2A1700)),
)

val COQUE = Color(0xFF111111)       // corps du téléphone
val TOUCHE_TEXTE = Color(0xFFF2F2F2)
val TOUCHE_LETTRES = Color(0xFF9A9A9A)
val VERT_APPEL = Color(0xFF3DDC84)
val ROUGE_RACCROCHER = Color(0xFFE53935)
