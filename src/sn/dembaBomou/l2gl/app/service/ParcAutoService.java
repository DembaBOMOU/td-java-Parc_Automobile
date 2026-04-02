package sn.dembaBomou.l2gl.app.service;

import sn.dembaBomou.l2gl.app.model.*;

import java.util.ArrayList;
import java.util.List;

public class ParcAutoService {

    // 1. FILTRER
    public List<Vehicule> filtrerVehicules(List<Vehicule> src, Testable<Vehicule> regle) {
        List<Vehicule> resultat = new ArrayList<>();
        for (Vehicule v : src) {
            if (regle.tester(v)) resultat.add(v);
        }
        return resultat;
    }

    // 2. MAPPER
    public <R> List<R> mapperVehicules(List<Vehicule> src, Transformable<Vehicule, R> f) {
        List<R> resultat = new ArrayList<>();
        for (Vehicule v : src) resultat.add(f.transformer(v));
        return resultat;
    }

    // 3. APPLIQUER
    public void appliquerSurVehicules(List<Vehicule> src, Actionnable<Vehicule> action) {
        for (Vehicule v : src) action.agir(v);
    }

    // 4. TRIER (tri par insertion)
    public void trierVehicules(List<Vehicule> src, Ordonnable<Vehicule> cmp) {
        for (int i = 1; i < src.size(); i++) {
            Vehicule cle = src.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.comparer(src.get(j), cle) > 0) {
                src.set(j + 1, src.get(j));
                j--;
            }
            src.set(j + 1, cle);
        }
    }
}
