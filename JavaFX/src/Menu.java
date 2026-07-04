import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import javafx.scene.control.Button;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.image.ImageView;


/*
Auteur : Bouguima Kawthar 22303487
Création : 27/10/2025
Contenu : Affichage Menu (JavaFX)
 */

/*
 - Classe principale gérant le menu graphique du projet SMA.
 - Permet de sélectionner un scénario et d'afficher une explication.
 - Chaque scénario ouvre ensuite une fenêtre de simulation (vide pour l’instant).
*/

public class Menu extends Application {

    @Override
    public void start(Stage stage) {
        Pane root = new Pane();
        root.setPrefSize(900, 700);

        Image bgImage = new Image("file:res/images/background.gif"); // ton image GIF actuelle
        BackgroundImage bg = new BackgroundImage(
                bgImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true)
        );
        root.setBackground(new Background(bg));

        Text title = new Text("Simulation SMA");
        title.setFont(Font.font("Verdana", FontWeight.BOLD, 48));
        title.setFill(Color.BLACK);
        title.setX(250);
        title.setY(150);


        Button scenario1Btn = new Button();
        Button scenario2Btn = new Button();
        Button scenario3Btn = new Button();

        String[] images = {
                "file:res/images/bouton1.png",
                "file:res/images/bouton2.png",
                "file:res/images/bouton3.png",
        };

        Button[] boutons = { scenario1Btn, scenario2Btn, scenario3Btn };

        for (int i = 0; i < boutons.length; i++) {
            Image img = new Image(images[i]);
            ImageView view = new ImageView(img);

            view.setFitWidth(300);
            view.setFitHeight(120);
            view.setPreserveRatio(true);

            boutons[i].setGraphic(view);
            boutons[i].setStyle("-fx-background-color: transparent;");
        }


        //  Organisation verticale des boutons
        VBox menuBox = new VBox(10, scenario1Btn, scenario2Btn, scenario3Btn);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setTranslateX(370);
        menuBox.setTranslateY(200); // ajuste comme tu veux



        // Ajout des éléments
        root.getChildren().addAll(title, menuBox);

        //  Actions : ouverture des fenêtres d'explication
        scenario1Btn.setOnAction(e -> showScenarioInfo("Scénario 1 : Routine",
                "Les agents se déplacent librement dans la ville.\nIls interagissent lorsqu’ils se croisent, sans propagation particulière."));
        scenario2Btn.setOnAction(e -> showScenarioInfo("Scénario 2 : Épidémie",
                "Une maladie circule parmi les agents.\nLorsqu’ils se croisent, un agent malade peut contaminer un agent sain."));
        scenario3Btn.setOnAction(e -> showScenarioInfo("Scénario 3 : Humeur et émotions",
                "Chaque agent possède une humeur (heureux, neutre, triste).\nL’humeur évolue selon les rencontres et influence leur comportement."));

        //Création et affichage de la scène principale
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Menu principal");
        stage.show();
    }

    /*
     * Affiche une fenêtre d'information sur le scénario choisi.
     * Contient une explication et deux boutons : "Fermer" et "Lancer la simulation".
     */

    private void showScenarioInfo(String title, String description) {
        Stage infoStage = new Stage();
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 20; -fx-background-color: dee6f1;");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Verdana", FontWeight.BOLD, 22));
        Label descLabel = new Label(description);
        descLabel.setFont(Font.font(16));


        Button launchBtn = new Button("Lancer la simulation");
        Button closeBtn = new Button("Fermer");

        // Action : fermer la fenêtre
        closeBtn.setOnAction(e -> infoStage.close());

        // Exemple d’action d’un bouton “Lancer la simulation”
        launchBtn.setOnAction(e -> {
            fenetreSimul sim = new fenetreSimul(1);
            sim.show();

            // Lancer le client réseau pour récupérer les positions Python
            ClientThread client = new ClientThread(sim);
            client.start();
        });


        layout.getChildren().addAll(titleLabel, descLabel, launchBtn, closeBtn);

        Scene scene = new Scene(layout, 450, 300);
        infoStage.setScene(scene);
        infoStage.setTitle(title);
        infoStage.show();
    }

    /*
     - Ouvre une nouvelle fenêtre "Simulation" vide (en attente du code socket + affichage SMA).
     */

    private void openSimulationWindow(String scenarioTitle) {
        Stage simStage = new Stage();
        VBox layout = new VBox(30);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-padding: 40; -fx-background-color: #eeeeee;");

        Label label = new Label("Simulation en préparation...");
        label.setFont(Font.font("Verdana", FontWeight.NORMAL, 20));

        Label scenarioLabel = new Label("→ " + scenarioTitle);
        scenarioLabel.setFont(Font.font("Verdana", FontWeight.BOLD, 16));

        Button backBtn = new Button("Retour au menu");
        backBtn.setOnAction(e -> simStage.close());

        layout.getChildren().addAll(scenarioLabel, label, backBtn);

        Scene scene = new Scene(layout, 600, 400);
        simStage.setScene(scene);
        simStage.setTitle("Simulation");
        simStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

