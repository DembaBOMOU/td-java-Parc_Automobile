package sn.dembaBomou.l2gl.app.model;

@FunctionalInterface
public interface Testable<T> {
    boolean tester(T objet);
}
