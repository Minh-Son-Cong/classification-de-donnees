package fr.univlille.sae302.model;

import java.nio.file.Files;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExporteurCSV {
    public void exporterClassifications(JeuDeDonnees jeu, String chemin) throws IOException {
        List<String> lignes = new ArrayList<>();
        lignes.add(String.join(",", jeu.getNomsAttributs()) + ",categorie");
        for(Donnee d : jeu.getPointsAjoutes()) {
            lignes.add(String.join(",", d.getValeursReelles()) + "," + d.getCategorie());
        }
        Files.write(Paths.get(chemin), lignes);
    }
    public void exporterRobustesse(String distance, int k, int nbParties,
                                   double taux, String chemin) throws IOException {
        Path p = Paths.get(chemin);
        List<String> lignes = new ArrayList<>();
        if (!Files.exists(p)) {
            lignes.add("distance,k,nbParties,robustesse");
        }
        lignes.add(distance + "," + k + "," + nbParties + "," + formater(taux));
        Files.write(p, lignes, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    // Tableau k -> robustesse pour une distance donnee, et le meilleur k a la fin
    public void exporterMeilleurK(String distance, List<Double> taux,
                                  int meilleurK, String chemin) throws IOException {
        List<String> lignes = new ArrayList<>();
        lignes.add("distance,k,robustesse");
        for (int i = 0; i < taux.size(); i++) {
            lignes.add(distance + "," + (i + 1) + "," + formater(taux.get(i)));
        }
        lignes.add("meilleur k : " + meilleurK);
        Files.write(Paths.get(chemin), lignes);
    }

    // Locale.US : toujours un point decimal, pour ne pas casser le CSV
    private String formater(double taux) {
        return String.format(Locale.US, "%.4f", taux);
    }
}
