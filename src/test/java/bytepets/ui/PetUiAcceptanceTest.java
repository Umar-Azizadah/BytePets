package bytepets.ui;

import bytepets.application.PetSession;
import bytepets.domain.PetType;
import bytepets.domain.Pet;
import bytepets.domain.observer.PetViewData;
import bytepets.persistence.PetSaveRepository;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/** Real JavaFX controls/Stage on the FX thread, temporary saves; no UI test dependency. */
class PetUiAcceptanceTest {
    @TempDir Path directory;
    private PetController controller;
    private Stage stage;
    private PetSession session;
    private Throwable dialogFailure;

    @BeforeAll static void toolkit() throws Exception {
        var ready = new CompletableFuture<Void>();
        Platform.startup(() -> { Platform.setImplicitExit(false); ready.complete(null); });
        ready.get(15, TimeUnit.SECONDS);
    }
    @AfterAll static void stopToolkit() { Platform.exit(); }

    private static void fx(Runnable work) throws Exception {
        var done = new CompletableFuture<Void>();
        Platform.runLater(() -> {
            try { work.run(); done.complete(null); } catch (Throwable error) { done.completeExceptionally(error); }
        });
        try { done.get(15, TimeUnit.SECONDS); }
        catch (ExecutionException error) { throw new AssertionError(error.getCause()); }
    }

    private void open() {
        session = new PetSession(new PetSaveRepository(directory.resolve("pet.properties")));
        controller = new PetController(session);
        stage = new Stage();
        var scene = new Scene(controller.root(), 900, 650);
        scene.getStylesheets().add(getClass().getResource("/bytepets/app.css").toExternalForm());
        stage.setScene(scene); stage.show();
        controller.root().applyCss(); controller.root().layout();
    }

    @AfterEach void close() throws Exception {
        fx(() -> { if (controller != null) controller.close(); if (stage != null) stage.close(); });
    }

    private <T> T node(String id, Class<T> type) {
        return type.cast(controller.root().lookup("#" + id));
    }
    private void click(String id) { node(id, ButtonBase.class).fire(); }
    private String text(String id) { return node(id, Label.class).getText(); }
    private PetView screen() { return node("pet-screen", PetView.class); }
    private void assertRendered() {
        PetViewData data = session.getView().orElseThrow();
        assertEquals(data.nickname(), text("pet-name"));
        assertEquals(data.coins() + " coins", text("coins"));
        assertEquals(data.mood(), text("mood"));
        assertEquals(data.happiness() + " / 100", text("happiness-value"));
        assertEquals(data.hunger() + " / 100", text("hunger-value"));
        assertEquals(data.energy() + " / 100", text("energy-value"));
        assertEquals(data.appearanceDescription(), text("appearance"));
        assertEquals(!data.canUndo(), node("undo", Button.class).isDisabled());
    }

    private void assertFitsWindow() {
        controller.root().applyCss(); controller.root().layout();
        var screen = controller.root().getChildren().getFirst();
        assertTrue(screen.getBoundsInParent().getMaxY() <= stage.getScene().getHeight() + 1,
                "The screen must fit the initial window without clipped controls");
        assertTrue(screen.getBoundsInParent().getMaxX() <= stage.getScene().getWidth() + 1);
    }

