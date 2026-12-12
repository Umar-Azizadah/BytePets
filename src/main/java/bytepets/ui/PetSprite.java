package bytepets.ui;

import bytepets.domain.PetType;
import bytepets.domain.appearance.AppearanceLayer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Visual playback only. New requests cancel old playback; gameplay never waits. */
public final class PetSprite extends Pane implements AutoCloseable {
    private static final Map<PetType, Image> SHEETS = new EnumMap<>(PetType.class);
    private static final Image HAT = image("/bytepets/images/accessories/Chibi Pixel Top Hat with Golden Gem.png");
    private static final Image BOW = image("/bytepets/images/accessories/Pink Pixel Bow Tie Sprite.png");
    private final ImageView sprite = new ImageView();
    private final ImageView hat = new ImageView(HAT);
    private final ImageView bow = new ImageView(BOW);
    private final Timeline playback = new Timeline();
    private PetType type;
    private SpriteFrames.Clip mood = SpriteFrames.Clip.IDLE;
    private SpriteFrames.Clip currentClip;

    public PetSprite() {
        setMinSize(300, 230); setPrefSize(300, 230); setMaxSize(300, 230);
        setMouseTransparent(true);
        sprite.setSmooth(false); hat.setSmooth(false); bow.setSmooth(false);
        hat.setViewport(new Rectangle2D(525, 335, 490, 350));
        hat.setFitWidth(95); hat.setFitHeight(68);
        bow.setViewport(new Rectangle2D(470, 385, 595, 280));
        bow.setFitWidth(65); bow.setFitHeight(31);
        getChildren().addAll(sprite, hat, bow);
        hat.setVisible(false); bow.setVisible(false);
    }

    private static Image image(String path) {
        return new Image(PetSprite.class.getResource(path).toExternalForm());
    }

    public void show(PetType type, String moodName, List<AppearanceLayer> layers) {
        this.type = type;
        sprite.setImage(SHEETS.computeIfAbsent(type, value -> image(SpriteFrames.resource(value))));
        mood = switch (moodName) {
            case "Tired" -> SpriteFrames.Clip.TIRED;
            case "Hungry" -> SpriteFrames.Clip.HUNGRY;
            default -> SpriteFrames.Clip.IDLE;
        };
        hat.setVisible(layers.contains(AppearanceLayer.HAT));
        bow.setVisible(layers.contains(AppearanceLayer.BOW));
        play(mood, true);
    }

    public void action(SpriteFrames.Clip clip) { play(clip, false); }

    private void play(SpriteFrames.Clip clip, boolean loop) {
        playback.stop(); playback.getKeyFrames().clear();
        currentClip = clip;
        List<Rectangle2D> frames = SpriteFrames.frames(type, clip);
        draw(frames.getFirst(), clip);
        for (int index = 1; index <= frames.size(); index++) {
            Rectangle2D frame = frames.get(index % frames.size());
            playback.getKeyFrames().add(new KeyFrame(Duration.millis(index * 240), event -> draw(frame, clip)));
        }
        playback.setCycleCount(loop ? Timeline.INDEFINITE : 2);
        playback.setOnFinished(loop ? null : event -> play(mood, true));
        playback.playFromStart();
    }

    private void draw(Rectangle2D frame, SpriteFrames.Clip clip) {
        double scale = 0.82;
        sprite.setViewport(frame);
        sprite.setFitWidth(frame.getWidth() * scale);
        sprite.setFitHeight(frame.getHeight() * scale);
        sprite.setLayoutX(40);
        double top = 220 - frame.getHeight() * scale;
        sprite.setLayoutY(top);
        boolean sleepingOshawott = clip == SpriteFrames.Clip.SLEEP && type == PetType.OSHAWOTT;
        hat.setLayoutX(sleepingOshawott ? 60 : type == PetType.OSHAWOTT ? 91 : 87);
        hat.setLayoutY(top + (sleepingOshawott ? -52 : clip == SpriteFrames.Clip.SLEEP ? 1 : -24));
        bow.setLayoutX(type == PetType.OSHAWOTT ? 106 : 104);
        bow.setLayoutY(clip == SpriteFrames.Clip.SLEEP ? 183 : top + frame.getHeight() * scale * 0.62);
    }

    SpriteFrames.Clip currentClip() { return currentClip; }
    @Override public void close() { playback.stop(); playback.setOnFinished(null); }
}
