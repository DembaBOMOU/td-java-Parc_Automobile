package sn.dembaBomou.l2gl.app.model;

@FunctionalInterface
public interface Ordonnable<T> {
    int comparer(T premier, T second);
}
