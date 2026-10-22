package fr.univlille.sae302.view;

import fr.univlille.sae302.controleur.Controleur;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FenetrePrincipale  extends Stage {
    private Controleur controleur;
    private VBox formulaire;
    private List<TextField> champs;
    private Label message;

    public FenetrePrincipale(Controleur controleur){
        this.controleur = controleur;
        this.formulaire = new VBox(5);
        this.champs = new ArrayList<>();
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
        VBox vb = new VBox(10,charger, nouvelleVue, formulaire, message);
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
            controleur.chargerFichier(f);
            majFormulaire();
        }
    }
    private void majFormulaire() {
        formulaire.getChildren().clear();
        champs.clear();
        for(String nom : controleur.getNomsAttributs()) {
            TextField champ = new TextField();
            champ.setPromptText(nom); //afficher les noms des colonnes
            champs.add(champ);
            formulaire.getChildren().add(champ);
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
            for(TextField champ : champs) {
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
