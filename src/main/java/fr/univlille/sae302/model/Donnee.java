package fr.univlille.sae302.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Une donnée du jeu de données : une ligne du fichier CSV.
 * Elle contient les valeurs numériques de ses attributs
 * et la catégorie (non numérique, dernière colonne du CSV).
 * Pour un point ajouté par l'utilisateur, la catégorie est inconnue (null)
 * jusqu'à ce qu'un classifieur la détermine.
 */
public class Donnee {

    List<String> valeursReelles;
    List<Double> valeursNormalisees; // dans [0,1] (calcul des distances k-NN)
    List<Double> valeursNumerisees;
    private String categorie;

    /**
     * Donnée avec une catégorie connue (chargée depuis le CSV).
     */
    public Donnee(List<String> valeursReelles, List<Double> valeursNumerisees, List<Double> valeursNormalisees, String categorie) {
        if (valeursReelles == null || valeursReelles.isEmpty()) {
            throw new IllegalArgumentException("Une donnée doit avoir au moins une valeur");
        }
        if (valeursNormalisees == null || valeursNormalisees.size() != valeursReelles.size()) {
            throw new IllegalArgumentException("Il faut autant de valeurs normalisées que de valeurs réelles");
        }
        this.valeursReelles = new ArrayList<>(valeursReelles);
        this.valeursNormalisees = new ArrayList<>(valeursNormalisees);
        this.valeursNumerisees = new ArrayList<>(valeursNumerisees);
        this.categorie = categorie;
    }

    public Donnee(List<String> valeursReelles,List<Double> valeursNumerisees , List<Double> valeursNormalisees) {
        this(valeursReelles,valeursNumerisees, valeursNormalisees, null);
    }

    public Donnee(List<String> valeursReelles , List<Double> valeursNormalisees, String categorie) {
        this(valeursReelles, null, valeursNormalisees,categorie);
    }
    public Donnee(List<String> valeursReelles, List<Double> valeursNormalisees){
        this(valeursReelles, null, valeursNormalisees,null);
    }

    public String getValeurReelle(int i) {
        return valeursReelles.get(i);
    }

    /**
     * @return la liste des valeurs (non modifiable)
     */
    public List<String> getValeursReelles() {
        return Collections.unmodifiableList(valeursReelles);
    }

    public double getValeurNormalisee(int i) {
        return valeursNormalisees.get(i);
    }

    public List<Double> getValeursNormalisees() {
        return Collections.unmodifiableList(valeursNormalisees);
    }

    public double getValeursNumerisees(int i) {
        return valeursNumerisees.get(i);
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String c) {
        this.categorie = c;
    }

    @Override
    public String toString() {
        return "Donnee{valeurs=" + valeursReelles + ", categorie=" + categorie + "}";
    }
}