    @ParameterizedTest @EnumSource(PetType.class)
    void bothScreensRouteActionsHistoryCustomizationAndFiles(PetType type) throws Exception {
        fx(() -> {
            open();
            assertFitsWindow();
            snapshot("adoption");
            click("adopt"); assertTrue(text("adoption-feedback").contains("Choose"));
            click(type == PetType.OSHAWOTT ? "choose-oshawott" : "choose-kirby");
            click("adopt"); assertTrue(text("adoption-feedback").toLowerCase().contains("nickname"));
            node("nickname", TextField.class).setText("  Buddy 🌟  ");
            node("nickname", TextField.class).fireEvent(new ActionEvent());
            assertRendered(); assertFitsWindow(); assertEquals("Buddy 🌟", text("pet-name"));
            assertEquals(PlayActivity.GENTLE_PLAY, screen().activity.getValue());
            assertEquals(java.util.List.of(PlayActivity.TRAINING, PlayActivity.GENTLE_PLAY),
                    screen().activity.getItems());
            assertFalse(screen().activity.isEditable());
            assertEquals("Gentle Play", screen().activity.getButtonCell().getText());
            click("feed"); assertRendered(); assertEquals(SpriteFrames.Clip.FEED, screen().sprite.currentClip());
            var beforeTraining = session.getView().orElseThrow();
            screen().activity.setValue(PlayActivity.TRAINING); click("play"); assertRendered();
            var trained = session.getView().orElseThrow();
            assertEquals(beforeTraining.coins() + (type == PetType.OSHAWOTT ? 7 : 6), trained.coins());
            assertEquals(beforeTraining.energy() - 20, trained.energy());
            assertEquals(Math.min(100, beforeTraining.hunger() + 15), trained.hunger());
            assertEquals(Math.min(100, beforeTraining.happiness() + 20), trained.happiness());
            assertEquals("Training", screen().activity.getButtonCell().getText());
            assertEquals(SpriteFrames.Clip.TRAINING, screen().sprite.currentClip());
            screen().activity.setValue(PlayActivity.GENTLE_PLAY); click("play"); assertRendered();
            var gentlyPlayed = session.getView().orElseThrow();
            assertEquals(trained.coins() + 2, gentlyPlayed.coins());
            assertEquals(trained.energy() - 5, gentlyPlayed.energy());
            assertEquals(Math.min(100, trained.hunger() + 5), gentlyPlayed.hunger());
            assertEquals(Math.min(100, trained.happiness() + 5), gentlyPlayed.happiness());
            assertEquals("Gentle Play", screen().activity.getButtonCell().getText());
            assertEquals(SpriteFrames.Clip.GENTLE, screen().sprite.currentClip());
            click("sleep"); assertRendered(); assertEquals(SpriteFrames.Clip.SLEEP, screen().sprite.currentClip());
            click("hat"); var priorBow = session.getView().orElseThrow();
            click("bow"); assertRendered(); snapshot(type.name().toLowerCase() + "-accessories");
            animationPreview(type);
            click("undo"); assertRendered();
            assertEquals(priorBow.accessories(), session.getView().orElseThrow().accessories());
            assertEquals(priorBow.lastActionMessage(), text("feedback"));
            click("save"); assertEquals("Pet saved.", text("feedback"));
            var saved = session.getView().orElseThrow();
            click("feed"); click("load"); assertRendered();
            assertEquals(saved.hunger(), session.getView().orElseThrow().hunger());
            assertTrue(node("undo", Button.class).isDisabled());
            click("feed"); var beforeCancel = session.getView().orElseThrow();
            int[] navigationEvents = {0};
            session.addListener(view -> navigationEvents[0]++);
            click("new-pet"); click("cancel-adoption"); assertRendered();
            assertEquals(beforeCancel, session.getView().orElseThrow());
            assertEquals(PlayActivity.GENTLE_PLAY, screen().activity.getValue());
            assertEquals(0, navigationEvents[0]);
            click("play"); assertRendered();
            var beforeReplacement = session.getView().orElseThrow();
            assertEquals(beforeCancel.coins() + 2, beforeReplacement.coins());
            assertEquals(beforeCancel.energy() - 5, beforeReplacement.energy());
            assertEquals(beforeCancel.hunger() + 5, beforeReplacement.hunger());
            assertEquals(Math.min(100, beforeCancel.happiness() + 5), beforeReplacement.happiness());
            assertEquals(1, navigationEvents[0], "Returning from adoption must bind each action once");
            click("new-pet");
            click(type == PetType.OSHAWOTT ? "choose-kirby" : "choose-oshawott");
            node("nickname", TextField.class).setText("Next");
            answerConfirmation(ButtonType.CANCEL); click("adopt");
            assertNull(dialogFailure);
            assertEquals(beforeReplacement, session.getView().orElseThrow());
            answerConfirmation(ButtonType.OK); click("adopt"); assertRendered();
            assertNull(dialogFailure);
            assertEquals("Next", text("pet-name")); assertFalse(session.getView().orElseThrow().canUndo());
            click("load"); assertRendered(); assertEquals(saved.nickname(), text("pet-name"));
        });
    }

    private void animationPreview(PetType type) {
        try {
            var clips = SpriteFrames.Clip.values();
            var output = new BufferedImage(300 * 4, 260 * 2, BufferedImage.TYPE_INT_ARGB);
            var graphics = output.createGraphics();
            graphics.setColor(new java.awt.Color(248, 245, 239));
            graphics.fillRect(0, 0, output.getWidth(), output.getHeight());
            for (int index = 0; index < clips.length; index++) {
                screen().sprite.action(clips[index]);
                var image = screen().sprite.snapshot(null, null);
                int left = index % 4 * 300;
                int top = index / 4 * 260;
                for (int y = 0; y < 230; y++) for (int x = 0; x < 300; x++)
                    output.setRGB(left + x, top + y, image.getPixelReader().getArgb(x, y));
                graphics.setColor(java.awt.Color.BLACK);
                graphics.drawString(clips[index].name(), left + 15, top + 250);
            }
            graphics.dispose();
            ImageIO.write(output, "png", Path.of("target", "ui-review", type.name().toLowerCase() + "-clips.png").toFile());
        } catch (Exception error) { throw new AssertionError(error); }
    }

