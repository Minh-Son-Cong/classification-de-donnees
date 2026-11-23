package fr.univlille.sae302.model.knn;

import fr.univlille.sae302.model.Donnee;

public interface Distance {
    public double distance(Donnee a ,Donnee b);

}
