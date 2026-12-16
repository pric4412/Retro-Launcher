package fr.retrolauncher.app

/** Directions du pavé directionnel. */
enum class Direction { HAUT, BAS, GAUCHE, DROITE }

/** Toutes les touches du clavier dessiné. */
sealed interface Touche {
    data object SoftGauche : Touche
    data object SoftDroite : Touche
    data object Ok : Touche
    data object Appel : Touche
    data object Raccrocher : Touche
    data class Fleche(val direction: Direction) : Touche
    data class Chiffre(val caractere: Char) : Touche
}

/** Logique de déplacement pure (sans Android), testée en test unitaire. */
object Navigation {

    /** Liste verticale : on boucle du dernier au premier élément, et inversement. */
    fun deplacerListe(index: Int, delta: Int, taille: Int): Int {
        if (taille <= 0) return 0
        return ((index + delta) % taille + taille) % taille
    }

    /** Grille : on se déplace d'une case ou d'une ligne, sans sortir de la grille. */
    fun deplacerGrille(index: Int, direction: Direction, taille: Int, colonnes: Int): Int {
        if (taille <= 0) return 0
        val cible = when (direction) {
            Direction.HAUT -> index - colonnes
            Direction.BAS -> index + colonnes
            Direction.GAUCHE -> index - 1
            Direction.DROITE -> index + 1
        }
        return cible.coerceIn(0, taille - 1)
    }
}
