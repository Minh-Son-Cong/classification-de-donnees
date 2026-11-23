package fr.univlille.sae302.model.knn;

import fr.univlille.sae302.model.Donnee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DistanceEuclidienneTest {

    private static final double DELTA = 1e-9;

    private DistanceEuclidienne distance;
    private Donnee a;
    private Donnee b;

    @BeforeEach
    void init() {
        distance = new DistanceEuclidienne();
        // valeurs réelles en texte, valeurs normalisées (0.1, 0.2) et (0.4, 0.6)
        a = new Donnee(List.of("1", "2"), List.of(0.1, 0.2), "A");
        b = new Donnee(List.of("4", "6"), List.of(0.4, 0.6), "B");
    }

    @Test
    void deuxAttributs() {
        // racine((0.1-0.4)^2 + (0.2-0.6)^2) = racine(0.09 + 0.16) = racine(0.25) = 0.5
        assertEquals(0.5, distance.entre(a, b), DELTA);
    }

    @Test
    void distanceEntreUnPointEtLuiMemeEstNulle() {
        assertEquals(0.0, distance.entre(a, a), DELTA);
    }

    @Test
    void distanceSymetrique() {
        assertEquals(distance.entre(a, b), distance.entre(b, a), DELTA);
    }

    @Test
    void dimensionTrois() {
        Donnee p = new Donnee(List.of("0", "0", "0"), List.of(0.0, 0.0, 0.0), "A");
        Donnee q = new Donnee(List.of("2", "4", "4"), List.of(0.2, 0.4, 0.4), "B");
        // racine(0.04 + 0.16 + 0.16) = racine(0.36) = 0.6
        assertEquals(0.6, distance.entre(p, q), DELTA);
    }

    @Test
    void resultatNonRationnel() {
        Donnee p = new Donnee(List.of("0", "0"), List.of(0.0, 0.0), "A");
        Donnee q = new Donnee(List.of("10", "10"), List.of(1.0, 1.0), "B");
        // racine(1 + 1) = racine(2)
        assertEquals(Math.sqrt(2), distance.entre(p, q), DELTA);
    }

    @Test
    void categorieIgnoree() {
        Donnee memeValeursAutreCategorie = new Donnee(List.of("1", "2"), List.of(0.1, 0.2), "Z");
        assertEquals(0.0, distance.entre(a, memeValeursAutreCategorie), DELTA);
    }

    @Test
    void nombreAttributsDifferent() {
        Donnee p = new Donnee(List.of("0", "0", "0"), List.of(0.0, 0.0, 0.0), "A");
        assertThrows(IllegalArgumentException.class, () -> distance.entre(a, p));
    }

    @Test
    void viaMethodeStatiqueDeDistance() {
        assertEquals(0.5, Distance.distance(a, b, distance), DELTA);
    }

    @Test
    void euclidienneInferieureOuEgaleAManhattan() {
        double manhattan = new DistanceManhattan().entre(a, b);
        assertTrue(distance.entre(a, b) <= manhattan);
    }
}
