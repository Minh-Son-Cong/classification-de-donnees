package fr.univlille.sae302;

import fr.univlille.sae302.controleur.*;
import fr.univlille.sae302.model.JeuDeDonnees;
import fr.univlille.sae302.view.FenetrePrincipale;
import fr.univlille.sae302.view.VueNuage;
import javafx.stage.Stage;
import javafx.application.Application;

public class App extends Application {
    public static void main(String[] args) {launch(args); }
    @Override
    public void start(Stage stage) throws Exception {
        Controleur controleur = new Controleur();
        new FenetrePrincipale(controleur);
    }
}
