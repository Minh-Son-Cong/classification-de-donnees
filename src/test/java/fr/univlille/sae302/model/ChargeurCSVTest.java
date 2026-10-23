package fr.univlille.sae302.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ChargeurCSVTest {
    @TempDir
    Path dossier;

    private String ecrire(String contenu) throws IOException {
        Path f = dossier.resolve("test.csv");
        Files.writeString(f, contenu);
        return f.toString();
    }

    @Test
    void bonNombreDeLignesEtDeColonnes() throws IOException {
        String chemin = ecrire("x,y,cat\n1,2,a\n3,4,b\n5,6,a\n");
        JeuDeDonnees jeu = new ChargeurCSV().charger(chemin);

        assertEquals(3, jeu.getDonnees().size());
        assertEquals(2, jeu.getDonnees().get(0).getValeurs().size());
    }

    @Test
    void nomsAttributsNeContiennentPasLaCategorie() throws IOException {
        String chemin = ecrire("x,y,cat\n1,2,a\n");
        JeuDeDonnees jeu = new ChargeurCSV().charger(chemin);

        assertEquals(2, jeu.getNomsAttributs().size());
        assertFalse(jeu.getNomsAttributs().contains("cat"));
    }

    @Test
    void separateurVirgule() throws IOException {
        JeuDeDonnees jeu = new ChargeurCSV().charger(ecrire("x,y,cat\n1,2,a\n"));
        assertEquals(1.0, jeu.getDonnees().get(0).getValeur(0));
        assertEquals("a", jeu.getDonnees().get(0).getCategorie());
    }

    @Test
    void separateurPointVirgule() throws IOException {
        JeuDeDonnees jeu = new ChargeurCSV().charger(ecrire("x;y;cat\n1;2;a\n"));
        assertEquals(2.0, jeu.getDonnees().get(0).getValeur(1));
        assertEquals("a", jeu.getDonnees().get(0).getCategorie());
    }

    @Test
    void lignesVidesIgnorees() throws IOException {
        String chemin = ecrire("x,y,cat\n1,2,a\n\n   \n3,4,b\n");
        JeuDeDonnees jeu = new ChargeurCSV().charger(chemin);

        assertEquals(2, jeu.getDonnees().size());
    }

    @Test
    void nombresAVirguleDecimaleBienLus() throws IOException {
        // séparateur ';' pour que la virgule serve de décimale
        String chemin = ecrire("x;y;cat\n5,1;3,2;a\n");
        JeuDeDonnees jeu = new ChargeurCSV().charger(chemin);

        assertEquals(5.1, jeu.getDonnees().get(0).getValeur(0), 1e-9);
        assertEquals(3.2, jeu.getDonnees().get(0).getValeur(1), 1e-9);
    }

    @Test
    void fichierInexistantLeveIOException() {
        String chemin = dossier.resolve("nexiste_pas.csv").toString();
        assertThrows(IOException.class, () -> new ChargeurCSV().charger(chemin));
    }
}
