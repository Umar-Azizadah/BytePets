package bytepets.ui;

import bytepets.domain.PetType;
import javafx.geometry.Rectangle2D;
import java.util.List;
import java.util.stream.IntStream;

/** Coordinates in the supplied 1536 x 1024 sheets; no gameplay state lives here. */
public final class SpriteFrames {
    public enum Clip { IDLE, FEED, GENTLE, TRAINING, HUNGRY, TIRED, SLEEP }
    private SpriteFrames() { }

    public static List<Rectangle2D> frames(PetType type, Clip clip) {
        int row;
        int[] columns;
        switch (clip) {
            case IDLE -> { row = 0; columns = new int[]{0, 1, 2, 1}; }
            case FEED -> { row = 0; columns = new int[]{1, 2, 1, 2}; }
            case GENTLE -> { row = 1; columns = type == PetType.OSHAWOTT
                    ? new int[]{0, 1, 2, 3} : new int[]{0, 1, 2, 3, 4}; }
            case TRAINING -> { row = 2; columns = type == PetType.OSHAWOTT
                    ? new int[]{0, 1, 2, 3} : new int[]{0, 1, 2, 3, 4}; }
            case HUNGRY -> { row = 3; columns = new int[]{0, 1, 2, 1}; }
            case TIRED -> { row = 3; columns = new int[]{3, 2, 3}; }
            case SLEEP -> { row = type == PetType.OSHAWOTT ? 4 : 3;
                columns = type == PetType.OSHAWOTT ? new int[]{0, 1, 2, 3} : new int[]{4, 4}; }
            default -> throw new IllegalArgumentException("Unknown visual clip");
        }
        int[] y = type == PetType.OSHAWOTT ? new int[]{0, 235, 470, 685, 895}
                : new int[]{40, 280, 520, 770};
        int[] height = type == PetType.OSHAWOTT ? new int[]{215, 205, 200, 190, 125}
                : new int[]{205, 205, 205, 220};
        int start = type == PetType.OSHAWOTT ? 200 : 80;
        int step = type == PetType.OSHAWOTT ? 290 : 285;
        int selectedRow = row;
        return IntStream.of(columns).mapToObj(column ->
                new Rectangle2D(start + step * column, y[selectedRow], 280, height[selectedRow])).toList();
    }

    public static String resource(PetType type) {
        return "/bytepets/images/sprites/" + (type == PetType.OSHAWOTT ? "oshawott" : "kirby")
                + "SpriteSheet.png";
    }
}
