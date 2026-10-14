package fr.univlille.sae302.view;

import fr.univlille.sae302.model.JeuDeDonnees;
import javafx.scene.Scene;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class VueNuage extends Stage {
    protected ScatterChart<Number, Number> nuage;
    protected XYChart.Series<Number, Number> serie;
    protected JeuDeDonnees jeu;
    protected

    public VueNuage(JeuDeDonnees modele){
        Button idontknow = new Button("...");
        Button charger = selecteurFichier(modele);


        VBox vb = new VBox(charger);
        Scene sc = new Scene(vb);
        this.setTitle("Resultats de la classification");
        this.show();
    }
    protected ScatterChart<?, ?> creerNuage(JeuDeDonnees modele){
        NumberAxis xaxis = new NumberAxis("...",1, 10, 1);
        NumberAxis yaxis = new NumberAxis("...",0, 8, 1);
        nuage = new ScatterChart<>(xaxis, yaxis);
        this.serie = creerSerie("score");
        this.remplirSerie(modele);
        nuage.getData().add(serie);
        return nuage;
    }
    private void remplirSeries(JeuDeDonnees modele) {
        //Point ajouté pour l'exemple
        serie.getData().clear();
        XYChart.Data<Number,Number> chartPoint;
        serie.getData().add(chartPoint);
        for  (int i = 0; i < modele.getFaces().length; i++) {
            XYChart.Data<Number,Number> chartPoint1 = new XYChart.Data<>(i+1, modele.getFaces()[i]);
            serie.getData().add(chartPoint1);
        }
    }
    public void afficherDonnee() {
        if (jeu == null) return;
        abscisses.setLabel(jeu.getNomsAttributs().get(axeX));
        ordonnees.setLabel(jeu.getNomsAttributs().get(axeY));
        remplirSeries(jeu);
    }
    protected void remplirSerie(JeuDeDonnees modele){
        serie.getData().clear();
        for  (int i = 0; i < modele.getFaces().length; i++) {
            XYChart.Data<Number,Number> chartPoint1 = new XYChart.Data<>(i+1, modele.getFaces()[i]);
            serie.getData().add(chartPoint1);
        }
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
}
