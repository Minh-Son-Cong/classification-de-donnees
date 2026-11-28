package fr.univlille.sae302.view;

import fr.univlille.sae302.controleur.Controleur;
import fr.univlille.sae302.model.ColonneNumerique;
import fr.univlille.sae302.model.ColonneOrdinal;
import fr.univlille.sae302.model.TypeColonne;
import fr.univlille.sae302.model.knn.DistanceEuclidienne;
import fr.univlille.sae302.model.knn.DistanceManhattan;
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

        Button charger = new Button("Charger CSV");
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

        Button meilleurK = new Button("Exporter meilleur k");
        meilleurK.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (!appliquerParametres()) return;
                File f = choisirFichierSauvegarde("Exporter le meilleur k ...");
                if (f == null) return;
                try {
                    int nbParties = Integer.parseInt(champParties.getText().trim());
                    int meilleur = controleur.exporterMeilleurK(f, 15, nbParties);
                    message.setText("Meilleur k : " + meilleur + " (fichier enregistre)");
                } catch (NumberFormatException ex) {
                    message.setText("Le nombre de parties doit etre un entier");
                } catch (IllegalArgumentException ex) {
                    message.setText(ex.getMessage());
                } catch (IOException ex) {
                    message.setText("Erreur d'ecriture : " + ex.getMessage());
                }
            }
        });

        Button exporterClassif = new Button("Exporter classifications");
        exporterClassif.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                File f = choisirFichierSauvegarde("Exporter les classifications ...");
                if (f == null) return;
                try {
                    controleur.exporterClassifications(f);
                    message.setText("Classifications enregistrees");
                } catch (IllegalArgumentException ex) {
                    message.setText(ex.getMessage());
                } catch (IOException ex) {
                    message.setText("Erreur d'ecriture : " + ex.getMessage());
                }
            }
        });

        Button exporterRobutesse = new Button("Exporter robustesse");
        exporterRobutesse.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                if (!appliquerParametres()) return;
                File f = choisirFichierSauvegarde("Exporter la robustesse ...");
                if (f == null) return;
                try {
                    int nbParties = Integer.parseInt(champParties.getText().trim());
                    controleur.exporterRobutesse(f, nbParties);
                    message.setText("Robustesse enregistree");
                } catch (NumberFormatException ex) {
                    message.setText("Le nombre de parties doit etre un entier");
                } catch (IllegalArgumentException ex) {
                    message.setText(ex.getMessage());
                } catch (IOException ex) {
                    message.setText("Erreur d'ecriture : " + ex.getMessage());
                }
            }
        });

        VBox vb = new VBox(10,charger, nouvelleVue,
                new Label("k :"), champK,
                new Label("Distance :"), choixDistance,
                new Label("Nombre de parties (robutesse) :"), champParties, evaluer, formulaire, exporterRobutesse, meilleurK, exporterClassif, formulaire, message);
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
        Button ajouter = new Button("Ajouter une vue");
        ajouter.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ajouterPoint();
            }
        });
        formulaire.getChildren().add(ajouter);
    }
    // lit k et la distance dans l'interface et les envoie au controlleur
    private boolean appliquerParametres(){
        try {
            controleur.setK(Integer.parseInt(champK.getText().trim()));
        }catch(NumberFormatException e) {
            message.setText("k doit etre un entier");
            return false;
        }catch (IllegalArgumentException e) {
            message.setText(e.getMessage()); // k < 1
            return false;
        }
        if("Euclidienne".equals(choixDistance.getValue())){
            controleur.setDistance(new DistanceEuclidienne());
        }else{
            controleur.setDistance(new DistanceManhattan());
        }
        return true;
    }
    private void ajouterPoint() {
        if(!appliquerParametres()) return; //arret si la saisie n'est pas correcte
        List<String> noms = controleur.getNomsAttributs();
        List<TypeColonne> types = controleur.getTypes();
        List<String> valeurs = new ArrayList<>();
        for(int i = 0; i < noms.size(); i++){
            String texte;
            if(combos.get(i) != null){
                texte = combos.get(i).getValue(); // les valeurs sont ajoutes dans combos via la methode majFormulaire
                if(texte == null) {
                    message.setText("Choisissez une valeur pour " + noms.get(i));
                    return;
                }
            }else{
                texte = champsTexte.get(i).getText().trim();
                if(types.get(i) instanceof ColonneNumerique){
                    texte = texte.replace(',', '.');
                }
            }
            valeurs.add(texte);
        }
        try {
            controleur.ajouterPoint(valeurs);
            message.setText("");
        }catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }
    private void evaluer(){
        if(!appliquerParametres()) return;
        try {
            int nbParties = Integer.parseInt(champParties.getText().trim()); //transforme textfield en string
            double taux = controleur.evaluer(nbParties);
            message.setText("Robutesse : " + String.format("%.1f", taux * 100) + " %"); // ex : 89.5
        } catch (NumberFormatException e) {
            message.setText("Le nombre de parties doit etre un entier");
        } catch (IllegalArgumentException e) {
            message.setText(e.getMessage());
        }
    }
    private File choisirFichierSauvegarde(String titre) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titre);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));
        return fc.showSaveDialog(this);
    }
}
