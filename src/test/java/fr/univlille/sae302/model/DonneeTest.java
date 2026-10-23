package fr.univlille.sae302.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DonneeTest {
    @Test
    public void constructeurListeVideLeveException(){
        assertThrows(IllegalAccessException.class, ()-> new Donnee(new ArrayList<>(), "a"));
    }
    @Test
    public void constructeurListeNullLeveException(){
        assertThrows(NullPointerException.class, ()-> new Donnee(null, "a"));
    }
    @Test
    public void getValeurRetourneLaBonneValeur(){
        Donnee donnee = new Donnee(List.of(1.5,2.5,3.5), "a");
        assertEquals(1.5, donnee.getValeur(0));
        assertEquals(2.5, donnee.getValeur(1));
        assertEquals(3.5, donnee.getValeur(2));
    }
    @Test
    public void nouveauPointACategorieNull(){
        Donnee donnee = new Donnee(List.of(1.5,2.5,3.5));
        assertNull(donnee.getCategorie());
    }
    @Test
    public void setCategorieFonctionne(){
        Donnee donnee = new Donnee(List.of(1.0,2.0));
        donnee.setCategorie("setosa");
        assertEquals("setosa", donnee.getCategorie());
    }
}
