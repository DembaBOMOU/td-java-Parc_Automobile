package sn.dembaBomou.l2gl.app.model;

@FunctionalInterface
public interface Transformable<T, R> {
    R transformer(T objet);
}
