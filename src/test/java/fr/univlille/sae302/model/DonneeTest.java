package fr.univlille.sae302.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DonneeTest {

    private final List<String> reelles = List.of("1", "2");
    private final List<Double> nums = List.of(1.0, 2.0);
    private final List<Double> norms = List.of(0.1, 0.2);

    @Test
    void constructeurComplet() {
        Donnee d = new Donnee(reelles, nums, norms, "A");
        assertEquals("1", d.getValeurReelle(0));
        assertEquals(0.2, d.getValeurNormalisee(1));
        assertEquals(2.0, d.getValeursNumerisees(1));
        assertEquals("A", d.getCategorie());
    }

    @Test
    void constructeurSansCategorie() {
        Donnee d = new Donnee(reelles, nums, norms);
        assertNull(d.getCategorie());
    }

    @Test
    void setCategorie() {
        Donnee d = new Donnee(reelles, nums, norms);
        d.setCategorie("B");
        assertEquals("B", d.getCategorie());
    }

    @Test
    void valeursNullOuVidesRefusees() {
        assertThrows(IllegalArgumentException.class, () -> new Donnee(null, nums, norms, "A"));
        assertThrows(IllegalArgumentException.class, () -> new Donnee(List.of(), nums, norms, "A"));
    }

    @Test
    void normaliseesDeMauvaiseTailleRefusees() {
        assertThrows(IllegalArgumentException.class, () -> new Donnee(reelles, nums, List.of(0.1), "A"));
        assertThrows(IllegalArgumentException.class, () -> new Donnee(reelles, nums, null, "A"));
    }

    @Test
    void listesNonModifiables() {
        Donnee d = new Donnee(reelles, nums, norms, "A");
        assertThrows(UnsupportedOperationException.class, () -> d.getValeursReelles().add("x"));
        assertThrows(UnsupportedOperationException.class, () -> d.getValeursNormalisees().add(0.5));
    }

    @Test
    void copieDefensive() {
        List<String> modifiable = new java.util.ArrayList<>(reelles);
        Donnee d = new Donnee(modifiable, nums, norms, "A");
        modifiable.add("3");
        assertEquals(2, d.getValeursReelles().size());
    }

    @Test
    void toStringContientValeursEtCategorie() {
        String s = new Donnee(reelles, nums, norms, "A").toString();
        assertTrue(s.contains("[1, 2]"));
        assertTrue(s.contains("A"));
    }
}