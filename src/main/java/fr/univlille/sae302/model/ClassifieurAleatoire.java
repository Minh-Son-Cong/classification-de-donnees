package fr.univlille.sae302.model;

import java.util.List;
import java.util.Random;

public class ClassifieurAleatoire implements Classifieur {

    private final Random rand = new Random();

    @Override
    public String classifier(Donnee d, JeuDeDonnees jeu){
        List <String> categories = jeu.getCategories();
        int indice = rand.nextInt(categories.size());
        return categories.get(indice);
    }
}
