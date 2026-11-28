package fr.univlille.sae302.model.knn;

import fr.univlille.sae302.model.Donnee;

/**
 * Distance euclidienne : racine de la somme des carrés des écarts entre les valeurs
 * normalisées de deux données (la catégorie n'est pas prise en compte).
 */
public class DistanceEuclidienne implements Distance{

    @Override
    public double distance(Donnee a, Donnee b) {
        if (a.getValeursNormalisees().size() != b.getValeursNormalisees().size()) {
            throw new IllegalArgumentException("Les deux données n'ont pas le même nombre d'attributs");
        }
        double somme = 0;
        for (int i = 0; i < a.getValeursNormalisees().size(); i++) {
            double ecart = a.getValeurNormalisee(i) - b.getValeurNormalisee(i);
            somme += ecart * ecart;
        }
        return Math.sqrt(somme);
    }

    @Override
    public String toString() {
        return "Euclidienne";
    }
}