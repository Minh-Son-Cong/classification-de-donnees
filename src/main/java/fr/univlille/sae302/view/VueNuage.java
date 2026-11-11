package fr.univlille.sae302.view;

import fr.univlille.sae302.model.Donnee;
import fr.univlille.sae302.model.JeuDeDonnees;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javafx.event.EventHandler;

public class VueNuage extends Stage implements ObservateurNuagePoints{
    private static final String NOM_SERIE_AJOUTES = "Points ajoutes";

    protected ScatterChart<Number, Number> nuage;
    protected XYChart.Series<Number, Number> series;
    protected JeuDeDonnees jeu;
    protected PaletteCategories palette;
    //Pour choisir les axes
    protected NumberAxis abscisses;
    protected NumberAxis ordonnees;
    //Indiquer quelles colonnes sont utilisees
    protected int axeX = 0;
    protected int axeY = 1;

    public VueNuage(JeuDeDonnees modele){
        this.jeu = modele;
        this.jeu.add(this);
        this.palette = new PaletteCategories(jeu.getCategories());
        this.abscisses = new NumberAxis();
        this.ordonnees = new NumberAxis();
        this.abscisses.setForceZeroInRange(false);
        this.ordonnees.setForceZeroInRange(false);
        this.nuage = new ScatterChart<>(abscisses, ordonnees);

        VBox vb = new VBox(creerSelecteurAxes() ,nuage);
        this.setScene(new Scene(vb));
        this.setTitle("Resultats de la classification");
        afficherDonnee(); //sans cet appel, la vue s'ouvre vide
        this.show();
    }

    public void setAxes(int x, int y) {
        this.axeX = x;
        this.axeY = y;
        afficherDonnee(); //met aussi a jour le nom des axes
    }

    private XYChart.Series<Number, Number> creerSerie(String nom) {
        XYChart.Series<Number, Number> serie = new XYChart.Series<>();
        serie.setName(nom);
        return serie;
    }

    private XYChart.Data<Number, Number> creerPoint(Donnee d, boolean ajoute){
        XYChart.Data<Number, Number> chartPoint = new XYChart.Data<>(d.getValeur(axeX), d.getValeur(axeY));
        chartPoint.setExtraValue(d); //affecter les donnees sur chaque point pour pouvoir cliquer dessus
        StackPane symbole = new StackPane(); //symbole du point : couleur et forme selon la categorie
        symbole.setStyle(palette.getStyle(d.getCategorie(), ajoute));
        if(palette.estLosange(d.getCategorie())) {
            symbole.setRotate(45); //un carre tourne de 45 degres = un losange
        }
        chartPoint.setNode(symbole);
        Tooltip.install(symbole, new Tooltip(decrire(d)));
        return chartPoint;
    }
    private String decrire(Donnee d) {
        String texte = "";
        for(int i = 0; i < jeu.getNomsAttributs().size(); i++) {
            texte += jeu.getNomsAttributs().get(i) + " : " + d.getValeur(i) + "\n";
        }
        texte += "Categorie : " + d.getCategorie();
        return texte;
    }

    private void remplirSeries() {
        nuage.getData().clear();
        for(String categorie : jeu.getCategories()) {
            XYChart.Series<Number, Number> serie = creerSerie(categorie);
            for(Donnee d : jeu.getDonnees()) {
                if(d.getCategorie().equals(categorie)) {
                    serie.getData().add(creerPoint(d, false));
                }
            }
            nuage.getData().add(serie);
        }
        XYChart.Series<Number, Number> ajoutes = creerSerie(NOM_SERIE_AJOUTES);
        for(Donnee d : jeu.getPointsAjoutes()) {
            ajoutes.getData().add(creerPoint(d, true));
        }
        nuage.getData().add(ajoutes);
        Platform.runLater(this::styliserLegende);
    }

    //Les symboles de la legende doivent avoir la meme couleur et la meme forme que les points
    private void styliserLegende() {
        for(Node n : nuage.lookupAll(".chart-legend-item")) {
            if(n instanceof Label) {
                Label item = (Label) n;
                if(item.getGraphic() == null) continue;
                item.getGraphic().setRotate(0);
                if(NOM_SERIE_AJOUTES.equals(item.getText())) {
                    item.getGraphic().setStyle(palette.getStyleLegendeAjoutes());
                } else {
                    item.getGraphic().setStyle(palette.getStyle(item.getText(), false));
                    if(palette.estLosange(item.getText())) {
                        item.getGraphic().setRotate(45);
                    }
                }
            }
        }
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

    @Override
    public void actualiser() {
        remplirSeries();
    }
}