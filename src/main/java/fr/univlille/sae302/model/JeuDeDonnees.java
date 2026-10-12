package fr.univlille.sae302.model;

import fr.univlille.sae302.view.ObservateurNuagePoints;

import java.util.ArrayList;
import java.util.List;

public class JeuDeDonnees {
    protected List<String> nomsAttributs; //nom des colonnes
    protected List<Donnee> donnes; //
    protected List<Donnee> pointsAjoutes; //tous ceux qui sont ajoutes par l'utilisateur
    List<ObservateurNuagePoints> observateur = new ArrayList<>();

    public JeuDeDonnees(List<String> nomsAttributs, List<Donnee> donnees, List<Donnee> pointsAjoutes){
        this.nomsAttributs = new ArrayList<>();
        this.donnes = new ArrayList<>();
        this.pointsAjoutes = new ArrayList<>();
    }

    public List<String> getNomsAttributs() {
        return nomsAttributs;
    }

    public List<Donnee> getDonnes() {
        return donnes;
    }

    public List<Donnee> getPointsAjoutes() {
        return pointsAjoutes;
    }
    public void add(ObservateurNuagePoints o){ observateur.add(o); }
    public void remove(ObservateurNuagePoints o){ observateur.add(o); }
    public void notifyObservers(){
        for(ObservateurNuagePoints o :observateur){
            o.update();
        }
    }
}
