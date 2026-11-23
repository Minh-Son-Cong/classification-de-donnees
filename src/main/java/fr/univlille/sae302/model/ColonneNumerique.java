package fr.univlille.sae302.model;

import java.util.List;

public class ColonneNumerique implements TypeColonne {
    private double min;
    private double max;
    public ColonneNumerique(double min, double max) {
        this.min = min;
        this.max = max;
    }
    public double getMin() {
        return min;
    }
    public double getMax() {
        return max;
    }


    @Override
    public double numeriser(String valeurReelle) {
        return Double.parseDouble(valeurReelle.trim());
    }

    @Override
    public double normaliser(double valeurNumerisee) {
        if (max == min) return 0; // pour eviter la division par 0;
        return (valeurNumerisee - min) / (max - min); // pour faire la calcule de division dynamique genre 1/6;
    }

    @Override
    public boolean accepte(String texte) {
        if (texte == null || texte.isEmpty()) return false;
        try {
            return Double.isFinite(numeriser(texte));
        }catch (NumberFormatException e){
            return false;
        }
    }

    @Override
    public List<String> getValeursPossibles() {
        return List.of();
    }

    @Override
    public boolean estUtilisee() {
        return true;
    }

    public void mettreAJour(double v) {
        if(v < min){
            min =  v;
        }
        if(v > max){
            max = v;
        }
    }
}