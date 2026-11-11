package fr.univlille.sae302.model;

import fr.univlille.sae302.view.ObservateurNuagePoints;

import java.util.ArrayList;
import java.util.List;

public class JeuDeDonnees {
    protected List<String> nomsAttributs = new ArrayList<>(); //nom des colonnes
    protected List<Donnee> donnees = new ArrayList<>(); //
    protected List<Donnee> pointsAjoutes = new ArrayList<>(); //tous ceux qui sont ajoutes par l'utilisateur
    List<ObservateurNuagePoints> observateur = new ArrayList<>();

    public JeuDeDonnees(List<String> nomsAttributs, List<Donnee> donnees){
        this.nomsAttributs = nomsAttributs;
        this.donnees = donnees;
    }

    public List<String> getNomsAttributs() {
        return nomsAttributs;
    }

    public List<Donnee> getDonnees() {
        return donnees;
    }

    public List<String> getCategories() { //list des categories triees
        List<String> categories = new ArrayList<>();
        for(Donnee d : this.donnees) {
            String c = d.getCategorie();
            if(!categories.contains(c)){
                categories.add(c);
            }
        }
        return categories;
    }
    public void ajouterPoint(List<Double> valeurs, Classifieur classifieur) { //ajouter les points dans la liste
        Donnee d = new Donnee(valeurs);
        d.setCategorie(classifieur.classifier(d, this));
        this.pointsAjoutes.add(d);
        notifyObservers();

    }
    public List<Donnee> getPointsAjoutes() {
        return pointsAjoutes;
    }

    public void add(ObservateurNuagePoints o){ observateur.add(o); }

    public void remove(ObservateurNuagePoints o){ observateur.remove(o); }

    public void notifyObservers(){
        for(ObservateurNuagePoints o :observateur){
            o.actualiser();
        }
    }
}
