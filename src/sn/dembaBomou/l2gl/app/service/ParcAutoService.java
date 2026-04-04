package sn.dembaBomou.l2gl.app.service;

import sn.dembaBomou.l2gl.app.model.*;

import java.util.*;
import java.util.stream.Collectors;

public class ParcAutoService {

    private final List<Vehicule>              vehicules           = new ArrayList<>();
    private final Map<String, Vehicule>       indexParImmat       = new HashMap<>();
    private final Map<Long, List<Entretien>>  entretiensParVehiculeId = new HashMap<>();

    public void ajouterVehicule(Vehicule v) {
        Objects.requireNonNull(v, "Véhicule requis");
        if (indexParImmat.containsKey(v.getImmatriculation()))
            throw new IllegalArgumentException("Immatriculation déjà présente : " + v.getImmatriculation());
        vehicules.add(v);
        indexParImmat.put(v.getImmatriculation(), v);
    }

    public void supprimerVehicule(String immat) {
        Vehicule v = indexParImmat.remove(immat);
        if (v != null) vehicules.remove(v);
    }

    public Optional<Vehicule> rechercher(String immat) {
        return Optional.ofNullable(indexParImmat.get(immat));
    }

    public List<Vehicule> getVehicules() {
        return Collections.unmodifiableList(vehicules);
    }

    public Set<Vehicule> vehiculesUniques() {
        return new HashSet<>(vehicules);
    }

    public void ajouterEntretien(Entretien e) {
        Objects.requireNonNull(e, "Entretien requis");
        Long id = e.getVehicule().getId();
        entretiensParVehiculeId
                .computeIfAbsent(id, k -> new ArrayList<>())
                .add(e);
    }

    public List<Entretien> getEntretiens(Long vehiculeId) {
        return entretiensParVehiculeId.getOrDefault(vehiculeId, Collections.emptyList());
    }

    public List<Vehicule> vehiculesDisponibles() {
        return vehicules.stream()
                .filter(v -> v.getEtat() == EtatVehicule.DISPONIBLE)
                .collect(Collectors.toList());
    }

    // Immatriculations triées alphabétiquement
    public List<String> immatriculationsTriees() {
        return vehicules.stream()
                .map(Vehicule::getImmatriculation)
                .sorted()
                .collect(Collectors.toList());
    }

    // Top 3 kilométrage
    public List<Vehicule> top3Kilometrage() {
        return vehicules.stream()
                .sorted(Comparator.comparingInt(Vehicule::getKilometrage).reversed())
                .limit(3)
                .collect(Collectors.toList());
    }

    // Kilométrage moyen
    public double kilometrageMoyen() {
        return vehicules.stream()
                .mapToInt(Vehicule::getKilometrage)
                .average()
                .orElse(0.0);
    }

    // Nombre de véhicules par état
    public Map<EtatVehicule, Long> nombreParEtat() {
        return vehicules.stream()
                .collect(Collectors.groupingBy(Vehicule::getEtat, Collectors.counting()));
    }

    // Total des coûts d'entretien par véhicule (id)
    public Map<Long, Integer> coutEntretiensParVehicule() {
        return entretiensParVehiculeId.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().stream().mapToInt(Entretien::getCout).sum()
                ));
    }


    //  MÉTHODES DES ÉTAPES PRÉCÉDENTES (lambdas manuelles)
    public List<Vehicule> filtrerVehicules(List<Vehicule> src, Testable<Vehicule> regle) {
        List<Vehicule> resultat = new ArrayList<>();
        for (Vehicule v : src) {
            if (regle.tester(v)) resultat.add(v);
        }
        return resultat;
    }

    public <R> List<R> mapperVehicules(List<Vehicule> src, Transformable<Vehicule, R> f) {
        List<R> resultat = new ArrayList<>();
        for (Vehicule v : src) resultat.add(f.transformer(v));
        return resultat;
    }

    public void appliquerSurVehicules(List<Vehicule> src, Actionnable<Vehicule> action) {
        for (Vehicule v : src) action.agir(v);
    }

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
