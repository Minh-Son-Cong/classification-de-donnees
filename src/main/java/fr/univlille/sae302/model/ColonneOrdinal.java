package fr.univlille.sae302.model;

import java.util.List;

public class ColonneOrdinal implements TypeColonne {
    private final List<String> VALEURS;
    public ColonneOrdinal(List<String> valeurs) {
        if  (valeurs.isEmpty()) {
            throw new IllegalArgumentException("Une colonne ordinale a besoin de valeurs");
        }
        this.VALEURS = List.copyOf(valeurs);
    }


    @Override
    public double numeriser(String valeurReelle) {
        int index = VALEURS.indexOf(valeurReelle.trim()); // Prendre l'index de la valeur Reelle
        if  (index< 0) throw new IllegalArgumentException("Valeur de l'ordinal n'existe pas " + valeurReelle); // Dans le cas où la valeur n'existe pas ou ne correspond pas au voulu:
        return index;
    }

    @Override
    public double normaliser(double valeurNumerisee) {
        if (VALEURS.size() <= 1) return 0;
        return valeurNumerisee / (VALEURS.size()-1);
    }

    @Override
    public boolean accepte(String texte) {
        return texte != null && VALEURS.contains(texte.trim());
    }

    @Override
    public List<String> getValeursPossibles() {
        return VALEURS;
    }

    @Override
    public boolean estUtilisee() {
        return true;
    }
}
