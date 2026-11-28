package fr.univlille.sae302.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColonneIgnoreeTest {

    private final ColonneIgnoree c = new ColonneIgnoree();

    @Test
    void toutEstNeutre() {
        assertEquals(0, c.numeriser("n'importe quoi"));
        assertEquals(0, c.normaliser(42));
        assertTrue(c.accepte("texte"));
        assertTrue(c.getValeursPossibles().isEmpty());
    }

    @Test
    void nEstPasUtilisee() {
        assertFalse(c.estUtilisee());
    }
}