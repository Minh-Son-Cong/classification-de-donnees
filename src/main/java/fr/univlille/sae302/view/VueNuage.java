package fr.univlille.sae302.view;

import fr.univlille.sae302.model.Donnee;
import fr.univlille.sae302.model.JeuDeDonnees;
import javafx.scene.Scene;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class VueNuage extends Stage implements ObservateurNuagePoints{
    protected ScatterChart<Number, Number> nuage;
    protected XYChart.Series<Number, Number> serie;
    protected JeuDeDonnees jeu;
    //Pour choisir les axes
    protected NumberAxis abscisses;
    protected NumberAxis ordonnees;
    //Indiquer quelles colonnes sont utilisees
    protected int axeX = 0;
    protected int axeY = 1;
    private final ComboBox<String> choixX = new ComboBox<>();
    private final ComboBox<String> choixY = new ComboBox<>();

    public VueNuage(JeuDeDonnees modele){

        Button visualiser = new Button("...");
        Button charger = selecteurFichier(modele);
        this.jeu = modele;
        this.jeu.add(this);
        this.abscisses = new NumberAxis();
        this.ordonnees = new NumberAxis();
        this.abscisses.setForceZeroInRange(false);
        this.ordonnees.setForceZeroInRange(false);
        this.nuage = new ScatterChart<>(abscisses, ordonnees);
        this.afficherDonnee(); // je ne suis pas sûr de placement, mais il faut l'appeller comme ça on affiche quelque chose au depart



        VBox vb = new VBox(charger, nuage);
        Scene sc = new Scene(vb);
        this.setTitle("Resultats de la classification");
        this.setScene(sc);
        this.show();
    }

    public void setAxes(int x, int y) {
        this.axeX = x;
        this.axeY = y;
        remplirSeries();
        afficherDonnee();
    }

    private XYChart.Series<Number, Number> creerSerie(String nom) {
        XYChart.Series<Number, Number> serie = new XYChart.Series<>();
        serie.setName(nom);
        return serie;
    }
    private XYChart.Data<Number, Number> creerPoint(Donnee d){
        XYChart.Data<Number, Number> chartPoint = new XYChart.Data<>(d.getValeur(axeX), d.getValeur(axeY));
        chartPoint.setExtraValue(d); //affecter les donnees sur chaque point pour pouvoir cliquer dessus
        return chartPoint;
    }

    private void remplirSeries() {
        //Point ajouté pour l'exemple
        nuage.getData().clear();
        for(String categorie : jeu.getCategories()) {
            XYChart.Series<Number, Number> serie = creerSerie(categorie);
            for(Donnee d : jeu.getDonnees()) {
                if(d.getCategorie().equals(categorie)) {
                    serie.getData().add(creerPoint(d));
                }
            }
            nuage.getData().add(serie);
        }
        XYChart.Series<Number, Number> ajoutes = creerSerie("Points ajoutes");
        for(Donnee d : jeu.getPointsAjoutes()) {
            ajoutes.getData().add(creerPoint(d));
        }
        nuage.getData().add(ajoutes);
    }
    public void afficherDonnee() {
        if (jeu == null) return;
        abscisses.setLabel(jeu.getNomsAttributs().get(axeX));
        ordonnees.setLabel(jeu.getNomsAttributs().get(axeY));
        remplirSeries();
    }
    public Button selecteurFichier(JeuDeDonnees modele){
        Button charger = new Button("Charger");
        charger.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setInitialDirectory(new File("home/"));
            fileChooser.setTitle("Charger fichier ...");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));
            File selectedFile = fileChooser.showOpenDialog(this);
        });
        return charger;
    }

    @Override
    public void update() {
        remplirSeries();
        afficherDonnee();
    }
}
