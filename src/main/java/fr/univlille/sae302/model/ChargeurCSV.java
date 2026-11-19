package fr.univlille.sae302.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
/**
 * Lit un CSV : en-tête, puis une ligne par donnée ; la dernière colonne est la catégorie.
 * Descripteur facultatif : "nom-desc.csv" à côté de "nom.csv", une ligne avec un type
 * par attribut : numerique | ordinale:a|b|c | ignoree (séparés par ';' ou ',').
 */
public class ChargeurCSV {
    public JeuDeDonnees charger(String chemin) throws IOException{
        List<String> lignes = Files.readAllLines(Paths.get(chemin));
        String sep = lignes.get(0).contains(";") ? ";" : ",";
        // En-tête : tout sauf la dernière colonne = noms d'attributs
        String[] entete = lignes.get(0).split(sep);
        List<String> noms = new ArrayList<>();
        for(int i = 0; i < entete.length -1; i++){noms.add(nettoyer(entete[i]));} //ajouter les noms dans la liste
        List<Donnee> donnees = new ArrayList<>();
        for(int j = 1; j < lignes.size(); j++){
            if (lignes.get(j).trim().isEmpty()) continue;
            String[] cols = lignes.get(j).split(sep);
            List<Double> valeurs = new ArrayList<>();
            for (int i = 0; i < cols.length - 1; i++) {
                valeurs.add(Double.parseDouble(nettoyer(cols[i]).replace(',', '.')));
            }
            donnees.add(new Donnee(valeurs, nettoyer(cols[cols.length-1])));
        }

        return new JeuDeDonnees(noms, donnees);
    }
    public List<TypeColonne> lireDescripteur(String descriptions) throws IOException{
        List<TypeColonne> typeColonnes = new ArrayList<>();
        List<String> lignes = Files.readAllLines(Paths.get(descriptions));
        for (String ligne : lignes) {
            if (ligne == null || ligne.trim().isEmpty()) continue;

            // separé sur la premiere virgule seulement
            int indVirgule = ligne.indexOf(",");
            if (indVirgule == -1) continue;
            String nom = nettoyer(ligne.substring(0, indVirgule));
            String valeur = nettoyer(ligne.substring(indVirgule + 1));

            // si le type est numerique
            if (valeur.startsWith("num")) {
                typeColonnes.add(new ColonneNumerique(Double.MAX_VALUE, Double.MIN_VALUE));


            } else if (valeur.startsWith("ign")) { // le type ignorée
                typeColonnes.add(new ColonneIgnoree());
            } else if (valeur.startsWith("ord")) {
                int debut = valeur.indexOf("(") +1;
                int fin = valeur.lastIndexOf(")");
                String content = valeur.substring(debut, fin);
                List<String> valeurs = new ArrayList<>();
                if (!content.trim().isEmpty()) {
                    for (String v : content.split(";")) {
                        valeurs.add(nettoyer(v));
                    }
                }
                typeColonnes.add(new ColonneOrdinal(valeurs));
            }else throw new IllegalArgumentException("Type inconnu: " + ligne + "pour colonne "+ nom);
        }
        return typeColonnes;
    }
    private String nettoyer(String s) {
        return s.trim().replace("\"", "");
    }
}
