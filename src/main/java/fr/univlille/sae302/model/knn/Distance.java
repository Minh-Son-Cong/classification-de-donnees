package fr.univlille.sae302.model.knn;

public interface Distance <E>{
    double entre(E a , E b);

    public static <E> double distance(E p1, E p2, Distance<E> d) {
        return d.entre(p1, p2);
    }
}
