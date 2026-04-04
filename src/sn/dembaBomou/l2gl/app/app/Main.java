package sn.dembaBomou.l2gl.app.app;

import sn.dembaBomou.l2gl.app.model.*;
import sn.dembaBomou.l2gl.app.service.ParcAutoService;

import java.time.LocalDate;
import java.util.*;

/*
   LES 14 COMPORTEMENTS — LISTE STRUCTURÉE

   A — TESTS (retournent boolean)
   1.  Véhicule disponible ?       → Vérifie si l'état du véhicule est DISPONIBLE
   2.  Véhicule en panne ?         → Vérifie si l'état du véhicule est EN_PANNE
   3.  Kilométrage > seuil ?       → Vérifie si le kilométrage dépasse un seuil donné
   4.  Véhicule à réviser ?        → Vrai si km > seuilKm OU si l'année < seuilAnnée
   5.  Conducteur autorisé ?       → Vérifie si le numéro de permis commence par 'B'

   B — TRANSFORMATIONS (retournent une valeur)
   6.  Résumé véhicule             → Retourne une String avec les infos principales du véhicule
   7.  Extraire immatriculation    → Retourne uniquement la plaque d'immatriculation (String)
   8.  Calculer âge du véhicule    → Retourne l'âge en années (annéeActuelle - annéeVéhicule)
   9.  Coût total d'un entretien   → Retourne le coût de base + une taxe fixe (int)

   C — ACTIONS (ne retournent rien)
   10. Marquer véhicule en révision → Change l'état du véhicule à EN_REVISION
   11. Augmenter kilométrage de X   → Ajoute X kilomètres au compteur du véhicule
   12. Terminer une location        → Enregistre la date de fin de la location

   D — COMPARAISON / TRI
   13. Comparer par kilométrage     → Retourne l'ordre croissant selon le compteur km
   14. Comparer par immatriculation → Retourne l'ordre alphabétique selon la plaque

   Mini-conclusion :
   Séparer les comportements en 4 catégories (test, transformation,
   action, comparaison) permet de choisir directement la bonne
   interface fonctionnelle Java : Predicate, Function, Consumer
   ou Comparator — chacune ayant une signature précise et cohérente
   avec l'intention du comportement.
*/

public class Main {

