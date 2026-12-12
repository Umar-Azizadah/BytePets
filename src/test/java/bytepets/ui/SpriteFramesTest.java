package bytepets.ui;

import bytepets.domain.PetType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

class SpriteFramesTest {
    @ParameterizedTest @EnumSource(PetType.class)
    void everyClipStaysInsideItsTransparentSourceSheet(PetType type) throws Exception {
        var image = ImageIO.read(SpriteFramesTest.class.getResource(SpriteFrames.resource(type)));
        assertNotNull(image);
        assertTrue(image.getColorModel().hasAlpha());
        for (var clip : SpriteFrames.Clip.values()) {
            var frames = SpriteFrames.frames(type, clip);
            assertFalse(frames.isEmpty());
            for (var frame : frames) {
                assertTrue(frame.getMinX() >= 0 && frame.getMinY() >= 0);
                assertTrue(frame.getMaxX() <= image.getWidth() && frame.getMaxY() <= image.getHeight());
                assertTrue(frame.getWidth() > 0 && frame.getHeight() > 0);
            }
        }
    }
}
