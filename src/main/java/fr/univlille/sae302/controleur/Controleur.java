package fr.univlille.sae302.controleur;

import fr.univlille.sae302.model.*;
import fr.univlille.sae302.model.knn.ClassifieurKnn;
import fr.univlille.sae302.model.knn.Distance;
import fr.univlille.sae302.model.knn.DistanceManhattan;
import fr.univlille.sae302.view.VueNuage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Controleur {
    private JeuDeDonnees jeu;
    private ClassifieurKnn classifieur = new ClassifieurKnn(3, new DistanceManhattan());
    private ChargeurCSV chargeur = new ChargeurCSV();
    private List<VueNuage> vues = new ArrayList<>();
    private Evaluateur evaluateur = new Evaluateur();

    public void chargerFichier(File f) throws IOException {
        JeuDeDonnees nouveau = chargeur.charger(f.getAbsolutePath()); //getAbsolutePath() retourne un chemin en String
        VueNuage nouvelleVue;
        try {
            nouvelleVue = new VueNuage(nouveau);
        }catch(IllegalArgumentException e) {
            throw new IOException((e.getMessage()));
        }
        for(VueNuage v : vues) {
            v.close(); //fermer les vues des jeux anciens
        }
        vues.clear();
        this.jeu = nouveau;
        vues.add(nouvelleVue);
    }
    public void creerNouvelleVue() {
        if(jeu == null) return;
        vues.add(new VueNuage(jeu));
    }
    public void ajouterPoint(List<String> valeurs) { //Creer les donnees, classier par Classifieur
        if(jeu == null) return;
        jeu.ajouterPoint(valeurs, classifieur);
    }
    public void setK(int k){
        classifieur.setK(k);
    }
    public void setDistance(Distance distance) {
        classifieur.setDistance(distance);
    }
    public double evaluer(int nbParties) {
        if(jeu == null) {
            throw new IllegalArgumentException("Aucun fichier charge");
        }
        return evaluateur.robutesse(classifieur, jeu, nbParties);
    }
    public List<String> getNomsAttributs(){
        if(jeu == null){
            return new ArrayList<>();
        }
        return jeu.getNomsAttributs();
    }
    public List<TypeColonne> getTypes() {
        if(jeu == null) return new ArrayList<>();
        return jeu.getTypes();
    }
    public void choisirAxes(VueNuage v, int x , int y){
        //la vue est deja dans la liste (ajoutee par creerNouvelleVue) : on ne la rajoute pas
        v.setAxes(x,y);
    }

}