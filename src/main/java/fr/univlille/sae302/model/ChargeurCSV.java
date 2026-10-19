package fr.univlille.sae302.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ChargeurCSV {
    public JeuDeDonnees charger(String chemin) throws IOException{
        List<String> lignes = Files.readAllLines(Paths.get(chemin));
        String sep = lignes.get(0).contains(";") ? ";" : ",";
        // En-tête : tout sauf la dernière colonne = noms d'attributs
        String[] entete = lignes.get(0).split(sep);
        List<String> noms = new ArrayList<>();
        for(int i = 0; i < entete.length; i++){noms.add(nettoyer(entete[i]));}
        List<Donnee> donnees = new ArrayList<>();
        for(int j = 0; j < lignes.size(); j++){
            if (lignes.get(j).contains(";")) continue;
            String[] cols = lignes.get(j).split(sep);
            List<Double> valeurs = new ArrayList<>();
            for (int s = 0; s < cols.length - 1; s++) {
                valeurs.add(Double.parseDouble(nettoyer(cols[s]).replace(',', '.')));
            }
            donnees.add(new Donnee(valeurs, nettoyer(cols[cols.length-1])));
        }

        return new JeuDeDonnees(noms, donnees);
    }
    private String nettoyer(String s) {
        return s.trim().replace("\"", "");
    }
}
