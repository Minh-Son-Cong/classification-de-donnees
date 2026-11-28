package fr.univlille.sae302.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChargeurCSVTest {

    private final ChargeurCSV chargeur = new ChargeurCSV();

    @TempDir
    Path dossier;

    private Path ecrire(String nom, String contenu) throws IOException {
        return Files.writeString(dossier.resolve(nom), contenu);
    }

    // ---------- charger ----------

    @Test
    void chargerFichierSimple() throws IOException {
        Path f = ecrire("data.csv", "a,b,classe\n0,0,X\n10,20,Y\n");
        JeuDeDonnees jeu = chargeur.charger(f.toString());
        assertEquals(List.of("a", "b"), jeu.getNomsAttributs());
        assertEquals(2, jeu.getDonnees().size());
        assertEquals("X", jeu.getDonnees().get(0).getCategorie());
        assertEquals("Y", jeu.getDonnees().get(1).getCategorie());
    }

    @Test
    void chargerNormaliseEntreZeroEtUn() throws IOException {
        Path f = ecrire("data.csv", "a,b,classe\n0,0,X\n5,10,Y\n10,20,Y\n");
        JeuDeDonnees jeu = chargeur.charger(f.toString());
        Donnee milieu = jeu.getDonnees().get(1);
        assertEquals(0.5, milieu.getValeurNormalisee(0), 1e-9);
        assertEquals(0.5, milieu.getValeurNormalisee(1), 1e-9);
        assertEquals(2, milieu.getValeursNormalisees().size());
    }

    @Test
    void chargerSeparateurPointVirguleEtDecimalVirgule() throws IOException {
        Path f = ecrire("data.csv", "a;b;classe\n1,5;2;X\n2,5;4;Y\n");
        JeuDeDonnees jeu = chargeur.charger(f.toString());
        assertEquals(1.5, jeu.getDonnees().get(0).getValeursNumerisees(0), 1e-9);
    }

    @Test
    void chargerIgnoreLesLignesVidesEtLesGuillemets() throws IOException {
        Path f = ecrire("data.csv", "\"a\",\"b\",\"classe\"\n1,2,\"X\"\n\n3,4,Y\n");
        JeuDeDonnees jeu = chargeur.charger(f.toString());
        assertEquals(List.of("a", "b"), jeu.getNomsAttributs());
        assertEquals(2, jeu.getDonnees().size());
        assertEquals("X", jeu.getDonnees().get(0).getCategorie());
    }

    @Test
    void chargerFichierVide() throws IOException {
        Path f = ecrire("vide.csv", "");
        assertThrows(IOException.class, () -> chargeur.charger(f.toString()));
    }

    @Test
    void chargerFichierInexistant() {
        assertThrows(IOException.class, () -> chargeur.charger(dossier.resolve("nope.csv").toString()));
    }

    @Test
    void chargerLigneAvecMauvaisNombreDeColonnes() throws IOException {
        Path f = ecrire("data.csv", "a,b,classe\n1,2\n");
        assertThrows(IOException.class, () -> chargeur.charger(f.toString()));
    }

    @Test
    void chargerValeurNonNumerique() throws IOException {
        Path f = ecrire("data.csv", "a,classe\nabc,X\n");
        assertThrows(IOException.class, () -> chargeur.charger(f.toString()));
    }

    // ---------- descripteur ----------

    @Test
    void chargerAvecDescripteurAutomatique() throws IOException {
        ecrire("data-desc.csv", "a,numerique\nb,ordinale(petit;moyen;grand)\n");
        Path f = ecrire("data.csv", "a,b,classe\n1,petit,X\n3,grand,Y\n");
        JeuDeDonnees jeu = chargeur.charger(f.toString());
        assertInstanceOf(ColonneNumerique.class, jeu.getTypes().get(0));
        assertInstanceOf(ColonneOrdinal.class, jeu.getTypes().get(1));
        assertEquals(0.0, jeu.getDonnees().get(0).getValeurNormalisee(1), 1e-9);
        assertEquals(1.0, jeu.getDonnees().get(1).getValeurNormalisee(1), 1e-9);
    }

    @Test
    void descripteurAvecMauvaisNombreDeColonnes() throws IOException {
        ecrire("data-desc.csv", "a,numerique\n");
        Path f = ecrire("data.csv", "a,b,classe\n1,2,X\n");
        assertThrows(IOException.class, () -> chargeur.charger(f.toString()));
    }

    @Test
    void lireDescripteurTousLesTypes() throws IOException {
        Path d = ecrire("d.csv", "a,numerique\nb,ordinale(petit;moyen;grand)\nc,ignoree\n");
        List<TypeColonne> types = chargeur.lireDescripteur(d.toString());
        assertEquals(3, types.size());
        assertInstanceOf(ColonneNumerique.class, types.get(0));
        assertInstanceOf(ColonneOrdinal.class, types.get(1));
        assertEquals(List.of("petit", "moyen", "grand"), types.get(1).getValeursPossibles());
        assertInstanceOf(ColonneIgnoree.class, types.get(2));
    }

    @Test
    void lireDescripteurTypeInconnu() throws IOException {
        Path d = ecrire("d.csv", "a,bizarre\n");
        assertThrows(IOException.class, () -> chargeur.lireDescripteur(d.toString()));
    }

    @Test
    void lireDescripteurLigneSansVirgule() throws IOException {
        Path d = ecrire("d.csv", "numerique\n");
        assertThrows(IOException.class, () -> chargeur.lireDescripteur(d.toString()));
    }

    @Test
    void lireDescripteurOrdinalMalForme() throws IOException {
        Path d1 = ecrire("d1.csv", "a,ordinale petit;grand\n");
        assertThrows(IOException.class, () -> chargeur.lireDescripteur(d1.toString()));
        Path d2 = ecrire("d2.csv", "a,ordinale()\n");
        assertThrows(IOException.class, () -> chargeur.lireDescripteur(d2.toString()));
    }
}