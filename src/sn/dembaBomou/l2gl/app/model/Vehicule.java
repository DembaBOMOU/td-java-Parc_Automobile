package sn.dembaBomou.l2gl.app.model;

import java.util.Objects;

public class Vehicule extends Entite {

    private final String       immatriculation;
    private final String       marque;
    private final int          annee;
    private int                kilometrage;
    private EtatVehicule       etat;

    public Vehicule(Long id, String immatriculation, String marque,
                    int annee, int kilometrage, EtatVehicule etat) {
        super(id);
        if (immatriculation == null || immatriculation.isBlank())
            throw new IllegalArgumentException("Immatriculation non vide requise");
        if (marque == null || marque.isBlank())
            throw new IllegalArgumentException("Marque non vide requise");
        if (annee < 1990)
            throw new IllegalArgumentException("Année >= 1990 requise");
        if (kilometrage < 0)
            throw new IllegalArgumentException("Kilométrage >= 0 requis");

        this.immatriculation = immatriculation;
        this.marque          = marque;
        this.annee           = annee;
        this.kilometrage     = kilometrage;
        this.etat            = Objects.requireNonNull(etat, "Etat requis");
    }

    public String       getImmatriculation() { return immatriculation; }
    public String       getMarque()          { return marque; }
    public int          getAnnee()           { return annee; }
    public int          getKilometrage()     { return kilometrage; }
    public EtatVehicule getEtat()            { return etat; }

    public void setKilometrage(int km) {
        if (km < 0) throw new IllegalArgumentException("Kilométrage >= 0 requis");
        this.kilometrage = km;
    }

    public void setEtat(EtatVehicule e) {
        this.etat = Objects.requireNonNull(e, "Etat requis");
    }

    //Étape 7 : identité métier = immatriculation
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicule)) return false;
        Vehicule v = (Vehicule) o;
        return immatriculation.equals(v.immatriculation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(immatriculation);
    }

    @Override
    public String afficher() {
        return "[Vehicule #" + getId() + "] " + immatriculation
             + " | " + marque + " | " + annee
             + " | " + kilometrage + " km | " + etat;
    }
}
