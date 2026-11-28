package fr.univlille.sae302.model.knn;

import fr.univlille.sae302.model.ColonneNumerique;
import fr.univlille.sae302.model.Donnee;
import fr.univlille.sae302.model.JeuDeDonnees;
import fr.univlille.sae302.model.TypeColonne;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassifieurKnnTest {

    private JeuDeDonnees jeu;

    @BeforeEach
    void init() {
        jeu = jeu(
                donnee(0, 0, "A"), donnee(1, 0, "A"), donnee(0, 1, "A"),
                donnee(9, 9, "B"), donnee(10, 9, "B"), donnee(9, 10, "B"));
    }

    @Test
    void k1PrendLePlusProche() {
        ClassifieurKnn knn = new ClassifieurKnn(1, new DistanceEuclidienne());
        assertEquals("A", knn.classifier(donnee(0.5, 0.5, null), jeu));
        assertEquals("B", knn.classifier(donnee(9.5, 9.5, null), jeu));
    }

    @Test
    void vote_majoritaire() {
        JeuDeDonnees j = jeu(
                donnee(4, 4, "B"),
                donnee(3, 3, "A"),
                donnee(3, 4, "A"),
                donnee(9, 9, "B"));
        ClassifieurKnn knn = new ClassifieurKnn(3, new DistanceEuclidienne());
        assertEquals("A", knn.classifier(donnee(4, 3.5, null), j));
    }

    @Test
    void egaliteDeVotesFavoriseLePlusProche() {
        JeuDeDonnees j = jeu(donnee(0, 0, "A"), donnee(1, 0, "B"));
        ClassifieurKnn knn = new ClassifieurKnn(2, new DistanceEuclidienne());
        assertEquals("A", knn.classifier(donnee(0.2, 0, null), j));
        assertEquals("B", knn.classifier(donnee(0.8, 0, null), j));
    }

    @Test
    void fonctionneAvecManhattan() {
        ClassifieurKnn knn = new ClassifieurKnn(3, new DistanceManhattan());
        assertEquals("B", knn.classifier(donnee(8, 8, null), jeu));
    }

    @Test
    void parametresNullsRefuses() {
        ClassifieurKnn knn = new ClassifieurKnn(1, new DistanceEuclidienne());
        assertThrows(IllegalArgumentException.class, () -> knn.classifier(null, jeu));
        assertThrows(IllegalArgumentException.class,
                () -> knn.classifier(donnee(0, 0, null), null));
    }

    @Test
    void kSuperieurAuNombreDeDonnees() {
        ClassifieurKnn knn = new ClassifieurKnn(7, new DistanceEuclidienne());
        assertThrows(IllegalArgumentException.class,
                () -> knn.classifier(donnee(0, 0, null), jeu));
    }

    @Test
    void jeuVide() {
        ClassifieurKnn knn = new ClassifieurKnn(1, new DistanceEuclidienne());
        assertThrows(IllegalArgumentException.class,
                () -> knn.classifier(donnee(0, 0, null), jeu()));
    }

    @Test
    void donneesSansCategorieIgnorees() {
        JeuDeDonnees j = jeu(donnee(0, 0, null), donnee(1, 1, "A"));
        ClassifieurKnn knn = new ClassifieurKnn(2, new DistanceEuclidienne());
        assertThrows(IllegalArgumentException.class,
                () -> knn.classifier(donnee(0, 0, null), j));
        assertEquals("A",
                new ClassifieurKnn(1, new DistanceEuclidienne())
                        .classifier(donnee(0, 0, null), j));
    }

    @Test
    void settersEtGetters() {
        ClassifieurKnn knn = new ClassifieurKnn(3, new DistanceEuclidienne());
        assertEquals(3, knn.getK());
        knn.setK(5);
        assertEquals(5, knn.getK());
        Distance m = new DistanceManhattan();
        knn.setDistance(m);
        assertSame(m, knn.getDistance());
    }

    @Test
    void settersInvalides() {
        ClassifieurKnn knn = new ClassifieurKnn(3, new DistanceEuclidienne());
        assertThrows(IllegalArgumentException.class, () -> knn.setK(0));
        assertThrows(IllegalArgumentException.class, () -> knn.setK(-2));
        assertThrows(IllegalArgumentException.class, () -> knn.setDistance(null));
    }

    // ---------------------------------------------------------------------
    //  Helpers : construisent de vraies Donnee / JeuDeDonnees 2D
    //  (valeurs numérisées = normalisées = x, y ; seule la distance compte ici)
    // ---------------------------------------------------------------------

    private static Donnee donnee(double x, double y, String categorie) {
        List<Double> valeurs = List.of(x, y);
        return new Donnee(List.of(String.valueOf(x), String.valueOf(y)), valeurs, valeurs, categorie);
    }

    private static JeuDeDonnees jeu(Donnee... donnees) {
        List<TypeColonne> types = List.of(new ColonneNumerique(0, 10), new ColonneNumerique(0, 10));
        return new JeuDeDonnees(List.of("x", "y"), types, new ArrayList<>(List.of(donnees)));
    }
}