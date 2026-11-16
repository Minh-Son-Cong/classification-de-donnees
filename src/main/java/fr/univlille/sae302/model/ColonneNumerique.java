package fr.univlille.sae302.model;

import java.util.List;

public class ColonneNumerique implements TypeColonne {
    private final double MIN;
    private final double MAX;
    public ColonneNumerique(double MIN, double MAX) {
        this.MIN = MIN;
        this.MAX = MAX;
    }
    public double getMin() {
        return MIN;
    }
    public double getMax() {
        return MAX;
    }


    @Override
    public double numeriser(String valeurReelle) {
        return Double.parseDouble(valeurReelle.trim());
    }

    @Override
    public double normaliser(String valeurNumerisee) {
        if (MAX == MIN) return 0; // pour eviter la division par 0;
        return (Double.parseDouble(valeurNumerisee.trim())- MIN) / (MAX - MIN); // pour faire la calcule de division dynamique genre 1/6;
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
        return false;
    }

}
