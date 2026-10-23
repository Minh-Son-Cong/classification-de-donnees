package fr.univlille.sae302.view;

import java.util.ArrayList;
import java.util.List;

/**
 * Associe a chaque categorie une couleur et une forme pour le nuage de points.
 * Trois formes seulement, obtenues sans dessin SVG :
 * cercle (coins arrondis), carre (coins droits), losange (carre tourne de 45 degres).
 * L'association depend de l'ordre de la liste de categories : deux vues creees
 * a partir du meme JeuDeDonnees donnent donc les memes couleurs et formes.
 */
public class PaletteCategories {
    private static final String[] COULEURS = {
            "#e6194b", "#3cb44b", "#4363d8", "#f58231", "#911eb4",
            "#42d4f4", "#f032e6", "#9a6324", "#800000", "#469990"
    };

    //0 = cercle, 1 = carre, 2 = losange
    private static final int NB_FORMES = 3;
    private static final String COULEUR_INCONNUE = "#808080";

    private final List<String> categories;

    public PaletteCategories(List<String> categories) {
        this.categories = new ArrayList<>(categories);
    }

    public String getCouleur(String categorie) {
        int i = categories.indexOf(categorie);
        if (i < 0) {
            return COULEUR_INCONNUE;
        }
        return COULEURS[i % COULEURS.length];
    }

    private int getForme(String categorie) {
        int i = categories.indexOf(categorie);
        if (i < 0) {
            return 0;
        }
        return i % NB_FORMES;
    }

    /** Le losange est un carre qu'il faut tourner de 45 degres */
    public boolean estLosange(String categorie) {
        return getForme(categorie) == 2;
    }

    /**
     * Style d'un point du nuage.
     * @param ajoute true si le point a ete ajoute par l'utilisateur (contour noir)
     */
    public String getStyle(String categorie, boolean ajoute) {
        String couleur = getCouleur(categorie);
        String fond = couleur;
        String marges = "0";
        if (ajoute) {
            fond = "black, " + couleur;
            marges = "0, 1.5";
        }
        String rayon = "0"; //carre et losange
        if (getForme(categorie) == 0) {
            rayon = "5px"; //cercle
        }
        return "-fx-background-color: " + fond + ";"
                + " -fx-background-insets: " + marges + ";"
                + " -fx-background-radius: " + rayon + ";";
    }

    /** Style du symbole de la legende pour la serie des points ajoutes. */
    public String getStyleLegendeAjoutes() {
        return "-fx-background-color: black, white;"
                + " -fx-background-insets: 0, 1.5;"
                + " -fx-background-radius: 5px;";
    }
}