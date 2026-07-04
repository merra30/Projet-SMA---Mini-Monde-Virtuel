# **ReadMe Projet SMA – Groupe 7**

**Auteure : Abdelaziz Nawelle — 22301791**
**Travail effectué : Développement de l’algorithme A***

Ce document retrace l’évolution, la théorie et les choix d’implémentation de l’algorithme A* utilisé dans le projet SMA.

---

## **1. Théorie de l’algorithme A***

*(03/10/2025)*

L’algorithme A* repose sur l’évaluation d’un coût total :

[
f(n) = g(n) + h(n)
]

* **g(n)** : coût réel du chemin parcouru
* **h(n)** : heuristique estimant la distance restante (Manhattan ou Euclidienne)
* **f(n)** : estimation globale du chemin le plus prometteur

A* explore toujours en priorité le nœud possédant le **f minimal**, garantissant un chemin optimal lorsque l’heuristique est admissible.

---

## **2. Première implémentation : A* sur grille discrète**

*(05/10/2025)*

Le premier prototype fonctionnait sur une grille 2D (0 = libre, 1 = obstacle) avec déplacements en 4 directions.
Cette version est codée dans le fichier **NA_00_astar.py** .

Caractéristiques principales :

* Gestion des voisins N/S/E/O
* Utilisation d’une distance de Manhattan
* File de priorité `heapq` pour extraire le meilleur f
* Ensemble `visited` pour éviter les répétitions
* Retour du chemin complet une fois la cible atteinte

Cette version a servi de base pour tester les déplacements des agents et valider le comportement global.

---

## **3. Passage à l’espace continu : A* réaliste**

*(10/10/2025 → 7/12/2025)*

L’environnement final n’étant **pas une grille**, une version continue de l’algorithme a été développée.
La version retenue est `astar_continu`, située dans **NA_02_astar_final.py**.

### **Éléments clés de l’implémentation continue**

* Positions représentées en float

* Déplacements par pas fixes (step = 0.5)

* Génération de 24 directions (tous les 15°)

* Distance euclidienne comme heuristique

* Mémoire interne influençant le coût (évite les retours inutiles)

* Vérification des obstacles via l’environnement avec env.is_obstacle(x, y)
(ancien système is_free supprimé après intégration de la map du SMA)

### **Ancienne gestion des obstacles : `is_free`**

Dans une version intermédiaire, j’avais implémenté une fonction interne `is_free(x, y)` qui vérifiait qu’une position candidate ne se trouvait pas trop proche d’un obstacle.
Cette fonction utilisait un **rayon d’exclusion (`obstacle_radius`)** pour empêcher l’agent de passer trop près des bâtiments.

Elle fonctionnait tant que les obstacles étaient définis comme une **liste de coordonnées**.

### **Modification finale : remplacement de `is_free` par `env.is_obstacle`**

Une fois la **map du SMA** finalisée par mes camarades, les obstacles ne sont plus fournis sous forme d’une simple liste :
ils sont intégrés directement dans l’environnement, qui possède sa propre méthode de collision :

```python
env.is_obstacle(x, y)
```


## **4. Nettoyage du projet : retrait des versions intermédiaires**

Le fichier NA_03_astar_exploration.py correspondait à une version test expérimentale, non conservée dans le produit final.
De même, la fonction interne is_free, utilisée dans les premières versions de l’A* continu, a été retirée lorsque la map complète du SMA a fourni sa propre méthode de détection des obstacles (env.is_obstacle).

---

## **5. Correction et amélioration du Multi-Threading**

*(Ajout demandé)*

Dans la version précédente du SMA, la synchronisation des agents reposait sur des `time.sleep()` répétés, ce qui créait :

* un **attente passive** inutile,
* une **perte de performance** lorsque le nombre d’agents augmentait,
* un comportement imprécis car un agent pouvait parfois se retrouver "en avance" ou "en retard" selon la durée du `sleep`.

La méthode `tour_complet` a été réécrite pour devenir une véritable **barrière de synchronisation** :

```python
def tour_complet(self):
    """
    Rôle : Attend que tous les agents aient joué leur tour, effectue nettoyage/évaporation et réinitialise les flags.
    Données : utilise self.agents
    Préconditions : self.agents contient les threads Agent en cours d'exécution
    Résultat : retourne quand tous ont joué ; réinitialise a_joue à False pour le next tour
    """
    while not all(a.a_joue for a in self.agents):
        time.sleep(0.02)
    self.evaporate_pheromones(rate=0.92)
    for a in self.agents:
        a.a_joue = False
```

### **Ce qui a été corrigé**

* Les `time.sleep()` dispersés ont été remplacés par une **attente conditionnelle** sur les agents.
* L'attente n'est plus arbitraire : elle dépend réellement de l’état **a_joue** de chaque agent.
* Le cycle devient alors **déterministe et synchro**, conforme à ce qu'on attend d’un SMA multi-threadé.
* La méthode agit maintenant comme un **point de rendez-vous** pour les agents avant de passer au tour suivant.

Cette correction améliore la fluidité générale de la simulation et garantit que les agents avancent ensemble, tour par tour.

---

## **6. Utilisation finale dans le SMA**

Les agents "Habitants" utilisent l’A* continu pour se rendre vers :

* leur domicile (repos)

* les commerces

* le parc

À chaque déplacement, l’algorithme :

* interroge la map du SMA via env.is_obstacle(x, y) pour connaître les obstacles réels,

* calcule un chemin continu adapté à la topologie de la ville,

* ajuste localement la trajectoire grâce à la mémoire interne,

* met à jour la position de manière fluide et réaliste.

---

## **Résumé global des apports**

| Date        | Modification                                                          |
| ----------- | --------------------------------------------------------------------- |
| 03/10       | Théorie + première version A* sur grille                              |
| 05/10       | Implémentation sur grille discrète                                    |
| 10/10–20/11 | Passage à A* continu + directions multiples + mémoire interne         |
| 24/10       | Correction du multi-threading                                         |
| 08/11       | Conception de `is_free` (gestion distance obstacles)                  |
| 07/12       | Intégration avec la map → remplacement de `is_free` par `is_obstacle` |

