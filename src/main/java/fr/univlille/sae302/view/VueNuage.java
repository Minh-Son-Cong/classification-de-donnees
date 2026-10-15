package fr.univlille.sae302.view;

import fr.univlille.sae302.controleur.Controleur;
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
    private final Controleur controleur;
    protected ScatterChart<Number, Number> nuage;
    protected XYChart.Series<Number, Number> serie;
    protected JeuDeDonnees jeu;
    //Pour choisir les axes
    protected NumberAxis abscisses;
    protected NumberAxis ordonnees;
    //Indiquer quelles colonnes sont utilisees
    protected int axeX = 0;
    protected int axeY = 1;
    // permettre utilisateur de selectionner les axes
    private final ComboBox<String> choixX = new ComboBox<>();
    private final ComboBox<String> choixY = new ComboBox<>();
    private boolean msj = false;

    public VueNuage(Controleur controleur, JeuDeDonnees modele){
        this.controleur = controleur;
        Button visualiser = new Button("...");
        if (modele != null) setJeu(modele);
        this.abscisses = new NumberAxis();
        this.ordonnees = new NumberAxis();
        this.abscisses.setForceZeroInRange(false);
        this.ordonnees.setForceZeroInRange(false);
        this.nuage = new ScatterChart<>(abscisses, ordonnees);
        this.nuage.setAnimated(false);



        VBox vb = new VBox(charger, nuage);
        Scene sc = new Scene(vb);
        this.setTitle("Resultats de la classification");
        this.setScene(sc);
        this.show();
    }
    public void setJeu(JeuDeDonnees nouv){
        this.jeu = nouv;
        this.axeX = 0;
        this.axeY = 1;
        nouv.add(this);
        this.msj = true;
        this.choixX.getItems().setAll(nouv.getNomsAttributs());
        this.choixY.getItems().setAll(nouv.getNomsAttributs());
        this.choixX.getSelectionModel().select(axeX);
        this.choixY.getSelectionModel().select(axeY);
        this.msj = false;
        afficherDonnee();
    }
    public void setAxes(int x, int y) {
        this.axeX = x;
        this.axeY = y;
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
            if  (selectedFile == null) return;
            try {
                controleur.chargerFichier(selectedFile.getAbsoluteFile());
            }catch (Exception ex){
                System.out.println(ex.getMessage());
            }
        });
        return charger;
    }
    private ComboBox<String> selecteurAxe(boolean estX) {
        ComboBox<String> choix = estX ? choixX : choixY;
        choix.setOnAction(e -> {
            if (this.msj) return;
            int x = choixX.getSelectionModel().getSelectedIndex();
            int y = choixY.getSelectionModel().getSelectedIndex();
            if (x >= 0 && y >= 0) controleur.choisirAxes(this, x, y);
        });
        return choix;
    }
    @Override
    public void update() {
        remplirSeries();
        afficherDonnee();
    }
}
