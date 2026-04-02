package sn.dembaBomou.l2gl.app.model;

@FunctionalInterface
public interface Actionnable<T> {
    void agir(T objet);
}
