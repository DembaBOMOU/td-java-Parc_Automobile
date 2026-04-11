package sn.dembaBomou.l2gl.app.model;

public record LigneRapport(String immat, String marque, EtatVehicule etat, int km) {

    public String afficher() {
        return immat + " | " + marque + " | " + etat + " | " + km + " km";
    }
}
