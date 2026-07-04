import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.List;

/*
Auteur : Bouguima Kawthar 22303487
Création : 29/10/2025
Contenu : Affichage Simulation (JavaFX)
 */
// 20/11/25: Abbassi Younes modification: ajout du curseur d'accélération de la simulation  //


public class fenetreSimul extends Stage {

    private final Pane root;
    private final Pane agentsLayer;               // couche pour dessiner les cercles
    private final List<Circle> agentCircles = new ArrayList<>();
    private final int width = 960;
    private final int height = 640;
    private double simulationSpeed = 1.0;  // 1.0 = normal

    public double getSimulationSpeed() {
        return simulationSpeed;
    }
    public fenetreSimul (int scenarioId) {
        setTitle("Simulation - Scénario " + scenarioId);

        // fond (map)
        Image bg = new Image("file:res/images/map.png");
        ImageView bgView = new ImageView(bg);
        bgView.setFitWidth(width);
        bgView.setFitHeight(height);

        root = new Pane();
        root.setPrefSize(width, height);

        // couche fond puis couche agents par-dessus
        agentsLayer = new Pane();
        agentsLayer.setPickOnBounds(false); // clique passe au fond si besoin

        root.getChildren().addAll(bgView, agentsLayer);

        // Slider de vitesse
        javafx.scene.control.Slider speedSlider = new javafx.scene.control.Slider(0.2, 3.0, 1.0);
        // 0.2x = très lent, 3.0x = très rapide
        speedSlider.setLayoutX(20);
        speedSlider.setLayoutY(10);
        speedSlider.setPrefWidth(200);

        Text speedLabel = new Text("Vitesse x1.0");
        speedLabel.setFont(Font.font("Verdana", 14));
        speedLabel.setFill(Color.WHITE);
        speedLabel.setX(230);
        speedLabel.setY(25);

        speedSlider.valueProperty().addListener((obs, oldV, newV) -> {
            simulationSpeed = newV.doubleValue();
            speedLabel.setText(String.format("Vitesse x%.1f", simulationSpeed));
        });

        root.getChildren().addAll(speedSlider, speedLabel);

        // bouton close
        Button btnClose = new Button("Fermer");
        btnClose.setLayoutX(width - 90);
        btnClose.setLayoutY(10);
        btnClose.setOnAction(e -> this.close());
        root.getChildren().add(btnClose);

        Scene scene = new Scene(root);
        setScene(scene);
        setWidth(width + 16);
        setHeight(height + 40);
    }
    /*
     * Rôle : met à jour/pose les agents à l'écran.
     * Données : agents : List<float[]> où chaque float[] = {x_pixel, y_pixel}
     * Préconditions : coordonnées exprimées en pixels dans la même résolution que la map (960x640)
     * Résultat : l'affichage est rafraîchi et déplace/ajoute des cercles agents
     */
    public void updateAgents(List<float[]> agents) {
        // Toujours appeler depuis JavaFX thread. Si appelé depuis thread réseau, wrappez avec Platform.runLater(...)
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> updateAgents(agents));
            return;
        }

        // Recycle les cercles si possible, sinon crée-en
        while (agentCircles.size() < agents.size()) {
            Circle c = new Circle(8); // rayon 8 px
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(1);
            agentCircles.add(c);
            agentsLayer.getChildren().add(c);
        }

        for (int i = 0; i < agents.size(); i++) {
            float[] pos = agents.get(i);
            double x = pos[0];
            double y = pos[1];
            Circle c = agentCircles.get(i);

            // couleur selon index simple (tu peux map état => couleur)
            c.setFill(colorForIndex(i));
            c.setCenterX(x);
            c.setCenterY(y);
            c.setVisible(true);
        }

        // si on a des cercles en trop, on les cache
        for (int i = agents.size(); i < agentCircles.size(); i++) {
            agentCircles.get(i).setVisible(false);
        }
    }

    private Color colorForIndex(int i) {
        Color[] palette = new Color[]{
                Color.web("#ff6b6b"), Color.web("#4ecdc4"), Color.web("#ffd166"),
                Color.web("#a0c4ff"), Color.web("#cdb4db"), Color.web("#9bf6ff")
        };
        return palette[i % palette.length];
    }
}

