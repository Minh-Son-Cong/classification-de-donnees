package fr.univlille.sae302.model;

public interface Classifieur {

    /**
     * @param d la donnée dont la catégorie est inconnue
     * @param jeu le jeu de données de référence
     * @return la catégorie choisie pour d
     */
    String classifier(Donnee d, JeuDeDonnees jeu);
}