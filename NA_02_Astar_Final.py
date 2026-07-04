# Nawelle Abdelaziz 22301791
# 03/10/2025
# Ce fichier contient : Une fonction A* permettant de choisir le meilleur itinéraire
# Source : site datacamp
#Modification le 09/11/2025 par Younes Abbassi : Ajout de la mémorisation du chemin
#Modification le 20/11/2025 : A* plus réaliste

import math
import heapq  # une bibliothèque standard pour faire une file de priorité

def astar_continu(start, goal, env, step=0.5, agent_memoire=None):
    """
    Rôle :
        Calculer un chemin optimal en espace continu à l'aide de l'algorithme A*.
        L’espace est échantillonné autour de chaque position grâce à plusieurs directions possibles.

    Données :
        start : tuple (x, y), position de départ
        goal : tuple (x, y), position d'arrivée
        obstacles : liste de positions (x, y)
        step : distance d’avancement à chaque itération
        obstacle_radius : distance minimale à respecter autour d’un obstacle
        agent_memoire : positions antérieurement visitées par l’agent (influence le coût)

    Résultat :
        Une liste ordonnée de positions constituant le chemin, ou une liste vide si aucun chemin n'est trouvé.
    """
    if agent_memoire is None:
        agent_memoire = set()

    # Distance Euclidienne
    def heuristic(a, b):
        return math.hypot(a[0] - b[0], a[1] - b[1])


    # Initialisation de l'OPEN SET = file de priorité

    open_set = []
    heapq.heappush(open_set, (0, start, [start]))
    visited = set()

 
    # Boucle principale de A*
  
    while open_set:
        cost, current, path = heapq.heappop(open_set)

        # Condition d'arrêt : objectif suffisamment proche
        if heuristic(current, goal) < step:
            return path + [goal]
        
        # Ignorer les positions déjà rencontrées
        if current in visited:
            continue
        visited.add(current)

        
        #  Espace continu (24 directions, tous les 15°)
        for angle in range(0, 360, 15):  
            nx = current[0] + step * math.cos(math.radians(angle)) 
            ny = current[1] + step * math.sin(math.radians(angle))
            # Collision
            if env.is_obstacle(nx, ny):
                continue

            # Coût du déplacement (pénalise les positions déjà connues)
            step_cost = step * (1.5 if (nx, ny) in agent_memoire else 1.0)
            # Coût total (g + h)
            new_cost = cost + step_cost + heuristic((nx, ny), goal)
            # Ajout du voisin dans l’OPEN SET
            heapq.heappush(open_set, (new_cost, (nx, ny), path + [(nx, ny)]))

    return []  

