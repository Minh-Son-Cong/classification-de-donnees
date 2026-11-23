package fr.univlille.sae302.view;

import fr.univlille.sae302.controleur.Controleur;
import fr.univlille.sae302.model.ColonneOrdinal;
import fr.univlille.sae302.model.TypeColonne;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FenetrePrincipale  extends Stage {
    private Controleur controleur;
    private VBox formulaire;
    private List<TextField> champsTexte;
    private List<ComboBox<String>> combos;
    private TextField champK;
    private ComboBox <String> choixDistance;
    private TextField champParties;
    private Label message;

    public FenetrePrincipale(Controleur controleur){
        this.controleur = controleur;
        this.formulaire = new VBox(5);
        this.champsTexte = new ArrayList<>();
        this.combos = new ArrayList<>();
        this.message = new Label();

        Button charger = new Button("Charger");
        charger.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                selecteurFichier();
            }
        });

        Button nouvelleVue = new Button("Nouvelle vue");
        nouvelleVue.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                FenetrePrincipale.this.controleur.creerNouvelleVue();
            }
        });
        this.champK = new TextField("3");
        this.choixDistance = new ComboBox<>();
        this.choixDistance.getItems().addAll("Manhattan", "Euclidienne");
        this.choixDistance.setValue("Manhattan");

        //robutesse
        this.champParties = new TextField("5");
        Button evaluer = new Button("Evaluer");
        evaluer.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                evaluer();
            }
        });
        VBox vb = new VBox(10,charger, nouvelleVue, new Label("k :"), champK, new Label("Distance :"), choixDistance, new Label("Nombre de parties (robutesse) :"), champParties, evaluer,  formulaire, message);
        this.setScene(new Scene(vb, 300, 400));
        this.setTitle("Configurer des projections et ajouter les donnees");
        this.show();
    }
    private void selecteurFichier() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Charger fichier ...");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));
        File f = fileChooser.showOpenDialog(this);
        if(f != null){
            try {
                controleur.chargerFichier(f);
                message.setText("");
                majFormulaire();
            }catch (IOException e){
                message.setText(e.getMessage());
            }
        }
    }
    private void majFormulaire() {
        formulaire.getChildren().clear();
        champsTexte.clear();
        combos.clear();
        List<String> noms = controleur.getNomsAttributs();
        List<TypeColonne> types = controleur.getTypes();
        for(int i = 0; i< noms.size(); i++) {
            if (types.get(i) instanceof ColonneOrdinal) {
                ColonneOrdinal ordinal = (ColonneOrdinal) types.get(i);
                ComboBox<String> combo = new ComboBox<>();
                combo.getItems().addAll(ordinal.getValeursPossibles()); // liste declaree dans le descripteur
                combo.setPromptText(noms.get(i));
                combos.add(combo);
                champsTexte.add(null);
                formulaire.getChildren().add(combo);
            } else {
                TextField champ = new TextField();
                champ.setPromptText(noms.get(i));
                champsTexte.add(champ);
                combos.add(null);
                formulaire.getChildren().add(champ);
            }
        }
        Button ajouter = new Button("Ajouter");
        ajouter.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ajouterPoint();
            }
        });
        formulaire.getChildren().add(ajouter);
    }
    private void ajouterPoint() {
        List<Double> valeurs = new ArrayList<>();
        try {
            for(TextField champ : champsTexte) {
                String texte = champ.getText().trim().replace(',', '.');
                valeurs.add(Double.parseDouble(texte));
            }
        }catch (NumberFormatException e) {
            message.setText("Veuillez saisir des nombres valides");
            return;
        }
        message.setText("");
        controleur.ajouterPoint(valeurs);
    }
}
