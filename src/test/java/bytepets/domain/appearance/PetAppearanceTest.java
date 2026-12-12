package bytepets.domain.appearance;

import bytepets.domain.PetType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class PetAppearanceTest {
    @ParameterizedTest
    @EnumSource(PetType.class)
    void baseAndIndividualAccessoriesUseTheSameAppearanceInterface(PetType type) {
        PetAppearance base = new BaseAppearance(type, "Buddy");
        AppearanceLayer character = type == PetType.OSHAWOTT ? AppearanceLayer.OSHAWOTT : AppearanceLayer.KIRBY;

        assertEquals(List.of(character), base.layers());
        assertTrue(base.description().contains("Buddy"));
        assertEquals(List.of(character, AppearanceLayer.HAT), new HatDecorator(base).layers());
        assertEquals(List.of(character, AppearanceLayer.BOW), new BowDecorator(base).layers());
        assertEquals(base.description() + " with a hat", new HatDecorator(base).description());
        assertEquals(base.description() + " with a bow", new BowDecorator(base).description());
    }

    @Test
    void stackedDecoratorsReallyDelegateBothOperations() {
        AtomicInteger descriptions = new AtomicInteger();
        AtomicInteger layers = new AtomicInteger();
        PetAppearance customBase = new PetAppearance() {
            public String description() {
                descriptions.incrementAndGet();
                return "Custom base";
            }
            public List<AppearanceLayer> layers() {
                layers.incrementAndGet();
                return List.of(AppearanceLayer.KIRBY);
            }
        };
        PetAppearance decorated = new BowDecorator(new HatDecorator(customBase));

        assertEquals("Custom base with a hat with a bow", decorated.description());
        assertEquals(List.of(AppearanceLayer.KIRBY, AppearanceLayer.HAT, AppearanceLayer.BOW), decorated.layers());
        assertEquals(1, descriptions.get());
        assertEquals(1, layers.get());
        assertThrows(UnsupportedOperationException.class, () -> decorated.layers().clear());
    }
}
