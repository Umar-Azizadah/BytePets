package bytepets;

import bytepets.application.PetSession;
import bytepets.persistence.PetSaveRepository;
import bytepets.ui.PetController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Explicit composition root for the single-process desktop application. */
public class BytePetsApp extends Application {
    private PetController controller;

    @Override public void start(Stage stage) {
        controller = new PetController(new PetSession(new PetSaveRepository()));
        Scene scene = new Scene(controller.root(), 900, 650);
        scene.getStylesheets().add(BytePetsApp.class.getResource("/bytepets/app.css").toExternalForm());
        stage.setTitle("BytePets");
        stage.setMinWidth(880);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }

    @Override public void stop() { if (controller != null) controller.close(); }

    public static void main(String[] args) { launch(args); }
}
