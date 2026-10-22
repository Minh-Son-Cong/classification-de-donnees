package fr.univlille.sae302.view;

import fr.univlille.sae302.model.Donnee;
import fr.univlille.sae302.model.JeuDeDonnees;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javafx.event.EventHandler;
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

    public VueNuage(JeuDeDonnees modele){

        //Button idontknow = new Button("...");
        //Button charger = selecteurFichier(modele);
        this.jeu = modele;
        this.jeu.add(this);
        this.abscisses = new NumberAxis();
        this.ordonnees = new NumberAxis();
        this.abscisses.setForceZeroInRange(false);
        this.ordonnees.setForceZeroInRange(false);
        this.nuage = new ScatterChart<>(abscisses, ordonnees);



        VBox vb = new VBox(creerSelecteurAxes() ,nuage);
        this.setScene(new Scene(vb));
        this.setTitle("Resultats de la classification");
        this.show();
    }

    public void setAxes(int x, int y) {
        this.axeX = x;
        this.axeY = y;
        remplirSeries();
    }
    private void majNomAxes(){
        abscisses.setLabel(jeu.getNomsAttributs().get(axeX));
        ordonnees.setLabel(jeu.getNomsAttributs().get(axeY));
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
    private HBox creerSelecteurAxes() {
        final ComboBox<String> choixX = new ComboBox<>();
        final ComboBox<String> choixY = new ComboBox<>();
        choixX.getItems().addAll(jeu.getNomsAttributs());
        choixY.getItems().addAll(jeu.getNomsAttributs());
        choixX.getSelectionModel().select(axeX);
        choixY.getSelectionModel().select(axeY);

        EventHandler<ActionEvent> gestionnaire = new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                int x = choixX.getSelectionModel().getSelectedIndex();
                int y = choixY.getSelectionModel().getSelectedIndex();
                setAxes(x, y);
            }
        };
        choixX.setOnAction(gestionnaire);
        choixY.setOnAction(gestionnaire);

        return new HBox(10, choixX, choixY);

    }
    /*public Button selecteurFichier(JeuDeDonnees modele){
        Button charger = new Button("Charger");
        charger.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setInitialDirectory(new File("home/"));
            fileChooser.setTitle("Charger fichier ...");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));
            File selectedFile = fileChooser.showOpenDialog(this);
        });
        return charger;
    }*/

    @Override
    public void actualiser() {
        remplirSeries();
    }
}
