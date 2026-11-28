package fr.univlille.sae302.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ColonneOrdinalTest {

    private final ColonneOrdinal c = new ColonneOrdinal(List.of("petit", "moyen", "grand"));

    @Test
    void listeVideRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new ColonneOrdinal(List.of()));
    }

    @Test
    void numeriserDonneLIndex() {
        assertEquals(0, c.numeriser("petit"));
        assertEquals(2, c.numeriser(" grand "));
    }

    @Test
    void numeriserValeurInconnue() {
        assertThrows(IllegalArgumentException.class, () -> c.numeriser("geant"));
    }

    @Test
    void normaliser() {
        assertEquals(0.0, c.normaliser(0), 1e-9);
        assertEquals(0.5, c.normaliser(1), 1e-9);
        assertEquals(1.0, c.normaliser(2), 1e-9);
    }

    @Test
    void normaliserUneSeuleValeur() {
        assertEquals(0, new ColonneOrdinal(List.of("seul")).normaliser(0));
    }

    @Test
    void accepte() {
        assertTrue(c.accepte("moyen"));
        assertTrue(c.accepte(" moyen "));
        assertFalse(c.accepte("autre"));
        assertFalse(c.accepte(null));
    }

    @Test
    void valeursPossiblesEtCopieDefensive() {
        List<String> source = new ArrayList<>(List.of("a", "b"));
        ColonneOrdinal o = new ColonneOrdinal(source);
        source.add("c");
        assertEquals(List.of("a", "b"), o.getValeursPossibles());
        assertTrue(o.estUtilisee());
    }
}