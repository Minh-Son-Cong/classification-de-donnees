
package fr.univlille.sae302.model.knn;

import fr.univlille.sae302.model.Donnee;

/**
 * Distance de Manhattan : somme des écarts absolus entre les valeurs normalisées
 * de deux données (la catégorie n'est pas prise en compte).
 */
public class DistanceManhattan implements Distance {

    @Override
    public double distance(Donnee a, Donnee b) {
        if (a.getValeursNormalisees().size() != b.getValeursNormalisees().size()) {
            throw new IllegalArgumentException("Les deux données n'ont pas le même nombre d'attributs");
        }
        double somme = 0;
        for (int i = 0; i < a.getValeursNormalisees().size(); i++) {
            somme += Math.abs(a.getValeurNormalisee(i) - b.getValeurNormalisee(i));
        }
        return somme;
    }

    @Override
    public String toString() {
        return "Manhattan";
    }
}
 