    public static void main(String[] args) {

        // ── Données de test ───────────────────────────────────────────

        Vehicule v1 = new Vehicule(1L, "DK-1234-AB", "Peugeot", 2018,  85_000, EtatVehicule.DISPONIBLE);
        Vehicule v2 = new Vehicule(2L, "DK-5678-CD", "Renault", 2015, 130_000, EtatVehicule.EN_PANNE);
        Vehicule v3 = new Vehicule(3L, "DK-9101-EF", "Toyota",  2021,  42_000, EtatVehicule.EN_LOCATION);
        Vehicule v4 = new Vehicule(4L, "DK-1121-GH", "Hyundai", 2013, 175_000, EtatVehicule.DISPONIBLE);

        Conducteur c1 = new Conducteur(1L, "Amadou Diallo", "B-2019-00123");
        Conducteur c2 = new Conducteur(2L, "Fatou Mbaye",   "A-2021-00456");

        Entretien e1 = new Entretien(1L, v2, LocalDate.of(2024, 3, 10), "Remplacement moteur", 450_000);
        Entretien e2 = new Entretien(2L, v4, LocalDate.of(2024, 6,  5), "Vidange + filtres",    35_000);
        Entretien e3 = new Entretien(3L, v2, LocalDate.of(2024, 8, 20), "Freins",               80_000);

        Location  l1 = new Location(1L, v3, c1, LocalDate.of(2024, 11, 1), 25_000);

        ParcAutoService service = new ParcAutoService();

        // ── Étape 6 : ajout dans List + Map ──────────────────────────

        System.out.println("--- ÉTAPE 6 : List + Map ---");
        service.ajouterVehicule(v1);
        service.ajouterVehicule(v2);
        service.ajouterVehicule(v3);
        service.ajouterVehicule(v4);

        System.out.println("Flotte après ajout (" + service.getVehicules().size() + " véhicules) :");
        service.getVehicules().forEach(v -> System.out.println("  " + v.afficher()));

        System.out.println("\nRecherche DK-5678-CD :");
        service.rechercher("DK-5678-CD")
               .ifPresentOrElse(
                   v -> System.out.println("  Trouvé : " + v.afficher()),
                   ()  -> System.out.println("  Non trouvé")
               );

        System.out.println("\nSuppression DK-9101-EF puis recherche :");
        service.supprimerVehicule("DK-9101-EF");
        service.rechercher("DK-9101-EF")
               .ifPresentOrElse(
                   v -> System.out.println("  Trouvé : " + v.afficher()),
                   ()  -> System.out.println("  Non trouvé (supprimé)")
               );

        // On remet v3 pour la suite
        service.ajouterVehicule(v3);

        // ── Étape 7 : Set + doublon ───────────────────────────────────

        System.out.println("\n--- ÉTAPE 7 : Set + unicité ---");
        System.out.println("vehiculesUniques() : " + service.vehiculesUniques().size() + " éléments");

        System.out.println("Tentative d'ajout d'un doublon (même immat DK-1234-AB) :");
        try {
            Vehicule doublon = new Vehicule(99L, "DK-1234-AB", "Ford", 2020, 10_000, EtatVehicule.DISPONIBLE);
            service.ajouterVehicule(doublon);
        } catch (IllegalArgumentException ex) {
            System.out.println("  Refusé → " + ex.getMessage());
        }

        // ── Étape 8 : Map<Long, List<Entretien>> ─────────────────────

        System.out.println("\n--- ÉTAPE 8 : Entretiens par véhicule ---");
        service.ajouterEntretien(e1);
        service.ajouterEntretien(e2);
        service.ajouterEntretien(e3);

        System.out.println("Entretiens de v2 (id=2) :");
        service.getEntretiens(2L).forEach(e -> System.out.println("  " + e.afficher()));

        System.out.println("Entretiens de v1 (id=1, aucun) :");
        System.out.println("  Liste vide ? " + service.getEntretiens(1L).isEmpty());

        // ── Étape 9 : Streams ─────────────────────────────────────────

        System.out.println("\n--- ÉTAPE 9 : Streams ---");

        System.out.println("Véhicules disponibles :");
        service.vehiculesDisponibles()
               .forEach(v -> System.out.println("  " + v.getImmatriculation()));

        System.out.println("Immatriculations triées :");
        service.immatriculationsTriees()
               .forEach(i -> System.out.println("  " + i));

        System.out.println("Top 3 kilométrage :");
        service.top3Kilometrage()
               .forEach(v -> System.out.println("  " + v.getImmatriculation() + " → " + v.getKilometrage() + " km"));

        // ── Étape 10 : Stats ──────────────────────────────────────────

        System.out.println("\n--- ÉTAPE 10 : Statistiques ---");

        System.out.println("Kilométrage moyen : " + service.kilometrageMoyen() + " km");

        System.out.println("Nombre par état :");
        service.nombreParEtat()
               .forEach((etat, nb) -> System.out.println("  " + etat + " → " + nb));

        System.out.println("Coût total entretiens par véhicule (id) :");
        service.coutEntretiensParVehicule()
               .forEach((id, total) -> System.out.println("  Véhicule #" + id + " → " + total + " FCFA"));

        // ── Étapes 1-5 : lambdas ──────────────────────────────────────

        List<Vehicule> flotte = new ArrayList<>(service.getVehicules());

        System.out.println("\n--- #1 — Véhicule disponible ? ---");
        Testable<Vehicule> estDisponible = v -> v.getEtat() == EtatVehicule.DISPONIBLE;
        service.filtrerVehicules(flotte, estDisponible)
               .forEach(v -> System.out.println("✔ " + v.getImmatriculation()));

        System.out.println("\n--- #2 — Véhicule en panne ? ---");
        Testable<Vehicule> estEnPanne = v -> v.getEtat() == EtatVehicule.EN_PANNE;
        service.filtrerVehicules(flotte, estEnPanne)
               .forEach(v -> System.out.println("⚠ " + v.getImmatriculation()));

        System.out.println("\n--- #3 — Kilométrage > seuil ? (seuil = 100 000 km) ---");
        int seuilKm = 100_000;
        Testable<Vehicule> kmEleve = v -> v.getKilometrage() > seuilKm;
        service.filtrerVehicules(flotte, kmEleve)
               .forEach(v -> System.out.println(v.getImmatriculation() + " → " + v.getKilometrage() + " km"));

        System.out.println("\n--- #4 — Véhicule à réviser ? (km > 80 000 OU année < 2016) ---");
        int seuilKmRev = 80_000;
        int seuilAnnee = 2016;
        Testable<Vehicule> aReviser = v -> v.getKilometrage() > seuilKmRev || v.getAnnee() < seuilAnnee;
        List<Vehicule> aReviserListe = service.filtrerVehicules(flotte, aReviser);
        aReviserListe.forEach(v -> System.out.println(
                v.getImmatriculation() + "  km=" + v.getKilometrage() + "  année=" + v.getAnnee()));

        System.out.println("\n--- #5 — Conducteur autorisé ? (permis commence par 'B') ---");
        Testable<Conducteur> estAutorise = c -> c.getPermis().startsWith("B");
        System.out.println(c1.getNom() + " → " + (estAutorise.tester(c1) ? "AUTORISÉ ✔" : "REFUSÉ ✘"));
        System.out.println(c2.getNom() + " → " + (estAutorise.tester(c2) ? "AUTORISÉ ✔" : "REFUSÉ ✘"));

        System.out.println("\n--- #6 — Résumé véhicule (String) ---");
        Transformable<Vehicule, String> resume = v -> v.afficher();
        service.mapperVehicules(flotte, resume).forEach(System.out::println);

        System.out.println("\n--- #7 — Extraire immatriculation (String) ---");
        Transformable<Vehicule, String> extraireImmat = v -> v.getImmatriculation();
        service.mapperVehicules(flotte, extraireImmat).forEach(System.out::println);

        System.out.println("\n--- #8 — Calculer âge du véhicule (int) ---");
        int anneeActuelle = LocalDate.now().getYear();
        Transformable<Vehicule, Integer> calculerAge = v -> anneeActuelle - v.getAnnee();
        List<Integer> ages = service.mapperVehicules(flotte, calculerAge);
        for (int i = 0; i < flotte.size(); i++) {
            System.out.println(flotte.get(i).getImmatriculation() + " → " + ages.get(i) + " an(s)");
        }

        System.out.println("\n--- #9 — Coût total entretien (coût + taxe fixe 5 000 FCFA) ---");
        int taxeFixe = 5_000;
        Transformable<Entretien, Integer> coutTotal = e -> e.getCout() + taxeFixe;
        System.out.println(e1.afficher() + "  →  total : " + coutTotal.transformer(e1) + " FCFA");
        System.out.println(e2.afficher() + "  →  total : " + coutTotal.transformer(e2) + " FCFA");

        System.out.println("\n--- #10 — Marquer les véhicules à réviser → EN_REVISION ---");
        Actionnable<Vehicule> marquerRevision = v -> v.setEtat(EtatVehicule.EN_REVISION);
        service.appliquerSurVehicules(aReviserListe, marquerRevision);
        aReviserListe.forEach(v -> System.out.println(v.getImmatriculation() + " → " + v.getEtat()));

        System.out.println("\n--- #11 — Augmenter kilométrage de toute la flotte de 500 km ---");
        int ajoutKm = 500;
        Actionnable<Vehicule> augmenterKm = v -> v.setKilometrage(v.getKilometrage() + ajoutKm);
        service.appliquerSurVehicules(flotte, augmenterKm);
        flotte.forEach(v -> System.out.println(v.getImmatriculation() + " → " + v.getKilometrage() + " km"));

        System.out.println("\n--- #12 — Terminer la location (dateFin = aujourd'hui) ---");
        Actionnable<Location> terminerLocation = loc -> loc.terminer(LocalDate.now());
        terminerLocation.agir(l1);
        System.out.println(l1.afficher());

        System.out.println("\n--- #13 — Trier la flotte par kilométrage (ordre croissant) ---");
        Ordonnable<Vehicule> parKm = (a, b) -> Integer.compare(a.getKilometrage(), b.getKilometrage());
        service.trierVehicules(flotte, parKm);
        flotte.forEach(v -> System.out.println(v.getKilometrage() + " km → " + v.getImmatriculation()));

        System.out.println("\n--- #14 — Trier la flotte par immatriculation (ordre alphabétique) ---");
        Ordonnable<Vehicule> parImmat = (a, b) -> a.getImmatriculation().compareTo(b.getImmatriculation());
        service.trierVehicules(flotte, parImmat);
        flotte.forEach(v -> System.out.println(v.getImmatriculation()));
    }
}
