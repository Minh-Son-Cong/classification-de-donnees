package fr.univlille.sae302.model;

import java.util.List;

public class ColonneIgnoree implements TypeColonne{
    @Override
    public double numeriser(String valeurReelle) {
        return 0;
    }

    @Override
    public double normaliser(double valeurNumerisee) {
        return 0;
    }

    @Override
    public boolean accepte(String texte) {
        return false;
    }

    @Override
    public List<String> getValeursPossibles() {
        return List.of();
    }

    @Override
    public boolean estUtilisee() {
        return false;
    }
}
