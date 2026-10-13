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

    private final List<Double> valeurs;
    private String categorie;

    /**
     * Donnée avec une catégorie connue (chargée depuis le CSV).
     */
    public Donnee(List<Double> valeurs, String categorie) {
        if (valeurs == null || valeurs.isEmpty()) {
            throw new IllegalArgumentException("Une donnée doit avoir au moins une valeur");
        }
        this.valeurs = new ArrayList<>(valeurs); // copie défensive
        this.categorie = categorie;
    }

    /**
     * Donnée dont la catégorie est inconnue (nouveau point saisi par l'utilisateur).
     */
    public Donnee(List<Double> valeurs) {
        this(valeurs, null);
    }

    /**
     * @param i indice de l'attribut (0 = première colonne)
     * @return la valeur de l'attribut i
     */
    public double getValeur(int i) {
        return valeurs.get(i);
    }

    /**
     * @return la liste des valeurs (non modifiable)
     */
    public List<Double> getValeurs() {
        return valeurs;
    }


    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String c) {
        this.categorie = c;
    }

    @Override
    public String toString() {
        return "Donnee{valeurs=" + valeurs + ", categorie=" + categorie + "}";
    }
}