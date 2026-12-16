package fr.nokialauncher.app

import java.text.Normalizer

/** Logique T9 pure (sans Android), donc testable en test unitaire. */
object T9 {
    private val touches = mapOf(
        '2' to "abc", '3' to "def", '4' to "ghi", '5' to "jkl",
        '6' to "mno", '7' to "pqrs", '8' to "tuv", '9' to "wxyz",
    )
    private val lettreVersChiffre: Map<Char, Char> =
        touches.flatMap { (chiffre, lettres) -> lettres.map { it to chiffre } }.toMap()

    /** Minuscules sans accents : "Réglages" -> "reglages". */
    fun normaliser(texte: String): String =
        Normalizer.normalize(texte, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()

    /** "Chrome" -> "247663". Les chiffres restent, le reste est ignoré. */
    fun versChiffres(texte: String): String =
        normaliser(texte).mapNotNull { c ->
            if (c.isDigit()) c else lettreVersChiffre[c]
        }.joinToString("")

    /** Vrai si le nom complet ou l'un de ses mots commence par la séquence tapée. */
    fun correspond(nom: String, saisie: String): Boolean {
        if (saisie.isEmpty()) return true
        if (versChiffres(nom).startsWith(saisie)) return true
        return nom.split(' ', '-', '_').any { versChiffres(it).startsWith(saisie) }
    }
}
