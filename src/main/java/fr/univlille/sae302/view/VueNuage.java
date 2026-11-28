package fr.univlille.sae302.view;

import fr.univlille.sae302.model.ColonneOrdinal;
import fr.univlille.sae302.model.Donnee;
import fr.univlille.sae302.model.JeuDeDonnees;
import fr.univlille.sae302.model.TypeColonne;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;

import javafx.event.EventHandler;
import javafx.util.StringConverter;

/*Jalon 2 ajoute les choses :
JeuDeDonnees.getTypes() retourne List<TypeColonne>
TypeColonne.estUtilisee() false avec ColonneIgnoree et true avec les restes

*/

public class VueNuage extends Stage implements ObservateurNuagePoints{
    private static final String NOM_SERIE_AJOUTES = "Points ajoutes";
    private boolean valeursReelles = true;

    protected ScatterChart<Number, Number> nuage;
    protected JeuDeDonnees jeu;
    protected PaletteCategories palette;
    //Pour choisir les axes
    protected NumberAxis abscisses;
    protected NumberAxis ordonnees;
    //Indiquer quelles colonnes sont utilisees
    protected int axeX = 0;
    protected int axeY = 1;
    protected List<Integer> colonnesUtilisees = new ArrayList<>();
    //Affiche les valeurs reelles du point sur lequel l'utilisateur a clique
    protected Label info = new Label("Cliquez sur un point pour voir ses valeurs");

    public VueNuage(JeuDeDonnees modele){
        this.jeu = modele;

        this.palette = new PaletteCategories(jeu.getCategories());
        this.abscisses = new NumberAxis();
        this.ordonnees = new NumberAxis();
        this.abscisses.setForceZeroInRange(false);
        this.ordonnees.setForceZeroInRange(false);
        this.nuage = new ScatterChart<>(abscisses, ordonnees);
        this.nuage.setAnimated(false);
        for(int i = 0; i < jeu.getTypes().size(); i++){
            if(jeu.getTypes().get(i).estUtilisee()){
                colonnesUtilisees.add(i); //ajouter 2 colonnes utilisee
            }
        }
        if(colonnesUtilisees.size() < 2) {
            throw new IllegalArgumentException("Il faut au moins deux colonnes utilisables pour afficher un nuage");
        }
        this.axeX = colonnesUtilisees.get(0);
        this.axeY = colonnesUtilisees.get(1);

        HBox selecteurs = creerSelecteurAxes();
        CheckBox caseReelles = creerCaseValeurReelles();
        VBox racine = new VBox(5, selecteurs, caseReelles ,nuage, info);
        this.setScene(new Scene(racine));
        this.setTitle("Resultats de la classification");

        configurerAxe(abscisses, axeX);
        configurerAxe(ordonnees, axeY);
        afficherDonnee(); //sans cet appel, la vue s'ouvre vide
        this.show();
        this.jeu.add(this);
    }

    public void setAxes(int x, int y) {
        this.axeX = x;
        this.axeY = y;
        configurerAxe(abscisses, axeX);
        configurerAxe(ordonnees, axeY);
        afficherDonnee(); //met aussi a jour le nom des axes
    }

    private XYChart.Series<Number, Number> creerSerie(String nom) {
        XYChart.Series<Number, Number> serie = new XYChart.Series<>();
        serie.setName(nom);
        return serie;
    }

    private XYChart.Data<Number, Number> creerPoint(Donnee d, boolean ajoute){
        XYChart.Data<Number, Number> chartPoint = new XYChart.Data<>(valeurAffichee(d,axeX), valeurAffichee(d, axeY));
        chartPoint.setExtraValue(d); //affecter les donnees sur chaque point pour pouvoir cliquer dessus
        StackPane symbole = new StackPane(); //symbole du point : couleur et forme selon la categorie
        symbole.setStyle(palette.getStyle(d.getCategorie(), ajoute));
        if(palette.estLosange(d.getCategorie())) {
            symbole.setRotate(45); //un carre tourne de 45 degres = un losange
        }
        chartPoint.setNode(symbole);
        symbole.setOnMouseClicked(e -> info.setText(decrire(d))); //affiche les valeurs reelles au clic
        return chartPoint;
    }
    private String decrire(Donnee d) {
        String texte = "";
        for(int i = 0; i < jeu.getNomsAttributs().size(); i++) {
            texte += jeu.getNomsAttributs().get(i) + " : " + d.getValeurReelle(i) + "\n";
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
        for(int indice : colonnesUtilisees) {
            choixX.getItems().addAll(jeu.getNomsAttributs().get(indice));
            choixY.getItems().addAll(jeu.getNomsAttributs().get(indice));
        }
        choixX.getSelectionModel().select(colonnesUtilisees.indexOf(axeX));
        choixY.getSelectionModel().select(colonnesUtilisees.indexOf(axeY));

        EventHandler<ActionEvent> gestionnaire = new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                int x = choixX.getSelectionModel().getSelectedIndex();
                int y = choixY.getSelectionModel().getSelectedIndex();
                if(x >= 0 && y >= 0) {
                    setAxes(colonnesUtilisees.get(x), colonnesUtilisees.get(y));
                }
            }
        };
        choixX.setOnAction(gestionnaire);
        choixY.setOnAction(gestionnaire);

        return new HBox(10, choixX, choixY);

    }
    private void configurerAxe(NumberAxis axe, int colonne) {
        axe.setLabel(jeu.getNomsAttributs().get(colonne));
        TypeColonne type = jeu.getTypes().get(colonne);
        if (valeursReelles && type instanceof ColonneOrdinal) {
            final List<String> valeurs = ((ColonneOrdinal) type).getValeursPossibles();
            axe.setAutoRanging(false);
            axe.setLowerBound(-1);
            axe.setUpperBound(valeurs.size());
            axe.setTickUnit(1);
            axe.setTickLabelFormatter(new StringConverter<Number>() {
                @Override
                public String toString(Number n) {
                    double v = n.doubleValue();
                    if (v >= 0 && v < valeurs.size() && v == Math.rint(v)) {
                        return valeurs.get((int) v);
                    }
                    return ""; // pas de nom pour -1 et pour la derniere graduation
                }
                @Override
                public Number fromString(String s) {
                    return 0;
                }
            });
        } else {
            axe.setAutoRanging(true);
            axe.setForceZeroInRange(false);
            axe.setTickLabelFormatter(null); // remet le formatage par defaut
        }
    }
    private CheckBox creerCaseValeurReelles() {
        final CheckBox choixReelles = new CheckBox("Valeurs Reelles");
        choixReelles.setSelected(true);
        choixReelles.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                valeursReelles = choixReelles.isSelected();
                configurerAxe(abscisses, axeX);
                configurerAxe(ordonnees, axeY);
                afficherDonnee();
            }
        });
        return choixReelles;
    }
    private double valeurAffichee(Donnee d, int colonne) {
        if(valeursReelles) {
            return d.getValeursNumerisees(colonne);
        }
        return d.getValeurNormalisee(colonne);
    }

    @Override
    public void update() {
        remplirSeries();
    }
}