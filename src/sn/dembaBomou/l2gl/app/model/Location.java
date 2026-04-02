package sn.dembaBomou.l2gl.app.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

public class Location extends Entite {

    private final Vehicule          vehicule;
    private final Conducteur        conducteur;
    private final LocalDate         dateDebut;
    private Optional<LocalDate>     dateFin;
    private final int               prixJour;

    public Location(Long id, Vehicule vehicule, Conducteur conducteur,
                    LocalDate dateDebut, int prixJour) {
        super(id);
        if (prixJour < 0) throw new IllegalArgumentException("Prix/jour >= 0 requis");

        this.vehicule   = Objects.requireNonNull(vehicule,   "Véhicule requis");
        this.conducteur = Objects.requireNonNull(conducteur, "Conducteur requis");
        this.dateDebut  = Objects.requireNonNull(dateDebut,  "Date début requise");
        this.dateFin    = Optional.empty();
        this.prixJour   = prixJour;
    }

    public Vehicule            getVehicule()   { return vehicule; }
    public Conducteur          getConducteur() { return conducteur; }
    public LocalDate           getDateDebut()  { return dateDebut; }
    public Optional<LocalDate> getDateFin()    { return dateFin; }
    public int                 getPrixJour()   { return prixJour; }

    public void terminer(LocalDate fin) {
        Objects.requireNonNull(fin, "Date de fin requise");
        if (fin.isBefore(dateDebut))
            throw new IllegalArgumentException("La date de fin doit être >= date de début");
        this.dateFin = Optional.of(fin);
    }

    public long dureeJours() {
        return ChronoUnit.DAYS.between(dateDebut, dateFin.orElse(LocalDate.now()));
    }

    @Override
    public String afficher() {
        return "[Location #" + getId() + "] " + vehicule.getImmatriculation()
                + " / " + conducteur.getNom()
                + " | du " + dateDebut
                + " au " + dateFin.map(LocalDate::toString).orElse("en cours")
                + " | " + dureeJours() + " j"
                + " | " + prixJour + " FCFA/j";
    }
}
