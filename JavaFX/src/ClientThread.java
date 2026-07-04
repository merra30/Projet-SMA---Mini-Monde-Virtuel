import java.io.DataInputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;

// Thread qui se connecte au serveur Python pour récupérer les positions des agents
public class ClientThread extends Thread {
    private fenetreSimul window;        // fenêtre JavaFX à mettre à jour
    private volatile boolean running = true;  // drapeau pour arrêter le thread

    // Constructeur : on récupère la fenêtre pour mettre à jour les agents
    public ClientThread(fenetreSimul window) {
        this.window = window;
        setDaemon(true);  // thread daemon pour ne pas bloquer la fermeture de l'appli
    }

    @Override
    public void run() {
        try (Socket socket = new Socket("localhost", 12345);  // connexion au serveur Python
             DataInputStream in = new DataInputStream(socket.getInputStream())) { //objet qui permet de faciliter la lecture structuré des données binaires provenant du flux reseaux

            System.out.println("[CLIENT] Connecté au serveur.");
            // Boucle principale : reçoit en continu les positions envoyées par Python
            while (running) {
                try {
                    double speed = window.getSimulationSpeed();
                    Thread.sleep((int) (200 / speed));

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                // ---- Lecture des données envoyées par le serveur ----
                int n = in.readInt(); // lit le nombre d'agents envoyés par le serveur
                List<float[]> positions = new ArrayList<>();

                // lecture des positions x et y de chaque agent
                for (int i = 0; i < n; i++) {
                    float x = in.readFloat();
                    float y = in.readFloat();

                    // conversion des coordonnées Python (grille) vers pixels JavaFX
                    float xPix = x * 960f / 120f; // 120 colonnes en Python
                    float yPix = y * 640f / 80f; // 80 lignes en Python
                    // on ajoute la position convertie à la liste
                    positions.add(new float[]{xPix, yPix});
                }

                // mise à jour des cercles dans la fenêtre JavaFX (thread JavaFX)
                Platform.runLater(() -> window.updateAgents(positions)); //méthode de JavaFX qui permet d’exécuter du code sur le thread de l’interface graphique. Et window.updateAgents est la méthode qui met à jour les agents affichés dans la fenêtre.
            }
            // si la connexion est coupée ou qu’une erreur se produit
        } catch (Exception e) {
            System.out.println("[CLIENT] Déconnecté ou erreur : " + e.getMessage());
        }
    }

    // méthode pour arrêter proprement le thread
    public void stopClient() {
        running = false;
    }
}
