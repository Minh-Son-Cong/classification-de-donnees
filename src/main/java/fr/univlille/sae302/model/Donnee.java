package fr.univlille.sae302.model;

import java.util.ArrayList;
import java.util.List;

public class Donnee {
    protected List<Double> valeurs;
    protected String categorie;
    public Donnee(List<Double> valeurs, String categorie){
        if(valeurs == null || valeurs.isEmpty()){
            throw new IllegalArgumentException("Une donnee doit avoir au moins une valeur");
        }
        this.valeurs = new ArrayList<>(valeurs);
        this.categorie = categorie;
    }

    public List<Double> getValeurs() {
        return valeurs;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    @Override
    public String toString() {
        return "" + this.valeurs + this.categorie;
    }
}
