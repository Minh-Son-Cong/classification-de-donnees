package fr.univlille.sae302.model;

import java.util.List;

public interface TypeColonne {
    public double numeriser(String valeurReelle); //convertir la valeur reelle en numerique [0,1[
    public double normaliser(String valeurNumerisee);
    public boolean accepte(String texte);
    public List<String> getValeursPossibles();
    public boolean estUtilisee();
}
