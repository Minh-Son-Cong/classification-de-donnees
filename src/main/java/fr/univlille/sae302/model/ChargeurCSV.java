package fr.univlille.sae302.model;

import java.io.BufferedReader;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
        if(lignes.isEmpty()) {
            throw new IOException("Fichier vide : " + chemin);
        }
        String sep = lignes.get(0).contains(";") ? ";" : ",";
        // En-tête : tout sauf la dernière colonne = noms d'attributs
        String[] entete = lignes.get(0).split(sep);
        int nbColonnes = entete.length - 1;
        List<String> noms = new ArrayList<>();
        for(int i = 0; i < nbColonnes; i++){noms.add(nettoyer(entete[i]));} //ajouter les noms dans la liste
        List<TypeColonne> types = creerTypes(chemin, nbColonnes);

        List<String[]> brutes = new ArrayList<>();
        for(int j = 1; j < lignes.size(); j++){
            if(lignes.get(j).trim().isEmpty()) continue;
            String[] cols = lignes.get(j).split(sep);
            if (cols.length != nbColonnes + 1) {
                throw new IOException("Ligne invalide (" + cols.length + " colonnes au lieu de "
                        + (nbColonnes + 1) + ") : " + lignes.get(j));
            }
            brutes.add(cols);
        }
        /*for(int j = 1; j < lignes.size(); j++){
            if (lignes.get(j).trim().isEmpty()) continue;
            String[] cols = lignes.get(j).split(sep);
            List<Double> valeurs = new ArrayList<>();
            for (int i = 0; i < cols.length - 1; i++) {
                valeurs.add(Double.parseDouble(nettoyer(cols[i]).replace(',', '.')));
            }
            donnees.add(new Donnee(valeurs, nettoyer(cols[cols.length-1])));
        }*/
        try {
            for(int i = 0; i< nbColonnes; i++) {
                if(types.get(i) instanceof ColonneNumerique){
                    ColonneNumerique cn = (ColonneNumerique) types.get(i);
                    for(String[] cols : brutes) {
                        cn.mettreAJour(Double.parseDouble(nettoyer(cols[i]).replace(',','.')));
                    }
                }
            }
            List<Donnee> donnees = new ArrayList<>();
            for(String[] cols : brutes) {
                List<String> reelles = new ArrayList<>();
                List<Double> numerisees = new ArrayList<>();
                List<Double> normalisees = new ArrayList<>();
                for(int i = 0; i < nbColonnes; i++) {
                    String texte = nettoyer(cols[i]);
                    TypeColonne type = types.get(i);
                    reelles.add(texte);
                    double num = type.numeriser(texte);
                    numerisees.add(num);
                    normalisees.add(type.normaliser(num));
                    //normalisees.add(type.normaliser(type.numeriser(texte)));
                }
                donnees.add(new Donnee(reelles, numerisees, normalisees, nettoyer(cols[nbColonnes])));
            }
            return new JeuDeDonnees(noms, types, donnees);
        }catch (IllegalArgumentException e) {
            throw new IOException("Valeur invalide dans le fichier : " + e.getMessage());
        }
    }
    private Path trouverDescripteur(String chemin) {
        int point = chemin.lastIndexOf('.');
        String base = point >= 0 ? chemin.substring(0, point) : chemin;
        String extension = point >= 0 ? chemin.substring(point) : "";
        Path[] candidats = {
                Paths.get(base + "-desc" + extension),   // iris.csv -> iris-desc.csv
                Paths.get(base + "-desc.txt"),           // iris.csv -> iris-desc.txt
                Paths.get(chemin + "-desc")              // iris.csv -> iris.csv-desc
        };
        for (Path p : candidats) {
            if (Files.exists(p)) {
                return p;
            }
        }
        return null;
    }
    private List<TypeColonne> creerTypes(String chemin, int nbColonnes) throws IOException { //decider types de colonnes selon le fichier desc, sinon numerique par default
        Path desc = trouverDescripteur(chemin); //trouver le fichier
        List<TypeColonne> types;
        if(desc == null) {
            types = new ArrayList<>();
            for(int i = 0; i < nbColonnes; i++){
                types.add(new ColonneNumerique(Double.MAX_VALUE, -Double.MAX_VALUE));
            }
        }else{
            types = lireDescripteur(desc.toString());
        }
        if(types.size() != nbColonnes) {
            throw new IOException("Le descripteur decrit " + types.size() + " colonnes, le  fichier de donnees en a " + nbColonnes);
        }
        return types;
    }
    public List<TypeColonne> lireDescripteur(String descriptions) throws IOException{
        List<TypeColonne> typeColonnes = new ArrayList<>();
        List<String> lignes = Files.readAllLines(Paths.get(descriptions));
        for (String ligne : lignes) {
            if (ligne.trim().isEmpty()) continue;

            // separé sur la premiere virgule seulement
            int indVirgule = ligne.indexOf(",");
            if (indVirgule == -1) {
                throw new IOException("Ligne invalide dans le descripteur : " + ligne);
            }

            String nom = nettoyer(ligne.substring(0, indVirgule));
            String valeur = nettoyer(ligne.substring(indVirgule + 1));

            // si le type est numerique
            if (valeur.startsWith("num")) {
                typeColonnes.add(new ColonneNumerique(Double.MAX_VALUE, -Double.MAX_VALUE)); // parce que Double.MIN_VALUE est la valeur positive minimale
            } else if (valeur.startsWith("ign")) { // le type ignorée
                typeColonnes.add(new ColonneIgnoree());
            } else if (valeur.startsWith("ord")) {
                int debut = valeur.indexOf('(');
                int fin = valeur.lastIndexOf(')');
                if(debut < 0 || fin < debut) {
                    throw new IOException("Type ordinal mal forme pour la colonne " + nom);
                }
                /*String content = valeur.substring(debut, fin);
                if (!content.trim().isEmpty()) {
                    for (String v : content.split(";")) {
                        valeurs.add(nettoyer(v));
                    }
                }*/
                List<String> valeurs = new ArrayList<>();
                for(String v : valeur.substring(debut + 1, fin).split(";")) {
                    if(!v.trim().isEmpty()) {
                        valeurs.add(nettoyer(v));
                    }
                }
                if(valeurs.isEmpty()) {
                    throw new IOException("Type ordinal sans valeur pour la colonne " + nom);
                }
                typeColonnes.add(new ColonneOrdinal(valeurs));
            }else throw new IOException("Type inconnu: " + ligne + "pour colonne "+ nom); //parce que cette class throws IOException
        }
        return typeColonnes;
    }
    private String nettoyer(String s) {
        return s.trim().replace("\"", "");
    }
}
