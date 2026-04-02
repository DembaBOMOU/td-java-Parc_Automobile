package sn.dembaBomou.l2gl.app.model;

import java.util.Objects;

public abstract class Entite implements Identifiable {

    private final Long id;

    protected Entite(Long id) {
        Objects.requireNonNull(id, "L'id ne peut pas être null");
        this.id = id;
    }

    @Override
    public final Long getId() {
        return id;
    }

    public abstract String afficher();

    @Override
    public String toString() {
        return afficher();
    }
}
