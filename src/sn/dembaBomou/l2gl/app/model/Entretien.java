package sn.dembaBomou.l2gl.app.model;

import java.time.LocalDate;
import java.util.Objects;

public class Entretien extends Entite {

    private final Vehicule  vehicule;
    private final LocalDate date;
    private final String    description;
    private final int       cout;

    public Entretien(Long id, Vehicule vehicule, LocalDate date,
                     String description, int cout) {
        super(id);
        if (cout < 0) throw new IllegalArgumentException("Coût >= 0 requis");

        this.vehicule    = Objects.requireNonNull(vehicule,    "Véhicule requis");
        this.date        = Objects.requireNonNull(date,        "Date requise");
        this.description = Objects.requireNonNull(description, "Description requise");
        this.cout        = cout;
    }

    public Vehicule  getVehicule()    { return vehicule; }
    public LocalDate getDate()        { return date; }
    public String    getDescription() { return description; }
    public int       getCout()        { return cout; }

    @Override
    public String afficher() {
        return "[Entretien #" + getId() + "] " + vehicule.getImmatriculation()
                + " | " + date + " | " + description + " | " + cout + " FCFA";
    }
}
