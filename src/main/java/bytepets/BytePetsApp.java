package bytepets;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Setup window only; gameplay will be added in the next development stages. */
public class BytePetsApp extends Application {
    @Override
    public void start(Stage stage) {
        Label title = new Label("BytePets");
        title.getStyleClass().add("title");

        Label message = new Label("JavaFX is ready. Gameplay is coming next.");
        Button checkButton = new Button("Check setup");
        checkButton.setOnAction(event -> message.setText("It works! JavaFX responds to your clicks."));

        VBox root = new VBox(20, title, message, checkButton);
        root.setAlignment(Pos.CENTER);

        Scene scene = new Scene(root, 640, 400);
        scene.getStylesheets().add(
                BytePetsApp.class.getResource("/bytepets/app.css").toExternalForm());

        stage.setTitle("BytePets — Setup Check");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
