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
    private ExporteurCSV exporteur = new ExporteurCSV();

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
    public void exporterClassifications(File f) throws IOException {
        verifierJeu();
        exporteur.exporterClassifications(jeu, f.getAbsolutePath());
    }

    public void exporterRobutesse(File f, int nbParties) throws IOException {
        verifierJeu();
        double taux = evaluateur.robutesse(classifieur, jeu, nbParties);
        exporteur.exporterRobustesse(classifieur.getDistance().toString(),
                classifieur.getK(), nbParties, taux, f.getAbsolutePath());
    }

    // retourne le meilleur k pour que la vue puisse l'afficher
    public int exporterMeilleurK(File f, int kMax, int nbParties) throws IOException {
        verifierJeu();
        Distance distance = classifieur.getDistance();
        List<Double> taux = evaluateur.robutessePourChaqueK(distance, jeu, kMax, nbParties);
        int meilleur = evaluateur.meilleurK(taux);
        exporteur.exporterMeilleurK(distance.toString(), taux, meilleur, f.getAbsolutePath());
        return meilleur;
    }

    private void verifierJeu() {
        if (jeu == null) {
            throw new IllegalArgumentException("Aucun fichier charge");
        }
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