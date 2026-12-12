package bytepets.domain;

import bytepets.domain.appearance.AppearanceLayer;
import bytepets.domain.observer.PetViewData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PetAccessoryTest {
    @ParameterizedTest
    @EnumSource(PetType.class)
    void customizationIsFreeAtAnyMoodAndCannotDuplicateAnAccessory(PetType type) {
        Pet pet = new Pet(type, "Buddy", 100, 0, 0, 0);
        PetViewData before = PetViewData.from(pet, false);
        assertTrue(pet.validateEquip(AccessoryType.HAT, true).success());
        assertEquals(before, PetViewData.from(pet, false));

        assertTrue(pet.equip(AccessoryType.HAT, true).success());
        PetViewData equipped = PetViewData.from(pet, false);
        assertFalse(pet.equip(AccessoryType.HAT, true).success());
        assertEquals(equipped, PetViewData.from(pet, false));
        assertEquals(Set.of(AccessoryType.HAT), pet.getAccessories());
        assertEquals(100, pet.getHunger());
        assertEquals(0, pet.getHappiness());
        assertEquals(0, pet.getEnergy());
        assertEquals(0, pet.getCoins());
        assertEquals("Tired", pet.getState().name());
    }

    @Test
    void accessorySnapshotIsIndependentOfLaterChangesAndRestoresTheMessage() {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 35, 60, 75, 20);
        pet.equip(AccessoryType.HAT, true);
        PetViewData original = PetViewData.from(pet, false);
        PetMemento snapshot = pet.createMemento();
        pet.equip(AccessoryType.BOW, true);
        pet.equip(AccessoryType.HAT, false);

        pet.restore(snapshot);

        assertEquals(original, PetViewData.from(pet, false));
        pet.equip(AccessoryType.HAT, false);
        pet.restore(snapshot);
        assertEquals(original, PetViewData.from(pet, false));
        assertThrows(UnsupportedOperationException.class, () -> pet.getAccessories().clear());
    }

    @Test
    void loadedModelCopiesTheAccessorySetAndKeepsTheSavedMessage() {
        Set<AccessoryType> source = EnumSet.of(AccessoryType.HAT);
        Pet pet = new Pet(PetType.KIRBY, "Buddy", 70, 80, 21, 20, source, "Saved message");
        source.add(AccessoryType.BOW);

        assertEquals(Set.of(AccessoryType.HAT), pet.getAccessories());
        assertEquals("Saved message", pet.getLastActionMessage());
        assertEquals("Hungry", pet.getState().name());
        assertThrows(IllegalArgumentException.class,
                () -> new Pet(PetType.KIRBY, "Buddy", 50, 80, 60, 20, Set.of(), " "));
    }

    @Test
    void viewCopiesCollectionsProvidedToItsConstructor() {
        Set<AccessoryType> accessories = EnumSet.of(AccessoryType.HAT);
        List<AppearanceLayer> layers = new ArrayList<>(List.of(AppearanceLayer.KIRBY, AppearanceLayer.HAT));
        PetViewData view = new PetViewData(PetType.KIRBY, "Buddy", 50, 80, 60, 20,
                "Happy", "Message", false, accessories, "Description", layers);
        accessories.clear();
        layers.clear();

        assertEquals(Set.of(AccessoryType.HAT), view.accessories());
        assertEquals(List.of(AppearanceLayer.KIRBY, AppearanceLayer.HAT), view.layers());
        assertThrows(UnsupportedOperationException.class, () -> view.accessories().clear());
        assertThrows(UnsupportedOperationException.class, () -> view.layers().clear());
    }
}
