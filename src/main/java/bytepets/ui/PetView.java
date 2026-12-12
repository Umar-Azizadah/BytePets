package bytepets.ui;

import bytepets.domain.AccessoryType;
import bytepets.domain.PetType;
import bytepets.domain.observer.PetViewData;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Renders detached Observer values, never the mutable Pet. */
final class PetView extends VBox implements AutoCloseable {
    final PetSprite sprite = new PetSprite();
    final Button feed = new Button("Feed · 5 coins");
    final Button play = new Button("Play");
    final Button sleep = new Button("Sleep · free");
    final ComboBox<PlayActivity> activity = new ComboBox<>();
    final CheckBox hat = new CheckBox("Hat");
    final CheckBox bow = new CheckBox("Bow");
    final Button undo = new Button("Undo");
    final Button save = new Button("Save");
    final Button load = new Button("Load");
    final Button newPet = new Button("New Pet");
    final Label feedback = new Label();
    private final Label coins = new Label();
    private final Label name = new Label();
    private final Label identity = new Label();
    private final Label mood = new Label();
    private final Label appearance = new Label();
    private final Label happinessValue = new Label();
    private final Label hungerValue = new Label();
    private final Label energyValue = new Label();
    private final ProgressBar happiness = new ProgressBar();
    private final ProgressBar hunger = new ProgressBar();
    private final ProgressBar energy = new ProgressBar();

    PetView() {
        setId("pet-screen"); getStyleClass().add("screen"); setSpacing(12);
        Label title = new Label("BytePets"); title.getStyleClass().add("brand");
        Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
        coins.setId("coins"); coins.getStyleClass().add("coin-badge");
        HBox header = new HBox(title, space, coins); header.setAlignment(Pos.CENTER_LEFT);
        name.setId("pet-name"); name.getStyleClass().add("card-title");
        identity.setId("pet-type"); mood.setId("mood"); mood.getStyleClass().add("mood");
        appearance.setId("appearance"); appearance.setWrapText(true); appearance.setMaxWidth(400);
        VBox habitat = new VBox(3, name, identity, sprite, mood, appearance);
        habitat.setAlignment(Pos.CENTER); habitat.getStyleClass().add("habitat"); habitat.setPrefWidth(440);
        HBox.setHgrow(habitat, Priority.ALWAYS);
        VBox meters = new VBox(15, meter("Happiness", "happiness", happiness, happinessValue),
                meter("Hunger", "hunger", hunger, hungerValue), meter("Energy", "energy", energy, energyValue),
                new Label("Higher hunger means a hungrier pet."), new Separator(),
                new Label("Make it yours  ·  free accessories"), new HBox(20, hat, bow));
        meters.getStyleClass().add("panel"); meters.setPrefWidth(310);
        HBox body = new HBox(18, habitat, meters); body.setAlignment(Pos.CENTER);
        activity.getItems().addAll(PlayActivity.values());
        activity.setCellFactory(list -> activityCell());
        activity.setButtonCell(activityCell());
        activity.getSelectionModel().select(PlayActivity.GENTLE_PLAY);
        activity.setId("activity"); activity.setAccessibleText("Play activity");
        feed.setId("feed"); play.setId("play"); sleep.setId("sleep"); hat.setId("hat"); bow.setId("bow");
        undo.setId("undo"); save.setId("save"); load.setId("load"); newPet.setId("new-pet");
        play.getStyleClass().add("primary");
        HBox actions = new HBox(12, feed, activity, play, sleep); actions.setAlignment(Pos.CENTER);
        feedback.setId("feedback"); feedback.setWrapText(true); feedback.setMinHeight(44);
        feedback.setMaxWidth(Double.MAX_VALUE); feedback.getStyleClass().add("feedback");
        HBox tools = new HBox(12, undo, save, load, newPet); tools.setAlignment(Pos.CENTER);
        getChildren().addAll(header, body, actions, feedback, tools);
    }

    private ListCell<PlayActivity> activityCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(PlayActivity item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.label());
            }
        };
    }

    private VBox meter(String label, String id, ProgressBar bar, Label value) {
        bar.setId(id + "-bar"); value.setId(id + "-value"); bar.getStyleClass().add(id);
        bar.setMaxWidth(Double.MAX_VALUE);
        Label caption = new Label(label); caption.setLabelFor(bar);
        Region space = new Region(); HBox.setHgrow(space, Priority.ALWAYS);
        return new VBox(6, new HBox(caption, space, value), bar);
    }

    void render(PetViewData data) {
        getStyleClass().removeAll("oshawott", "kirby");
        getStyleClass().add(data.type() == PetType.OSHAWOTT ? "oshawott" : "kirby");
        name.setText(data.nickname()); identity.setText(data.type() == PetType.OSHAWOTT ? "Oshawott" : "Kirby");
        coins.setText(data.coins() + " coins"); mood.setText(data.mood());
        appearance.setText(data.appearanceDescription());
        happiness.setProgress(data.happiness() / 100.0); hunger.setProgress(data.hunger() / 100.0);
        energy.setProgress(data.energy() / 100.0);
        happinessValue.setText(data.happiness() + " / 100"); hungerValue.setText(data.hunger() + " / 100");
        energyValue.setText(data.energy() + " / 100");
        happiness.setAccessibleText("Happiness " + data.happiness() + " out of 100");
        hunger.setAccessibleText("Hunger " + data.hunger() + " out of 100; higher means hungrier");
        energy.setAccessibleText("Energy " + data.energy() + " out of 100");
        hat.setSelected(data.accessories().contains(AccessoryType.HAT));
        bow.setSelected(data.accessories().contains(AccessoryType.BOW));
        undo.setDisable(!data.canUndo()); feedback.setText(data.lastActionMessage());
        sprite.show(data.type(), data.mood(), data.layers());
    }
    @Override public void close() { sprite.close(); }
}
