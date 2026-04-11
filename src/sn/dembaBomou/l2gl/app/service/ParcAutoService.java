package sn.dembaBomou.l2gl.app.service;

import sn.dembaBomou.l2gl.app.model.*;
import sn.dembaBomou.l2gl.app.repo.InMemoryCrud;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class ParcAutoService {

    //  Étape 6 : structures internes

    private final List<Vehicule>             vehicules           = new ArrayList<>();
    private final Map<String, Vehicule>      indexParImmat       = new HashMap<>();

    //  Étape 8 : entretiens par véhicule

    private final Map<Long, List<Entretien>> entretiensParVehiculeId = new HashMap<>();

    //  Étape 12 : CRUD générique

    private final InMemoryCrud<Vehicule>     vehiculeCrud   = new InMemoryCrud<>();
    private final InMemoryCrud<Conducteur>   conducteurCrud = new InMemoryCrud<>();
    private final InMemoryCrud<Location>     locationCrud   = new InMemoryCrud<>();

    //  ÉTAPE 6 — List + Map cohérentes

    public void ajouterVehicule(Vehicule v) {
        Objects.requireNonNull(v, "Véhicule requis");
        if (indexParImmat.containsKey(v.getImmatriculation()))
            throw new IllegalArgumentException("Immatriculation déjà présente : " + v.getImmatriculation());
        vehicules.add(v);
        indexParImmat.put(v.getImmatriculation(), v);
        vehiculeCrud.create(v);
    }

    public void supprimerVehicule(String immat) {
        Vehicule v = indexParImmat.remove(immat);
        if (v != null) {
            vehicules.remove(v);
            vehiculeCrud.delete(v.getId());
        }
    }

    //  Étape 13 : Optional

    public Optional<Vehicule> rechercher(String immat) {
        return Optional.ofNullable(indexParImmat.get(immat));
    }

    public Optional<Vehicule> rechercherParId(Long id) {
        return vehiculeCrud.read(id);
    }

    public List<Vehicule> getVehicules() {
        return Collections.unmodifiableList(vehicules);
    }

    //  ÉTAPE 7 — Set + unicité

    public Set<Vehicule> vehiculesUniques() {
        return new HashSet<>(vehicules);
    }

    //  ÉTAPE 8 — Map<Long, List<Entretien>>

    public void ajouterEntretien(Entretien e) {
        Objects.requireNonNull(e, "Entretien requis");
        entretiensParVehiculeId
                .computeIfAbsent(e.getVehicule().getId(), k -> new ArrayList<>())
                .add(e);
    }

    public List<Entretien> getEntretiens(Long vehiculeId) {
        return entretiensParVehiculeId.getOrDefault(vehiculeId, Collections.emptyList());
    }


    //  ÉTAPE 12 — CRUD générique (conducteurs + locations)

    public void ajouterConducteur(Conducteur c)  { conducteurCrud.create(c); }
    public Optional<Conducteur> getConducteur(Long id) { return conducteurCrud.read(id); }
    public List<Conducteur> tousLesConducteurs()  { return conducteurCrud.findAll(); }

    public void demarrerLocation(Location l) {
        Objects.requireNonNull(l, "Location requise");
        l.getVehicule().setEtat(EtatVehicule.EN_LOCATION);
        locationCrud.create(l);
    }

    public void terminerLocation(Long locationId, LocalDate fin) {
        locationCrud.read(locationId).ifPresent(l -> {
            l.terminer(fin);
            l.getVehicule().setEtat(EtatVehicule.DISPONIBLE);
        });
    }

    public List<Location> toutesLesLocations() { return locationCrud.findAll(); }

     //  ÉTAPE 13 — Optional : 3 usages

    public String resumeVehicule(String immat) {
        // orElse
        return rechercher(immat)
                .map(Vehicule::afficher)
                .orElse("Véhicule introuvable : " + immat);
    }

    public Vehicule vehiculeOuErreur(Long id) {
        // orElseThrow
        return rechercherParId(id)
                .orElseThrow(() -> new NoSuchElementException("Aucun véhicule avec l'id : " + id));
    }

    public void afficherSiPresent(String immat) {
        // ifPresent
        rechercher(immat).ifPresent(v -> System.out.println("  Trouvé : " + v.afficher()));
    }

    //  ÉTAPE 14 — record LigneRapport

    public List<LigneRapport> genererRapport() {
        return vehicules.stream()
                .map(v -> new LigneRapport(
                        v.getImmatriculation(),
                        v.getMarque(),
                        v.getEtat(),
                        v.getKilometrage()))
                .collect(Collectors.toList());
    }

     //  ÉTAPE 15 — liste "à réviser" via lambda combinée

    public List<Vehicule> vehiculesAReviser(Testable<Vehicule> regle) {
        return vehicules.stream()
                .filter(regle::tester)
                .collect(Collectors.toList());
    }

    //  ÉTAPE 9 — Streams (1)

    public List<Vehicule> vehiculesDisponibles() {
        return vehicules.stream()
                .filter(v -> v.getEtat() == EtatVehicule.DISPONIBLE)
                .collect(Collectors.toList());
    }

    public List<String> immatriculationsTriees() {
        return vehicules.stream()
                .map(Vehicule::getImmatriculation)
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Vehicule> top3Kilometrage() {
        return vehicules.stream()
                .sorted(Comparator.comparingInt(Vehicule::getKilometrage).reversed())
                .limit(3)
                .collect(Collectors.toList());
    }

    //  ÉTAPE 10 — Streams (2) : stats

    public double kilometrageMoyen() {
        return vehicules.stream()
                .mapToInt(Vehicule::getKilometrage)
                .average()
                .orElse(0.0);
    }

    public Map<EtatVehicule, Long> nombreParEtat() {
        return vehicules.stream()
                .collect(Collectors.groupingBy(Vehicule::getEtat, Collectors.counting()));
    }

    public Map<Long, Integer> coutEntretiensParVehicule() {
        return entretiensParVehiculeId.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().stream().mapToInt(Entretien::getCout).sum()
                ));
    }

    //  MÉTHODES LAMBDAS MANUELLES (étapes 1-5)

    public List<Vehicule> filtrerVehicules(List<Vehicule> src, Testable<Vehicule> regle) {
        List<Vehicule> res = new ArrayList<>();
        for (Vehicule v : src) { if (regle.tester(v)) res.add(v); }
        return res;
    }

    public <R> List<R> mapperVehicules(List<Vehicule> src, Transformable<Vehicule, R> f) {
        List<R> res = new ArrayList<>();
        for (Vehicule v : src) res.add(f.transformer(v));
        return res;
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
