"""
Auteur : Abbassi Younes
Création : 02/11/2025
Contenu : Serveur socket pour envoyer les positions des agents à JavaFX
"""
import socket
import struct # pour convertir les nombres en format binaire (compatible Java)
import threading
import time

class SocketServer(threading.Thread):
    def __init__(self, host="localhost", port=12345, env=None):
        """
        Rôle : Initialise le serveur socket dans un thread daemon pour envoyer les positions des agents.
        Données :
            host : str, adresse IP du serveur (par défaut "localhost")
            port : int, port d'écoute du serveur (par défaut 12345)
            env  : objet Environnement, contient la liste des agents et leurs positions
        Résultat :
            Crée un thread serveur prêt à être démarré avec run()
        """
        super().__init__(daemon=True) # le thread s’arrête automatiquement quand le programme principal se termine.
        self.host = host
        self.port = port
        self.env = env
        self.client = None
        self.running = True

    def run(self):
        """
        Rôle : Boucle principale du serveur qui accepte la connexion d'un client et envoie
               en continu les positions des agents sous forme binaire.
        Données :
            Aucun paramètre externe, utilise self.env pour récupérer les agents
        Résultat :
            Envoie périodiquement (20 Hz) aux clients connectés les positions (x, y) des agents
            sous forme binaire compatible avec le client Java.
        """
        # Création de la socket TCP (type flux)
        s = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        # Autorise la réutilisation du port après un crash
        s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        s.bind((self.host, self.port)) # lie la socket à l'adresse et au port
        s.listen(5)  # autorise jusqu’à 5 connexions en attente
        print("[SOCKET] En attente de connexion sur " + str(self.host) + ":" + str(self.port))

        # Attend qu'un client se connecte et récupère sa socket et son adresse
        self.client, addr = s.accept()
        print("[SOCKET] Connecté à " + str(addr))

        try:
            # Boucle principale d’envoi (tourne tant que running=True)
            while self.running and self.client:
                if self.env:
                    agents = self.env.agents
                    # Préparation du message binaire
                    # On commence par le nombre d’agents (int)
                    data = struct.pack("!I", len(agents))  # big-endian int : nombre d'agents
                    for a in agents:
                        # Ensuite, pour chaque agent, on ajoute ses coordonnées (floats)
                        data += struct.pack("!ff", a.x, a.y)
                        print("[SOCKET] " + str(a.name) + " -> " + str(round(a.x,2)) + ", " + str(round(a.y,2)))
                    self.client.sendall(data) # Envoi du message complet au client Java

                time.sleep(0.05)   # pause pour ne pas saturer le réseau (20 envois/seconde)
        except Exception as e:
            print("[SOCKET] erreur:", e) # Si une erreur réseau survient (client fermé, etc.)
        # Fermeture propre du serveur
        finally:
            if self.client:
                self.client.close()
            s.close()
            print("[SOCKET] Serveur arrêté.")

    def stop(self):
        """
        Rôle : Arrête le serveur en fermant la connexion client et en mettant running à False.
        Données :
            Aucun paramètre externe
        Résultat :
            Le thread serveur sortira de la boucle run() et fermera proprement la socket.
        """
        self.running = False
        if self.client:
            try:
                self.client.close()
            except:
                pass
