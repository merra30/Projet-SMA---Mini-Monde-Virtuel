
Nom : Abbassi Younes
Numéro d’étudiant : 22401320



## PROJET SMA — Simulation d’agents avec affichage JavaFX ##

DESCRIPTION GENERALE

Ce projet met en place une simulation multi-agents (SMA) en Python, dont les positions
sont transmises à une interface JavaFX pour un affichage graphique en temps réel.

Le système repose sur deux parties principales :

1. Python — simulation et calcul des trajectoires des agents via l’algorithme A*.
2. Java — affichage visuel des agents se déplaçant sur une carte via sockets TCP.



STRUCTURE DU PROJET

 Fichier : Rôle

agent.py                  -> Définit la classe Agent (déplacement, état, interaction, pathfinding)
environnement.py          -> Gère la grille, les obstacles, les lieux et les agents
a_star.py                 -> Implémente l’algorithme A* pour calculer le meilleur chemin
socket_serveur_thread.py  -> Sert de serveur TCP envoyant les positions des agents au client Java
ClientThread.java         -> Côté Java : reçoit les positions et met à jour l’affichage
fenetreSimul.java         -> Interface graphique JavaFX affichant les agents sur la fenêtre



FONCTIONNEMENT GLOBAL

Simulation Python
↓
Thread SocketServer  <---->  Socket Client JavaFX
↓                             ↓
Calcul des chemins         Affichage en temps réel
↓                             ↓
Envoi des positions        Mouvements visibles



PROBLEMES RENCONTRES ET SOLUTIONS

1. Agents immobiles



Problème :
Les agents ne bougeaient pas malgré la simulation.

Causes :

* Destination trop proche, donc chemin A* trop court.
* Pas (step) trop grand dans A*, peu ou pas de points intermédiaires.

Solutions :

* Forcer une destination éloignée d’au moins 2 à 3 unités.
* Diminuer step dans A* (par exemple 0.5 → 0.2 ou 0.1).
* Ajouter des affichages (print) dans run() pour vérifier les déplacements.



2. Problème de sockets / affichage JavaFX



Problème :
Les agents ne s’affichaient pas ou les positions ne se mettaient pas à jour.

Causes :

* Le client JavaFX tentait de lire avant que le serveur Python n’ait créé les agents.
* La fonction startDemo() perturbait les tests avec le serveur réel.

Solutions :

* Supprimer ou ignorer startDemo() lors des tests réels.
* Ajouter un délai (Thread.sleep(200)) dans ClientThread.java avant la lecture.
* Vérifier la conversion coordonnées Python → pixels JavaFX (grille 15x10 → 960x640).



3. Path A* et paramètre step



Problème :
Même avec step=0.5, les agents se déplaçaient très peu.

Solution :

* Diminuer step à 0.2 pour un chemin plus détaillé.
* Vérifier la longueur du path et les positions à chaque tick.



4. Affichage JavaFX



Problème :
Les cercles s’affichaient mais ne bougeaient pas.

Cause :
Les positions envoyées par le serveur Python restaient presque constantes.

Solution :

* Corriger le calcul du chemin côté Python (A*).
* S’assurer que la méthode updateAgents() est appelée via Platform.runLater().



ROLE DU THREAD SOCKETSERVEUR

Le thread SocketServer gère la communication entre la simulation Python et l’affichage JavaFX.

1. Il attend la connexion d’un client Java sur localhost:12345.
2. Une fois connecté, il lit la liste des agents et envoie leurs coordonnées (x, y) sous forme binaire.
3. Il répète l’envoi toutes les 50 ms pour obtenir une fréquence de 20 Hz.
4. Il peut être arrêté proprement via la méthode stop().



RESULTAT ATTENDU

* Les agents choisissent une destination suffisamment éloignée.
* Le chemin contient plusieurs positions intermédiaires.
* Les positions sont envoyées en continu via socket.
* Les agents se déplacent correctement dans l’affichage JavaFX.
