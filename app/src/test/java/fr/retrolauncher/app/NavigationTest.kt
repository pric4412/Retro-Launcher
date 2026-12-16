package fr.retrolauncher.app

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationTest {

    @Test
    fun `la liste descend d'un element`() {
        assertEquals(1, Navigation.deplacerListe(0, 1, 5))
    }

    @Test
    fun `la liste boucle du dernier au premier`() {
        assertEquals(0, Navigation.deplacerListe(4, 1, 5))
    }

    @Test
    fun `la liste boucle du premier au dernier`() {
        assertEquals(4, Navigation.deplacerListe(0, -1, 5))
    }

    @Test
    fun `une liste vide renvoie zero`() {
        assertEquals(0, Navigation.deplacerListe(3, 1, 0))
    }

    @Test
    fun `la grille descend d'une ligne`() {
        assertEquals(5, Navigation.deplacerGrille(1, Direction.BAS, 10, 4))
    }

    @Test
    fun `la grille ne depasse pas le dernier element`() {
        assertEquals(9, Navigation.deplacerGrille(8, Direction.BAS, 10, 4))
    }

    @Test
    fun `la grille ne remonte pas au dessus de la premiere ligne`() {
        assertEquals(0, Navigation.deplacerGrille(2, Direction.HAUT, 10, 4))
    }
}
