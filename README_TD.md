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

### Étape 6 — Quel problème résout `Map` que `List` ne résout pas bien ?

`Map` résout la **recherche par clé en O(1)**. Avec une `List`, il faut parcourir
tous les éléments pour trouver une immatriculation — c'est O(n).
Quand le parc grandit (100, 1000 véhicules), la différence devient critique.
La `Map<String, Vehicule>` permet de trouver instantanément un véhicule
par son immatriculation sans boucle.

### Étape 7 — Pourquoi un `HashSet` dépend de `hashCode` autant que de `equals` ?

`HashSet` appelle d'abord `hashCode()` pour trouver le bon "casier" (bucket),
puis `equals()` pour vérifier si l'objet est déjà présent dans ce casier.
Sans `hashCode()` cohérent, deux objets identiques peuvent finir dans des casiers
différents et le doublon passe inaperçu. Les deux méthodes doivent être
**toujours cohérentes** : si `a.equals(b)` est vrai, alors `a.hashCode() == b.hashCode()` doit l'être aussi.

### Étape 8 — Pourquoi retourne-t-on une liste vide plutôt que `null` ?

Retourner `null` force l'appelant à vérifier `if (liste != null)` avant chaque usage,
ce qui génère des `NullPointerException` si on oublie. Une liste vide est
**toujours utilisable** : `.forEach()`, `.size()`, `.isEmpty()` fonctionnent sans
vérification préalable. C'est le principe "retourner un objet neutre plutôt que rien".

### Étape 9 — Quel est l'intérêt de séparer "source → opérations → résultat" dans un pipeline Stream ?

Chaque étape est **indépendante et composable** : on peut ajouter, retirer ou
réordonner une opération sans toucher aux autres. Le code se lit comme une phrase :
*"prends les véhicules → garde ceux disponibles → collecte"*.
Les opérations intermédiaires sont aussi **paresseuses** (lazy) : elles ne s'exécutent
que quand l'opération terminale est appelée, ce qui évite les calculs inutiles.

### Étape 10 — Pourquoi `groupingBy` est souvent plus lisible qu'une Map construite à la main ?

Construire une `Map` à la main nécessite de gérer soi-même l'initialisation des valeurs,
les vérifications `containsKey`, et l'accumulation — c'est verbeux et source d'erreurs.
`groupingBy` exprime directement l'intention (*"regroupe par état"*) en une seule ligne,
sans logique de plomberie. Le code dit **quoi faire**, pas **comment le faire**.
