# TD Projet — Gestion d'un parc automobile

## Interfaces fonctionnelles \& Lambdas

## 

## Tableau : Comportement → Groupe → Signature

|#|Comportement|Groupe|Signature pressentie|
|-|-|-|-|
|1|Véhicule disponible ?|1 objet → boolean|`Vehicule -> boolean`|
|2|Véhicule en panne ?|1 objet → boolean|`Vehicule -> boolean`|
|3|Kilométrage > seuil ?|1 objet → boolean|`Vehicule -> boolean` (ou `(Vehicule, int) -> boolean`)|
|4|Véhicule à réviser ?|1 objet → boolean|`Vehicule -> boolean` (ou `(Vehicule, int) -> boolean`)|
|5|Conducteur autorisé ?|1 objet → boolean|`Conducteur -> boolean`|
|6|Résumé véhicule|1 objet → valeur|`Vehicule -> String`|
|7|Extraire immatriculation|1 objet → valeur|`Vehicule -> String`|
|8|Calculer âge véhicule|1 objet → valeur|`Vehicule -> int`|
|9|Coût entretien|1 objet → valeur|`Entretien -> int` (ou `(int, int) -> int`)|
|10|Marquer en révision|1 objet → void|`Vehicule -> void`|
|11|Augmenter kilométrage|1 objet → void|`(Vehicule, int) -> void`|
|12|Terminer location|1 objet → void|`Location -> void`|
|13|Comparer par km|2 objets → int|`(Vehicule, Vehicule) -> int`|
|14|Comparer par immatriculation|2 objets → int|`(Vehicule, Vehicule) -> int`|

\---

## Mini-conclusions

### \------------------



### Phase 1 — Pourquoi séparer test / transformation / action / comparaison ?

Séparer les comportements en quatre catégories permet de choisir immédiatement
l'interface fonctionnelle Java la mieux adaptée, chacune ayant une signature
précise et cohérente avec l'intention du comportement.

### Phase 2 — Pourquoi 14 comportements pour \~4 interfaces ?

Ce n'est pas le contenu qui change, mais le **type de résultat attendu**
(boolean, valeur, rien, ordre). Java fournit des interfaces génériques
(`Predicate`, `Function`, `Consumer`, `Comparator`) capables de représenter
un grand nombre de cas.

### Phase 3 — Que garantit `@FunctionalInterface` au compilateur ?

1. **Une seule méthode abstraite** — toute tentative d'en ajouter une deuxième provoque une erreur immédiate.
2. **Compatibilité lambda** — le compilateur sait quelle méthode une expression `x -> ...` doit implémenter.
3. **Contrat stable** — signal explicite que cette interface est conçue pour les lambdas.

### Phase 4 — Pourquoi les méthodes du service rendent le code réutilisable ?

Sans délégation, on recopie une boucle `for` pour chaque nouveau critère.
Avec délégation, la boucle est écrite **une seule fois** dans le service,
et seul le comportement (la lambda) change à chaque appel.
C'est le principe **Open/Closed** : fermé à la modification, ouvert à l'extension.

### Phase 4 — Quel comportement parmi les 14 t'a semblé le plus difficile à exprimer en lambda, et pourquoi ?

Les comportements #1, #2, #3 testent une seule condition simple. Le #4 en combine deux avec un ||, ce qui oblige à réfléchir à la structure logique de la lambda elle-même, pas juste à son type. Du coup pour moi le comportement 4 me semble plus difficile.

### Étape 11 — Pourquoi `afficher()` est abstraite au lieu d'être générique dans Entite ?

Une méthode générique dans `Entite` ne pourrait afficher que `l'id`, car c'est
le seul attribut connu à ce niveau. Chaque sous-classe (`Vehicule`, `Conducteur`...)
a des attributs différents qu'elle seule connaît. `abstract` **force** chaque
sous-classe à fournir sa propre implémentation — le compilateur refuse de
compiler si l'une l'oublie. C'est la garantie du contrat polymorphe.

### Étape 12 — Que permet le CRUD générique qu'un repo spécifique ne permet pas ?

Un `InMemoryCrud<T>` fonctionne pour `Vehicule`, `Conducteur`, `Location`...
sans réécrire la même logique trois fois. Un repo spécifique (`VehiculeRepo`)
duplique le code de stockage pour chaque type. Le générique respecte le
principe **DRY** (Don't Repeat Yourself) et tout nouveau type `extends Identifiable`
bénéficie automatiquement du CRUD.

### Étape 13 — En quoi Optional "force" le développeur à traiter le cas absent ?

Avec un retour `null`, le développeur peut oublier la vérification et obtenir
une `NullPointerException` à l'exécution. `Optional` rend l'absence **visible
dans la signature** : l'appelant est obligé de choisir entre `orElse`,
`orElseThrow`, `ifPresent` ou `map` — il ne peut pas ignorer le cas vide
sans le faire explicitement.

### Étape 14 — Pourquoi un record est adapté à un "objet de rapport" ?

Un rapport est une **donnée immuable** : on le génère, on le lit, on ne le modifie pas.
`record` génère automatiquement le constructeur, les getters, `equals`, `hashCode`
et `toString` — sans boilerplate. Il exprime clairement l'intention :
"cet objet n'est qu'un conteneur de données en lecture seule", ce qui est
exactement ce qu'on veut pour un DTO de reporting.

### Étape 15 — Quel choix rend le projet le plus "solide" ?

L'exemple le plus concret est la combinaison **enum + lambda + Optional** :
`EtatVehicule` empêche les fautes de frappe (`"DISPONIBLE"` vs `DISPONIBLE`),
`Testable<Vehicule>` permet d'exprimer n'importe quelle règle métier sans
modifier le service, et `Optional<Vehicule>` force à gérer l'absence d'un
véhicule. Ces trois choix ensemble rendent les bugs détectables **à la compilation**
plutôt qu'à l'exécution — c'est la définition d'un code solide.
