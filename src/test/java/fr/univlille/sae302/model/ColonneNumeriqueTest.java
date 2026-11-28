package fr.univlille.sae302.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColonneNumeriqueTest {

    @Test
    void numeriser() {
        ColonneNumerique c = new ColonneNumerique(0, 10);
        assertEquals(3.5, c.numeriser(" 3.5 "));
        assertThrows(NumberFormatException.class, () -> c.numeriser("abc"));
    }

    @Test
    void normaliser() {
        ColonneNumerique c = new ColonneNumerique(0, 10);
        assertEquals(0.0, c.normaliser(0), 1e-9);
        assertEquals(0.5, c.normaliser(5), 1e-9);
        assertEquals(1.0, c.normaliser(10), 1e-9);
    }

    @Test
    void normaliserMinEgalMaxRetourneZero() {
        assertEquals(0, new ColonneNumerique(4, 4).normaliser(4));
    }

    @Test
    void accepte() {
        ColonneNumerique c = new ColonneNumerique(0, 10);
        assertTrue(c.accepte("3.2"));
        assertTrue(c.accepte("-7"));
        assertFalse(c.accepte("abc"));
        assertFalse(c.accepte(""));
        assertFalse(c.accepte(null));
        assertFalse(c.accepte("NaN"));
        assertFalse(c.accepte("Infinity"));
    }

    @Test
    void mettreAJourElargitLesBornes() {
        ColonneNumerique c = new ColonneNumerique(Double.MAX_VALUE, -Double.MAX_VALUE);
        c.mettreAJour(5);
        c.mettreAJour(2);
        c.mettreAJour(9);
        assertEquals(2, c.getMin());
        assertEquals(9, c.getMax());
    }

    @Test
    void mettreAJourNeReduitPasLesBornes() {
        ColonneNumerique c = new ColonneNumerique(0, 10);
        c.mettreAJour(5);
        assertEquals(0, c.getMin());
        assertEquals(10, c.getMax());
    }

    @Test
    void divers() {
        ColonneNumerique c = new ColonneNumerique(0, 1);
        assertTrue(c.estUtilisee());
        assertTrue(c.getValeursPossibles().isEmpty());
    }
}