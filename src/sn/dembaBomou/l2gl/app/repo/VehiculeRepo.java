package sn.dembaBomou.l2gl.app.repo;

import sn.dembaBomou.l2gl.app.model.Vehicule;

import java.util.ArrayList;
import java.util.List;

public class VehiculeRepo {

    private final List<Vehicule> vehicules = new ArrayList<>();

    public void ajouter(Vehicule v)   { vehicules.add(v); }
    public List<Vehicule> getTous()   { return new ArrayList<>(vehicules); }
    public void supprimer(Vehicule v) { vehicules.remove(v); }
}
