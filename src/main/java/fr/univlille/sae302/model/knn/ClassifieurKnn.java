package fr.univlille.sae302.model.knn;

import fr.univlille.sae302.model.Classifieur;
import fr.univlille.sae302.model.Donnee;
import fr.univlille.sae302.model.JeuDeDonnees;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassifieurKnn implements Classifieur {
    private int k = 1;
    private Distance distance = new DistanceEuclidienne();

    public ClassifieurKnn(int k, Distance distance){
        this.k=k;
        this.distance=distance;
    }
    @Override
    public String classifier(Donnee d, JeuDeDonnees jeu) {
        if (d == null || jeu == null) {
            throw new IllegalArgumentException("La donnée et le jeu de données ne doivent pas être null");
        }

        List<Donnee> donnees = jeu.getDonnees();
        if (k > donnees.size()) {
            throw new IllegalArgumentException("k ne peut pas être supérieur au nombre de données");
        }
        if (donnees.isEmpty()) {
            throw new IllegalArgumentException("Le jeu de données est vide");
        }

        List<Voisin> voisins = new ArrayList<>();
        for (Donnee donnee : donnees) {
            if (donnee.getCategorie() != null) {
                voisins.add(new Voisin(donnee, distance.distance(d, donnee)));
            }
        }

        if (k > voisins.size()) {
            throw new IllegalArgumentException("Il n'y a pas assez de données avec une catégorie connue");
        }

        voisins.sort(Comparator.naturalOrder());
        List<Voisin> plusProches = voisins.subList(0, k);

        Map<String, Integer> votes = new HashMap<>();
        for (Voisin voisin : plusProches) {
            String categorie = voisin.getDonnee().getCategorie();
            votes.put(categorie, votes.getOrDefault(categorie, 0) + 1);
        }

        int maxVotes = 0;
        for (int nombre : votes.values()) {
            maxVotes = Math.max(maxVotes, nombre);
        }

        for (Voisin voisin : plusProches) {
            String categorie = voisin.getDonnee().getCategorie();
            if (votes.get(categorie) == maxVotes) {
                return categorie;
            }
        }

        throw new IllegalStateException("Aucune catégorie n'a pu être déterminée");
    }

    public void setK(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("k doit être supérieur à 0");
        }
        this.k = k;
    }

    public int getK() {
        return k;
    }

    public void setDistance(Distance distance) {
        if (distance == null) {
            throw new IllegalArgumentException("La distance ne peut pas être null");
        }
        this.distance = distance;
    }

    public Distance getDistance() {
        return distance;
    }
}
