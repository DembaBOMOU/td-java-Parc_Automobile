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

        ParcAutoService service = new ParcAutoService();


        Vehicule v1 = new Vehicule(1L, "DK-1234-AB", "Peugeot", 2018,  85_000, EtatVehicule.DISPONIBLE);
        Vehicule v2 = new Vehicule(2L, "DK-5678-CD", "Renault", 2015, 130_000, EtatVehicule.EN_PANNE);
        Vehicule v3 = new Vehicule(3L, "DK-9101-EF", "Toyota",  2021,  42_000, EtatVehicule.DISPONIBLE);
        Vehicule v4 = new Vehicule(4L, "DK-1121-GH", "Hyundai", 2013, 175_000, EtatVehicule.DISPONIBLE);

        Conducteur c1 = new Conducteur(1L, "Amadou Diallo", "B-2019-00123");
        Conducteur c2 = new Conducteur(2L, "Fatou Mbaye",   "A-2021-00456");

        Entretien e1 = new Entretien(1L, v2, LocalDate.of(2024, 3, 10), "Remplacement moteur", 450_000);
        Entretien e2 = new Entretien(2L, v4, LocalDate.of(2024, 6,  5), "Vidange + filtres",    35_000);
        Entretien e3 = new Entretien(3L, v2, LocalDate.of(2024, 8, 20), "Freins",               80_000);

        // Étape 11 : abstraction — afficher() sur liste d'Entite

        System.out.println("--- ÉTAPE 11 : afficher() sur liste d'Entite ---");
        List<Entite> entites = new ArrayList<>(Arrays.asList(v1, v2, c1, c2));
        entites.forEach(e -> System.out.println("  " + e.afficher()));

        // ── Étape 12 : CRUD générique

        System.out.println("\n--- ÉTAPE 12 : CRUD générique ---");
        service.ajouterVehicule(v1);
        service.ajouterVehicule(v2);
        service.ajouterVehicule(v3);
        service.ajouterVehicule(v4);
        service.ajouterConducteur(c1);
        service.ajouterConducteur(c2);

        System.out.println("Tous les véhicules (" + service.getVehicules().size() + ") :");
        service.getVehicules().forEach(v -> System.out.println("  " + v.afficher()));

        System.out.println("Tentative d'ajout doublon DK-1234-AB :");
        try {
            service.ajouterVehicule(new Vehicule(99L, "DK-1234-AB", "Ford", 2020, 5_000, EtatVehicule.DISPONIBLE));
        } catch (IllegalArgumentException ex) {
            System.out.println("  Refusé → " + ex.getMessage());
        }

        System.out.println("Suppression DK-5678-CD :");
        service.supprimerVehicule("DK-5678-CD");
        System.out.println("  Véhicules restants : " + service.getVehicules().size());
        service.ajouterVehicule(v2); // on remet v2

        // ── Étape 13 : Optional

        System.out.println("\n--- ÉTAPE 13 : Optional ---");

        // orElse
        System.out.println("orElse — recherche DK-9999-XX (inexistant) :");
        System.out.println("  " + service.resumeVehicule("DK-9999-XX"));

        // orElseThrow
        System.out.println("orElseThrow — vehiculeOuErreur(1L) :");
        System.out.println("  " + service.vehiculeOuErreur(1L).afficher());

        // ifPresent
        System.out.println("ifPresent — afficherSiPresent DK-1234-AB :");
        service.afficherSiPresent("DK-1234-AB");

        // ── Locations

        System.out.println("\n--- LOCATIONS ---");
        Location l1 = new Location(1L, v3, c1, LocalDate.of(2025, 1, 10), 25_000);
        Location l2 = new Location(2L, v1, c2, LocalDate.of(2025, 2,  1), 20_000);

        service.demarrerLocation(l1);
        service.demarrerLocation(l2);
        System.out.println("Après démarrage locations :");
        System.out.println("  v3 état : " + v3.getEtat());
        System.out.println("  v1 état : " + v1.getEtat());

        service.terminerLocation(1L, LocalDate.of(2025, 1, 20));
        System.out.println("Après fin location #1 :");
        System.out.println("  v3 état : " + v3.getEtat());
        service.toutesLesLocations().forEach(l -> System.out.println("  " + l.afficher()));

        //  Entretiens

        service.ajouterEntretien(e1);
        service.ajouterEntretien(e2);
        service.ajouterEntretien(e3);

        //  Étape 9 : Streams

        System.out.println("\n--- ÉTAPE 9 : Streams ---");
        System.out.println("Disponibles :");
        service.vehiculesDisponibles().forEach(v -> System.out.println("  " + v.getImmatriculation()));
        System.out.println("Immatriculations triées :");
        service.immatriculationsTriees().forEach(i -> System.out.println("  " + i));
        System.out.println("Top 3 km :");
        service.top3Kilometrage().forEach(v -> System.out.println("  " + v.getImmatriculation() + " → " + v.getKilometrage() + " km"));

        //  Étape 10 : Stats

        System.out.println("\n--- ÉTAPE 10 : Stats ---");
        System.out.println("Km moyen : " + service.kilometrageMoyen() + " km");
        System.out.println("Par état :");
        service.nombreParEtat().forEach((etat, nb) -> System.out.println("  " + etat + " → " + nb));
        System.out.println("Coûts entretiens par véhicule :");
        service.coutEntretiensParVehicule().forEach((id, total) -> System.out.println("  #" + id + " → " + total + " FCFA"));

        //  Étape 14 : Rapport record

        System.out.println("\n--- ÉTAPE 14 : Rapport LigneRapport ---");
        service.genererRapport().forEach(l -> System.out.println("  " + l.afficher()));

        // ── Étape 15 : liste à réviser (lambda combinée) ──────────────

        System.out.println("\n--- ÉTAPE 15 : Véhicules à réviser ---");
        int anneeActuelle = LocalDate.now().getYear();
        int seuilKm  = 80_000;
        int seuilAge = 8;
        Testable<Vehicule> regleRevision =
                v -> v.getKilometrage() > seuilKm || (anneeActuelle - v.getAnnee()) > seuilAge;

        service.vehiculesAReviser(regleRevision)
               .forEach(v -> System.out.println("  → " + v.getImmatriculation()
                       + " km=" + v.getKilometrage()
                       + " âge=" + (anneeActuelle - v.getAnnee()) + " ans"));

        //  Étapes 1-5 : lambdas

        List<Vehicule> flotte = new ArrayList<>(service.getVehicules());

        System.out.println("\n--- #1 — Véhicule disponible ? ---");
        Testable<Vehicule> estDisponible = v -> v.getEtat() == EtatVehicule.DISPONIBLE;
        service.filtrerVehicules(flotte, estDisponible)
               .forEach(v -> System.out.println("✔ " + v.getImmatriculation()));

        System.out.println("\n--- #2 — Véhicule en panne ? ---");
        Testable<Vehicule> estEnPanne = v -> v.getEtat() == EtatVehicule.EN_PANNE;
        service.filtrerVehicules(flotte, estEnPanne)
               .forEach(v -> System.out.println("⚠ " + v.getImmatriculation()));

        System.out.println("\n--- #3 — Kilométrage > 100 000 km ? ---");
        int seuilKm3 = 100_000;
        Testable<Vehicule> kmEleve = v -> v.getKilometrage() > seuilKm3;
        service.filtrerVehicules(flotte, kmEleve)
               .forEach(v -> System.out.println(v.getImmatriculation() + " → " + v.getKilometrage() + " km"));

        System.out.println("\n--- #4 — Véhicule à réviser ? (km > 80 000 OU année < 2016) ---");
        int seuilKmRev = 80_000;
        int seuilAnnee = 2016;
        Testable<Vehicule> aReviser = v -> v.getKilometrage() > seuilKmRev || v.getAnnee() < seuilAnnee;
        List<Vehicule> aReviserListe = service.filtrerVehicules(flotte, aReviser);
        aReviserListe.forEach(v -> System.out.println(
                v.getImmatriculation() + "  km=" + v.getKilometrage() + "  année=" + v.getAnnee()));

        System.out.println("\n--- #5 — Conducteur autorisé ? ---");
        Testable<Conducteur> estAutorise = c -> c.getPermis().startsWith("B");
        System.out.println(c1.getNom() + " → " + (estAutorise.tester(c1) ? "AUTORISÉ ✔" : "REFUSÉ ✘"));
        System.out.println(c2.getNom() + " → " + (estAutorise.tester(c2) ? "AUTORISÉ ✔" : "REFUSÉ ✘"));

        System.out.println("\n--- #6 — Résumé véhicule ---");
        Transformable<Vehicule, String> resume = v -> v.afficher();
        service.mapperVehicules(flotte, resume).forEach(System.out::println);

        System.out.println("\n--- #7 — Extraire immatriculation ---");
        Transformable<Vehicule, String> extraireImmat = v -> v.getImmatriculation();
        service.mapperVehicules(flotte, extraireImmat).forEach(System.out::println);

        System.out.println("\n--- #8 — Calculer âge ---");
        Transformable<Vehicule, Integer> calculerAge = v -> anneeActuelle - v.getAnnee();
        List<Integer> ages = service.mapperVehicules(flotte, calculerAge);
        for (int i = 0; i < flotte.size(); i++)
            System.out.println(flotte.get(i).getImmatriculation() + " → " + ages.get(i) + " an(s)");

        System.out.println("\n--- #9 — Coût total entretien ---");
        int taxeFixe = 5_000;
        Transformable<Entretien, Integer> coutTotal = e -> e.getCout() + taxeFixe;
        System.out.println(e1.afficher() + " → total : " + coutTotal.transformer(e1) + " FCFA");
        System.out.println(e2.afficher() + " → total : " + coutTotal.transformer(e2) + " FCFA");

        System.out.println("\n--- #10 — Marquer à réviser → EN_REVISION ---");
        Actionnable<Vehicule> marquerRevision = v -> v.setEtat(EtatVehicule.EN_REVISION);
        service.appliquerSurVehicules(aReviserListe, marquerRevision);
        aReviserListe.forEach(v -> System.out.println(v.getImmatriculation() + " → " + v.getEtat()));

        System.out.println("\n--- #11 — Augmenter km de 500 ---");
        int ajoutKm = 500;
        Actionnable<Vehicule> augmenterKm = v -> v.setKilometrage(v.getKilometrage() + ajoutKm);
        service.appliquerSurVehicules(flotte, augmenterKm);
        flotte.forEach(v -> System.out.println(v.getImmatriculation() + " → " + v.getKilometrage() + " km"));

        System.out.println("\n--- #12 — Terminer location l2 ---");
        service.terminerLocation(2L, LocalDate.now());
        service.toutesLesLocations().forEach(l -> System.out.println("  " + l.afficher()));

        System.out.println("\n--- #13 — Trier par km ---");
        Ordonnable<Vehicule> parKm = (a, b) -> Integer.compare(a.getKilometrage(), b.getKilometrage());
        service.trierVehicules(flotte, parKm);
        flotte.forEach(v -> System.out.println(v.getKilometrage() + " km → " + v.getImmatriculation()));

        System.out.println("\n--- #14 — Trier par immatriculation ---");
        Ordonnable<Vehicule> parImmat = (a, b) -> a.getImmatriculation().compareTo(b.getImmatriculation());
        service.trierVehicules(flotte, parImmat);
        flotte.forEach(v -> System.out.println(v.getImmatriculation()));
    }
}
