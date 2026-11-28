package fr.univlille.sae302.model;

import java.util.ArrayList;
import fr.univlille.sae302.model.knn.ClassifieurKnn;
import fr.univlille.sae302.model.knn.DistanceEuclidienne;
import fr.univlille.sae302.view.ObservateurNuagePoints;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JeuDeDonneesTest {

    private JeuDeDonnees jeu;

    @BeforeEach
    void init() {
        jeu = jeu(donnee(0, 0, "A"), donnee(10, 10, "B"), donnee(1, 1, "A"));
    }

    @Test
    void getters() {
        assertEquals(List.of("x", "y"), jeu.getNomsAttributs());
        assertEquals(3, jeu.getDonnees().size());
        assertEquals(2, jeu.getTypes().size());
        assertTrue(jeu.getPointsAjoutes().isEmpty());
    }

    @Test
    void getCategoriesSansDoublons() {
        assertEquals(List.of("A", "B"), jeu.getCategories());
    }

    @Test
    void creerDonneeNumeriseEtNormalise() {
        Donnee d = jeu.creerDonnee(List.of("5", "10"));
        assertEquals(5.0, d.getValeursNumerisees(0));
        assertEquals(0.5, d.getValeurNormalisee(0), 1e-9);
        assertEquals(1.0, d.getValeurNormalisee(1), 1e-9);
        assertNull(d.getCategorie());
    }

    @Test
    void creerDonneeMauvaisNombreDeValeurs() {
        assertThrows(IllegalArgumentException.class, () -> jeu.creerDonnee(List.of("5")));
    }

    @Test
    void creerDonneeValeurInvalide() {
        assertThrows(IllegalArgumentException.class, () -> jeu.creerDonnee(List.of("abc", "5")));
    }

    @Test
    void ajouterPointClassifieEtStocke() {
        jeu.ajouterPoint(List.of("1", "1"), new ClassifieurKnn(1, new DistanceEuclidienne()));
        assertEquals(1, jeu.getPointsAjoutes().size());
        assertEquals("A", jeu.getPointsAjoutes().get(0).getCategorie());
        assertEquals(3, jeu.getDonnees().size(), "le point ajouté ne doit pas entrer dans les données d'apprentissage");
    }

    @Test
    void ajouterPointNotifieLesObservateurs() {
        int[] appels = {0};
        ObservateurNuagePoints obs = new ObservateurNuagePoints() {
            @Override
            public void update() { appels[0]++; }
        };
        jeu.add(obs);
        jeu.ajouterPoint(List.of("1", "1"), (d, j) -> "A");
        assertEquals(1, appels[0]);

        jeu.remove(obs);
        jeu.ajouterPoint(List.of("2", "2"), (d, j) -> "A");
        assertEquals(1, appels[0], "un observateur retiré ne doit plus être notifié");
    }

    // --- Helper : Donnee 2D (valeurs numérisées = normalisées = x, y) ---
    private static Donnee donnee(double x, double y, String categorie) {
        List<Double> valeurs = List.of(x, y);
        return new Donnee(List.of(String.valueOf(x), String.valueOf(y)), valeurs, valeurs, categorie);
    }

    // --- Helper : JeuDeDonnees 2D à partir de Donnee ---
    private static JeuDeDonnees jeu(Donnee... donnees) {
        List<TypeColonne> types = List.of(new ColonneNumerique(0, 10), new ColonneNumerique(0, 10));
        return new JeuDeDonnees(List.of("x", "y"), types, new ArrayList<>(List.of(donnees)));
    }
}