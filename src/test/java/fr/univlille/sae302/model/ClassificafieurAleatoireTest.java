package fr.univlille.sae302.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ClassificafieurAleatoireTest {
    @Test
    public void categorieRetourneeToujoursDansGetCategorie() {
        List<Donnee> donnees = new ArrayList<>();
        donnees.add(new Donnee(List.of(1.0,2.0), "a"));
        donnees.add(new Donnee(List.of(3.0,4.0), "b"));
        donnees.add(new Donnee(List.of(5.0,6.0), "c"));
        JeuDeDonnees jeu = new JeuDeDonnees(List.of("x","y"), donnees);
        Classifieur classifieur = new ClassifieurAleatoire();
        Donnee innconnue = new Donnee(List.of(2.0,3.0));
        for (int i = 0; i < 100; i++){
            String cat = classifieur.classifier(innconnue, jeu);
            assertTrue(jeu.getCategories().contains(cat));
        }
    }
}
