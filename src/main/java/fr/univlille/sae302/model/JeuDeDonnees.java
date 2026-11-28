package fr.univlille.sae302.model;

import fr.univlille.sae302.view.ObservateurNuagePoints;

import java.io.DataOutput;
import java.util.ArrayList;
import java.util.List;

public class JeuDeDonnees {
    protected List<String> nomsAttributs = new ArrayList<>(); //nom des colonnes
    protected List<Donnee> donnees = new ArrayList<>(); //
    protected List<Donnee> pointsAjoutes = new ArrayList<>(); //tous ceux qui sont ajoutes par l'utilisateur
    List<ObservateurNuagePoints> observateur = new ArrayList<>();
    protected List<TypeColonne> types;

    public JeuDeDonnees(List<String> nomsAttributs, List<TypeColonne> types, List<Donnee> donnees){
        this(nomsAttributs, donnees);
        this.types = types;
    }
    public JeuDeDonnees(List<String> nomsAttributs, List<Donnee> donnees){
        this.nomsAttributs = nomsAttributs;
        this.donnees = donnees;
    }
    public List<String> getNomsAttributs() {
        return nomsAttributs;
    }

    public List<TypeColonne> getTypes() {
        return types;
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
    public void ajouterPoint(List<String> valeursReelles, Classifieur classifieur) { //ajouter les points dans la liste
        Donnee d = creerDonnee(valeursReelles);
        d.setCategorie(classifieur.classifier(d, this));
        this.pointsAjoutes.add(d);
        notifyObservers();
    }
    public Donnee creerDonnee(List<String> valeursReelles) { //transformer les valeurs saisies en Donnees normalisees et numerisees
        if(valeursReelles.size() != nomsAttributs.size()) { //exemple de valeurReelles : [170, oui, Alice] =>  valeur original
            throw new IllegalArgumentException("Il faut " + nomsAttributs.size() + " valeurs");
        }
        List<Double> normalisees = new ArrayList<>();
        List<Double> numerisees = new ArrayList<>();
        for(int i = 0; i < valeursReelles.size(); i++) {
            TypeColonne type = types.get(i); // => type de la colonne i
            String texte = valeursReelles.get(i).trim();
            if(!type.accepte(texte)){
                throw new IllegalArgumentException("Valeur invalide pour " + nomsAttributs.get(i) + " : " + texte);
            }
            //normalisees.add(type.normaliser(type.numeriser(texte))); //numeriser et normaliser apres
            double num = type.numeriser(texte);
            numerisees.add(num);
            normalisees.add(type.normaliser(num));
        }
        return new Donnee(valeursReelles, numerisees, normalisees);
    }
    public List<Donnee> getPointsAjoutes() {
        return pointsAjoutes;
    }

    public void add(ObservateurNuagePoints o){ observateur.add(o); }

    public void remove(ObservateurNuagePoints o){ observateur.remove(o); }

    public void notifyObservers(){
        for(ObservateurNuagePoints o :observateur){
            o.update();
        }
    }
}
