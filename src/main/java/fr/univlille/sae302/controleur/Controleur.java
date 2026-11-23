package fr.univlille.sae302.controleur;

import fr.univlille.sae302.model.*;
import fr.univlille.sae302.model.knn.ClassifieurKnn;
import fr.univlille.sae302.model.knn.Distance;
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
            if(nouveau.getNomsAttributs().size() < 2) {
                //un nuage de points a besoin d'au moins 2 colonnes (axe X et axe Y)
                System.out.println("Fichier refuse : il faut au moins 2 colonnes (verifier le separateur du CSV)");
                return;
            }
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
    public void ajouterPoint(List<String> valeurs) { //Creer les donnees, classier par Classifieur
        if(jeu == null) return;
        jeu.ajouterPoint(valeurs, classifieur);
    }
    public void setK(double k){
        if (classifieur instanceof ClassifieurKnn knn)  knn.setK(k);
    }
    public void setDistance(Distance distance) {
        if (classifieur instanceof ClassifieurKnn knn) knn.setDistance(distance);
    }
    public List<String> getNomsAttributs(){
        if(jeu == null){
            return new ArrayList<>();
        }
        return jeu.getNomsAttributs();
    }
    public void choisirAxes(VueNuage v, int x , int y){
        //la vue est deja dans la liste (ajoutee par creerNouvelleVue) : on ne la rajoute pas
        v.setAxes(x,y);
    }
}