    private void answerConfirmation(ButtonType answer) {
        Platform.runLater(() -> Window.getWindows().stream().filter(window -> window != stage && window.isShowing())
                .map(window -> window.getScene().getRoot()).filter(DialogPane.class::isInstance)
                .map(DialogPane.class::cast).findFirst().ifPresent(pane -> {
                    try {
                        Label warning = assertInstanceOf(Label.class, pane.getContent());
                        assertTrue(warning.isWrapText());
                        assertTrue(warning.getText().contains("The disk save stays unchanged."));
                        assertFalse(warning.isTextTruncated(), "Replacement warning must be fully readable");
                    } catch (Throwable error) {
                        dialogFailure = error;
                    } finally {
                        ((Button) pane.lookupButton(answer)).fire();
                    }
                }));
    }

    @Test void failuresKeepScreenProgressAndHistory() throws Exception {
        fx(() -> {
            open(); click("continue"); assertTrue(text("adoption-feedback").contains("Could not load"));
            click("choose-kirby"); node("nickname", TextField.class).setText("Kirby"); click("adopt");
            screen().activity.setValue(PlayActivity.TRAINING); click("play"); click("play");
            var before = session.getView().orElseThrow();
            click("play"); assertEquals(before, session.getView().orElseThrow());
            assertRendered(); assertNotEquals(before.lastActionMessage(), text("feedback"));
            click("load"); assertEquals(before, session.getView().orElseThrow());
            assertTrue(text("feedback").contains("Could not load"));
            click("undo"); assertRendered();
        });
    }

    @Test void animationReturnsToMoodWithoutFurtherMutation() throws Exception {
        var finished = new CompletableFuture<Void>();
        var advanced = new CompletableFuture<Void>();
        var before = new PetViewData[1];
        fx(() -> {
            open(); click("choose-oshawott"); node("nickname", TextField.class).setText("Wave"); click("adopt");
            click("sleep"); before[0] = session.getView().orElseThrow();
            var initialFrame = ((javafx.scene.image.ImageView) screen().sprite.getChildren().getFirst()).getViewport();
            var tick = new javafx.animation.PauseTransition(javafx.util.Duration.millis(350));
            tick.setOnFinished(event -> {
                try {
                    assertNotEquals(initialFrame, ((javafx.scene.image.ImageView) screen().sprite.getChildren().getFirst()).getViewport());
                    advanced.complete(null);
                } catch (Throwable error) { advanced.completeExceptionally(error); }
            });
            tick.play();
            assertEquals(100, before[0].energy()); // Immediate effect, before visual playback completes.
            var delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2.5));
            delay.setOnFinished(event -> finished.complete(null)); delay.play();
        });
        advanced.get(6, TimeUnit.SECONDS);
        finished.get(6, TimeUnit.SECONDS);
        fx(() -> {
            assertEquals(SpriteFrames.Clip.IDLE, screen().sprite.currentClip());
            assertEquals(before[0], session.getView().orElseThrow());
        });
    }

    @ParameterizedTest @EnumSource(PetType.class)
    void loadedMoodAndRecoveryUseVisualClipsWithoutUiRules(PetType type) throws Exception {
        fx(() -> {
            open();
            try {
                new PetSaveRepository(directory.resolve("pet.properties"))
                        .save(new Pet(type, "Sleepy", 100, 100, 0, 0));
            } catch (Exception error) { throw new AssertionError(error); }
            click("continue"); assertRendered();
            assertEquals(SpriteFrames.Clip.TIRED, screen().sprite.currentClip());
            click("sleep"); assertEquals(30, session.getView().orElseThrow().energy());
            assertEquals(SpriteFrames.Clip.SLEEP, screen().sprite.currentClip());
            click("hat"); // A new committed change cancels playback and renders the current mood.
            assertEquals(SpriteFrames.Clip.HUNGRY, screen().sprite.currentClip());
            screen().activity.setValue(PlayActivity.TRAINING); var before = session.getView().orElseThrow();
            click("play"); assertEquals(before, session.getView().orElseThrow());
            assertEquals(SpriteFrames.Clip.HUNGRY, screen().sprite.currentClip());
            screen().activity.setValue(PlayActivity.GENTLE_PLAY); click("play");
            assertEquals(2, session.getView().orElseThrow().coins());
            assertEquals(SpriteFrames.Clip.GENTLE, screen().sprite.currentClip());
            assertRendered();
        });
    }

    private void snapshot(String name) {
        try {
            controller.root().applyCss(); controller.root().layout();
            WritableImage image = controller.root().snapshot(null, null);
            var result = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < result.getHeight(); y++) for (int x = 0; x < result.getWidth(); x++)
                result.setRGB(x, y, image.getPixelReader().getArgb(x, y));
            Path output = Path.of("target", "ui-review", name + ".png");
            Files.createDirectories(output.getParent()); ImageIO.write(result, "png", output.toFile());
        } catch (Exception error) { throw new AssertionError(error); }
    }
}
