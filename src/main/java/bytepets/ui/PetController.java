package bytepets.ui;

import bytepets.application.PetSession;
import bytepets.domain.AccessoryType;
import bytepets.domain.ActionResult;
import bytepets.domain.observer.PetListener;
import bytepets.domain.observer.PetViewData;
import bytepets.domain.play.GentlePlayStrategy;
import bytepets.domain.play.TrainingStrategy;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import java.util.function.Supplier;

/** Maps input to session operations; Observer callbacks are the model-rendering path. */
public final class PetController implements PetListener, AutoCloseable {
    private final PetSession session;
    private final StackPane root = new StackPane();
    private AdoptionView adoption;
    private PetView petView;

    public PetController(PetSession session) {
        this.session = session;
        session.addListener(this);
        if (session.getView().isPresent()) {
            onChanged(session.getView().orElseThrow());
        } else {
            showAdoption();
        }
    }

    public StackPane root() {
        return root;
    }

    private void showAdoption() {
        disposeViews();
        adoption = new AdoptionView();
        adoption.cancel.setVisible(session.getView().isPresent());
        adoption.cancel.setManaged(session.getView().isPresent());
        adoption.adopt.setOnAction(event -> adopt());
        adoption.nickname.setOnAction(event -> adopt());
        adoption.load.setOnAction(event -> load());
        adoption.cancel.setOnAction(event -> onChanged(session.getView().orElseThrow()));
        root.getChildren().setAll(adoption);
    }

    private void adopt() {
        if (adoption.selectedType() == null) {
            adoption.feedback.setText("Choose Oshawott or Kirby first.");
            return;
        }
        boolean replacing = session.getView().isPresent();
        if (replacing && !confirmReplacement()) {
            return;
        }
        ActionResult result = session.adopt(adoption.selectedType(), adoption.nickname.getText(), replacing);
        if (!result.success()) {
            adoption.feedback.setText(result.message());
        }
    }

    private boolean confirmReplacement() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Replace your current pet? Unsaved progress will be lost. The disk save stays unchanged.",
                ButtonType.OK, ButtonType.CANCEL);
        confirmation.setTitle("Adopt a new friend");
        confirmation.setHeaderText("Replace current pet?");
        Label warning = new Label(confirmation.getContentText());
        warning.setWrapText(true);
        warning.setMaxWidth(440);
        confirmation.getDialogPane().setContent(warning);
        confirmation.getDialogPane().setPrefWidth(500);
        confirmation.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        confirmation.initOwner(root.getScene().getWindow());
        return confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void load() {
        ActionResult result = session.load();
        if (!result.success()) {
            if (adoption != null) {
                adoption.feedback.setText(result.message());
            } else {
                petView.feedback.setText(result.message());
            }
        }
    }

    private void action(Supplier<ActionResult> operation, SpriteFrames.Clip clip) {
        ActionResult result = operation.get();
        if (!result.success()) {
            petView.feedback.setText(result.message());
        } else if (clip != null) {
            petView.sprite.action(clip);
        }
    }

    @Override
    public void onChanged(PetViewData view) {
        if (petView == null) {
            showPetView();
        }
        petView.render(view);
    }

    private void showPetView() {
        disposeViews();
        petView = new PetView();
        bindPetActions();
        root.getChildren().setAll(petView);
    }

    private void bindPetActions() {
        petView.feed.setOnAction(event -> action(session::feed, SpriteFrames.Clip.FEED));
        petView.sleep.setOnAction(event -> action(session::sleep, SpriteFrames.Clip.SLEEP));
        petView.play.setOnAction(event -> {
            boolean training = "Training".equals(petView.activity.getValue());
            action(() -> session.play(training ? new TrainingStrategy() : new GentlePlayStrategy()),
                    training ? SpriteFrames.Clip.TRAINING : SpriteFrames.Clip.GENTLE);
        });
        petView.hat.setOnAction(event -> action(() -> session.equip(AccessoryType.HAT, petView.hat.isSelected()), null));
        petView.bow.setOnAction(event -> action(() -> session.equip(AccessoryType.BOW, petView.bow.isSelected()), null));
        petView.undo.setOnAction(event -> action(session::undo, null));
        petView.save.setOnAction(event -> petView.feedback.setText(session.save().message()));
        petView.load.setOnAction(event -> load());
        petView.newPet.setOnAction(event -> showAdoption());
    }

    private void disposeViews() {
        if (adoption != null) {
            adoption.close();
            adoption = null;
        }
        if (petView != null) {
            petView.close();
            petView = null;
        }
    }

    @Override
    public void close() {
        session.removeListener(this);
        disposeViews();
    }
}
