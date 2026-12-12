package bytepets.application;

import bytepets.domain.AccessoryType;
import bytepets.domain.Pet;
import bytepets.domain.PetType;
import bytepets.domain.appearance.AppearanceLayer;
import bytepets.domain.observer.PetViewData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PetCustomizationAcceptanceTest {
    @ParameterizedTest
    @EnumSource(PetType.class)
    void selectionOrderDoesNotChangeLayerOrderAndUndoRebuildsAppearance(PetType type) {
        Pet pet = new Pet(type, "Buddy", 50, 50, 60, 20);
        PetSession session = new PetSession(pet);
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);
        AppearanceLayer character = type == PetType.OSHAWOTT ? AppearanceLayer.OSHAWOTT : AppearanceLayer.KIRBY;
        assertTrue(session.equip(AccessoryType.BOW, true).success());
        assertTrue(session.equip(AccessoryType.HAT, true).success());
        PetViewData bothBeforeRemoval = PetViewData.from(pet, false);
        assertEquals(List.of(character, AppearanceLayer.HAT, AppearanceLayer.BOW), bothBeforeRemoval.layers());
        assertEquals(Set.of(AccessoryType.HAT, AccessoryType.BOW), bothBeforeRemoval.accessories());
        assertTrue(session.equip(AccessoryType.HAT, false).success());
        assertEquals(List.of(character, AppearanceLayer.BOW), session.getView().orElseThrow().layers());
        assertTrue(session.undo().success());

        assertEquals(bothBeforeRemoval, session.getView().orElseThrow());
        assertEquals(4, events.size());
        assertFalse(events.getLast().canUndo());
        assertFalse(session.undo().success());
        assertEquals(4, events.size());
        assertEquals(Set.of(AccessoryType.BOW), events.getFirst().accessories());
    }

    @Test
    void unchangedSelectionKeepsThePreviousUndoAndEmitsNoEvent() {
        PetSession session = new PetSession();
        session.adopt(PetType.KIRBY, "Buddy");
        PetViewData original = session.getView().orElseThrow();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);
        assertFalse(session.equip(AccessoryType.BOW, false).success());
        assertTrue(session.equip(AccessoryType.HAT, true).success());
        PetViewData equipped = session.getView().orElseThrow();

        assertFalse(session.equip(AccessoryType.HAT, true).success());
        assertFalse(session.equip(AccessoryType.BOW, false).success());
        assertEquals(equipped, session.getView().orElseThrow());
        assertEquals(1, events.size());
        assertTrue(session.undo().success());
        assertEquals(original, session.getView().orElseThrow());
        assertEquals(2, events.size());
    }

    @Test
    void customizingWithoutAPetIsUnavailable() {
        PetSession session = new PetSession();

        assertFalse(session.equip(AccessoryType.HAT, true).success());

        assertTrue(session.getView().isEmpty());
    }
}
