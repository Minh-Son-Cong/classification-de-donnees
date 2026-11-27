package fr.univlille.sae302.model.knn;

import fr.univlille.sae302.model.Donnee;


public class Voisin implements Comparable<Voisin> {
    private final Donnee donnee;
    private final double distance;

    public Voisin(Donnee donnee, double distance) {
        if (donnee == null) {
            throw new IllegalArgumentException("La donnée du voisin ne peut pas être null");
        }
        if (distance < 0 || Double.isNaN(distance)) {
            throw new IllegalArgumentException("La distance doit être positive ou nulle");
        }
        this.donnee = donnee;
        this.distance = distance;
    }

    public Donnee getDonnee() {
        return donnee;
    }

    public double getDistance() {
        return distance;
    }

    @Override
    public int compareTo(Voisin autre) {
        return Double.compare(this.distance, autre.distance);
    }
}