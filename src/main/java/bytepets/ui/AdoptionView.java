package bytepets.ui;

import bytepets.domain.PetType;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Selection widgets and previews; adoption rules remain in the application/domain. */
final class AdoptionView extends VBox implements AutoCloseable {
    final ToggleGroup characters = new ToggleGroup();
    final TextField nickname = new TextField();
    final Button adopt = new Button("Adopt pet");
    final Button load = new Button("Continue saved game");
    final Button cancel = new Button("Back to my pet");
    final Label feedback = new Label("Choose a friend and give them a nickname.");
    private final PetSprite oshawott = new PetSprite();
    private final PetSprite kirby = new PetSprite();

    AdoptionView() {
        setId("adoption-screen"); getStyleClass().add("screen");
        setSpacing(10); setAlignment(Pos.CENTER);
        Label title = new Label("BytePets"); title.getStyleClass().add("title");
        Label heading = new Label("A little friend. A little everyday joy.");
        heading.getStyleClass().add("subtitle");
        HBox cards = new HBox(18, card(PetType.OSHAWOTT, oshawott,
                "Earnest & energetic", "+1 coin on Training", "35 hunger · 60 happiness · 75 energy"),
                card(PetType.KIRBY, kirby, "Cheerful & food-loving", "Feeding removes 5 extra hunger",
                        "50 hunger · 80 happiness · 60 energy"));
        cards.setAlignment(Pos.CENTER);
        Label nameLabel = new Label("Nickname  ·  1–20 characters"); nameLabel.setLabelFor(nickname);
        nickname.setId("nickname"); nickname.setPromptText("What should we call your friend?");
        nickname.setMaxWidth(350);
        adopt.setId("adopt"); adopt.setDefaultButton(true); adopt.getStyleClass().add("primary");
        load.setId("continue"); cancel.setId("cancel-adoption"); feedback.setId("adoption-feedback");
        feedback.setWrapText(true); feedback.setMaxWidth(700);
        HBox buttons = new HBox(12, adopt, load, cancel); buttons.setAlignment(Pos.CENTER);
        getChildren().addAll(title, heading, cards, nameLabel, nickname, buttons, feedback);
    }

    private ToggleButton card(PetType type, PetSprite preview, String personality, String bonus, String stats) {
        preview.show(type, "Happy", java.util.List.of());
        preview.setScaleX(0.78); preview.setScaleY(0.78);
        StackPane thumbnail = new StackPane(preview);
        thumbnail.setMinHeight(180); thumbnail.setPrefHeight(180); thumbnail.setMaxHeight(180);
        Label name = new Label(type == PetType.OSHAWOTT ? "Oshawott" : "Kirby");
        name.getStyleClass().add("card-title");
        Label perk = new Label(bonus); perk.getStyleClass().add("bonus");
        VBox content = new VBox(5, thumbnail, name, new Label(personality), perk, new Label(stats),
                new Label("Starts with 20 coins"));
        content.setAlignment(Pos.CENTER); content.setMouseTransparent(true);
        ToggleButton card = new ToggleButton(); card.setGraphic(content); card.setUserData(type);
        card.setToggleGroup(characters);
        card.setId(type == PetType.OSHAWOTT ? "choose-oshawott" : "choose-kirby");
        card.setAccessibleText("Choose " + name.getText() + ". " + personality + ". " + bonus + ". " + stats);
        card.getStyleClass().addAll("character-card", type == PetType.OSHAWOTT ? "blue-card" : "pink-card");
        return card;
    }

    PetType selectedType() {
        return characters.getSelectedToggle() == null ? null
                : (PetType) characters.getSelectedToggle().getUserData();
    }
    @Override public void close() { oshawott.close(); kirby.close(); }
}
