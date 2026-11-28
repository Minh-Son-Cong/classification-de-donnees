package fr.univlille.sae302.controleur;

import fr.univlille.sae302.model.knn.DistanceManhattan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste uniquement ce qui ne dépend pas de JavaFX : chargerFichier (cas nominal),
 * creerNouvelleVue et choisirAxes créent/utilisent une VueNuage et nécessitent
 * le toolkit JavaFX (à tester à part avec TestFX).
 */
class ControleurTest {

    @TempDir
    Path dossier;

    private final Controleur c = new Controleur();

    @Test
    void sansFichierLesListesSontVides() {
        assertTrue(c.getNomsAttributs().isEmpty());
        assertTrue(c.getTypes().isEmpty());
    }

    @Test
    void ajouterPointSansFichierNeFaitRien() {
        assertDoesNotThrow(() -> c.ajouterPoint(List.of("1", "2")));
    }

    @Test
    void creerNouvelleVueSansFichierNeFaitRien() {
        assertDoesNotThrow(c::creerNouvelleVue);
    }

    @Test
    void evaluerSansFichier() {
        assertThrows(IllegalArgumentException.class, () -> c.evaluer(5));
    }

    @Test
    void exportsSansFichier() {
        File f = dossier.resolve("out.csv").toFile();
        assertThrows(IllegalArgumentException.class, () -> c.exporterClassifications(f));
        assertThrows(IllegalArgumentException.class, () -> c.exporterRobutesse(f, 5));
        assertThrows(IllegalArgumentException.class, () -> c.exporterMeilleurK(f, 3, 5));
    }

    @Test
    void chargerFichierInexistant() {
        assertThrows(IOException.class, () -> c.chargerFichier(dossier.resolve("nope.csv").toFile()));
    }

    @Test
    void setKInvalide() {
        assertThrows(IllegalArgumentException.class, () -> c.setK(0));
        assertDoesNotThrow(() -> c.setK(5));
    }

    @Test
    void setDistance() {
        assertDoesNotThrow(() -> c.setDistance(new DistanceManhattan()));
        assertThrows(IllegalArgumentException.class, () -> c.setDistance(null));
    }
}