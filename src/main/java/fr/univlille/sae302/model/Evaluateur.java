package fr.univlille.sae302.model;

import fr.univlille.sae302.model.knn.ClassifieurKnn;
import fr.univlille.sae302.model.knn.Distance;

import java.util.*;

public class Evaluateur {
    private final long graine = 42;
    public double tauxReussite(Classifieur classifieur, JeuDeDonnees apprentissage, List<Donnee> test) {
        if(test.isEmpty()) {
            return 0;
        }
        int corrects = 0;
        for(Donnee d : test) {
            String prediction = classifieur.classifier(d, apprentissage);
            if(d.getCategorie().equals(prediction)) { // si vrai
                corrects++;
            }
        }
        return (double) corrects / test.size(); //calculer le taux de reussite
    }
    public double robutesse(Classifieur classifieur, JeuDeDonnees jeu, int nbParties) {
        List<Donnee> melange = new ArrayList<>(jeu.getDonnees()); //creer une copy de donnees dans jeu
        int total = melange.size();
        if(nbParties < 2 || nbParties > total) {
            throw new IllegalArgumentException("Le nombre de parties doit etre entre 2 et " + total);
        }
        Collections.shuffle(melange, new Random(graine)); //melanger les donnees dans la copy

        double somme = 0;
        for(int p = 0; p < nbParties; p++) {
            List<Donnee> test = new ArrayList<>();
            List<Donnee> listeApprentissage = new ArrayList<>();
            for(int i = 0; i < total; i++) {
                if(i % nbParties == p) {
                    test.add(melange.get(i));
                } else {
                    listeApprentissage.add(melange.get(i));
                }
            }
            JeuDeDonnees apprentissage = new JeuDeDonnees(jeu.getNomsAttributs(), jeu.getTypes(), listeApprentissage);
            somme += tauxReussite(classifieur, apprentissage, test);
            }
        return somme / nbParties;
    }
    public List<Double> robutessePourChaqueK(Distance distance, JeuDeDonnees jeu, int kMax, int nbParties) {
        List<Double> taux = new ArrayList<>();
        for(int k = 1; k <= kMax; k++) {
            taux.add(robutesse(new ClassifieurKnn(k, distance), jeu, nbParties));
        }
        return taux;
    }
    public int meilleurK(List<Double> taux) {
        int meilleur = 1;
        for(int i = 1; i < taux.size(); i++) {
            if(taux.get(i) > taux.get(meilleur - 1)) {
                meilleur = i + 1;
            }
        }
        return meilleur;
    }
}
