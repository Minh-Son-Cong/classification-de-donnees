package fr.univlille.sae302.controleur;

import fr.univlille.sae302.model.*;
import fr.univlille.sae302.view.VueNuage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Controleur {
    private JeuDeDonnees jeu;
    private Classifieur classifieur;
    private ChargeurCSV chargeur;
    private List<VueNuage> vues;

    public Controleur() {
        this.classifieur = new ClassifieurAleatoire();
        this.chargeur = new ChargeurCSV();
        this.vues = new ArrayList<>();
    }
    public void chargerFichier(File f) {
        try {
            JeuDeDonnees nouveau = chargeur.charger(f.getAbsolutePath()); //getAbsolutePath() retourne un chemin en String
            for(VueNuage v : vues) {
                v.close(); //fermer les vues des jeux anciens
            }
            vues.clear();
            this.jeu = nouveau;
            creerNouvelleVue();
        }catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
    public void creerNouvelleVue() {
        if(jeu == null) return;
        vues.add(new VueNuage(jeu));
    }
    public void ajouterPoint(List<Double> valeurs) { //Creer les donnees, classier par Classifieur
        if(jeu == null) return;
        Donnee d = new Donnee(valeurs);
        d.setCategorie(classifieur.classifier(d, jeu));
        jeu.ajouterPoint(d);
    }
    public List<String> getNomsAttributs(){
        if(jeu == null){
            return new ArrayList<>();
        }
        return jeu.getNomsAttributs();
    }
    public void choisirAxes(VueNuage v, int x , int y){
        this.vues.add(v);
        v.setAxes(x,y);

    }
}
