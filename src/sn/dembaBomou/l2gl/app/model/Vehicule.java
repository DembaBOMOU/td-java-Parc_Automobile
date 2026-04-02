package sn.dembaBomou.l2gl.app.model;

import java.util.Objects;

public class Vehicule extends Entite {

    private final String immatriculation;
    private final String marque;
    private final int    annee;
    private int          kilometrage;
    private String       statut;

    public Vehicule(Long id, String immatriculation, String marque,
                    int annee, int kilometrage, String statut) {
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
        this.statut          = Objects.requireNonNull(statut, "Statut requis");
    }

    public String getImmatriculation() { return immatriculation; }
    public String getMarque()          { return marque; }
    public int    getAnnee()           { return annee; }
    public int    getKilometrage()     { return kilometrage; }
    public String getStatut()          { return statut; }

    public void setKilometrage(int km) {
        if (km < 0) throw new IllegalArgumentException("Kilométrage >= 0 requis");
        this.kilometrage = km;
    }

    public void setStatut(String statut) {
        this.statut = Objects.requireNonNull(statut, "Statut requis");
    }

    @Override
    public String afficher() {
        return "[Vehicule #" + getId() + "] " + immatriculation
                + " | " + marque + " | " + annee
                + " | " + kilometrage + " km | " + statut;
    }x
}
