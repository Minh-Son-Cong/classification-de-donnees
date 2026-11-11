package fr.univlille.sae302.model;

import fr.univlille.sae302.view.ObservateurNuagePoints;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JeuDeDonneesTest {
    private JeuDeDonnees jeu;

    private class ClassifieurFixe implements Classifieur {
        private String categorie;

        ClassifieurFixe(String categorie) {
            this.categorie = categorie;
        }

        @Override
        public String classifier(Donnee d, JeuDeDonnees jeu) {
            return categorie;
        }
    }

    @BeforeEach
    void setUp() {
        List<Donnee> donnees = new ArrayList<>();
        donnees.add(new Donnee(List.of(1.0, 2.0), "a"));
        donnees.add(new Donnee(List.of(3.0, 4.0), "b"));
        donnees.add(new Donnee(List.of(5.0, 6.0), "a")); // doublon de catégorie
        jeu = new JeuDeDonnees(new ArrayList<>(List.of("x", "y")), donnees);
    }

    @Test
    void getCategoriesSansDoublons() {
        List<String> cats = jeu.getCategories();
        assertEquals(2, cats.size());
        assertTrue(cats.contains("a"));
        assertTrue(cats.contains("b"));
    }

    @Test
    void ajouterPointVaDansPointsAjoutesMaisPasDansDonnees() {
        jeu.ajouterPoint(List.of(7.0, 8.0), new ClassifieurFixe("a"));

        assertEquals(1, jeu.getPointsAjoutes().size());
        assertEquals(3, jeu.getDonnees().size());
    }

    @Test
    void ajouterPointAppelleLesObservateurs() {
        int[] compteur = {0};
        ObservateurNuagePoints obs = () -> compteur[0]++;
        jeu.add(obs);

        jeu.ajouterPoint(List.of(7.0, 8.0), new ClassifieurFixe("a"));

        assertEquals(1, compteur[0]);
    }

    @Test
    void apresRemoveObservateurNestPlusAppele() {
        int[] compteur = {0};
        ObservateurNuagePoints obs = () -> compteur[0]++;
        jeu.add(obs);
        jeu.remove(obs);

        jeu.ajouterPoint(List.of(7.0, 8.0), new ClassifieurFixe("a"));

        assertEquals(0, compteur[0]);
    }
}
