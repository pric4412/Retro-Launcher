package fr.retrolauncher.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class T9Test {

    @Test
    fun `convertit un nom simple en chiffres`() {
        assertEquals("247663", T9.versChiffres("Chrome"))
    }

    @Test
    fun `ignore les accents et la casse`() {
        assertEquals("73452437", T9.versChiffres("Réglages"))
    }

    @Test
    fun `trouve une appli par le debut d'un mot`() {
        assertTrue(T9.correspond("Google Maps", "627"))
    }

    @Test
    fun `refuse une sequence qui ne correspond pas`() {
        assertFalse(T9.correspond("Chrome", "9"))
    }

    @Test
    fun `saisie vide correspond a tout`() {
        assertTrue(T9.correspond("Chrome", ""))
    }
}
