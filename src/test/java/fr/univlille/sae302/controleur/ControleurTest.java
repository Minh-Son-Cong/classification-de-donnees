package fr.univlille.sae302.controleur;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ControleurTest {
    @Test
    public void getNomsAttributsSansJeuRetourneListeVide(){
        assertTrue(new Controleur().getNomsAttributs().isEmpty());
    }
    @Test
    public void ajouterPoint(){
        assertDoesNotThrow(() -> new Controleur().ajouterPoint(List.of(1.0, 2.0)));
    }
    @Test
    public void creerNouvelleVue(){
        assertDoesNotThrow(() -> new Controleur().creerNouvelleVue());
    }
}
