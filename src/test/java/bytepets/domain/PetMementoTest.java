package bytepets.domain;

import bytepets.domain.observer.PetViewData;
import bytepets.domain.play.TrainingStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PetMementoTest {
    @Test
    void snapshotRemainsStableAcrossLaterChangesAndRestoresThePriorMessageAndMood() {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 69, 98, 21, 5);
        PetViewData original = PetViewData.from(pet, false);
        PetMemento snapshot = pet.createMemento();

        pet.play(new TrainingStrategy());
        assertEquals("Tired", pet.getState().name());
        pet.sleep();
        pet.feed();
        pet.restore(snapshot);
        assertEquals(original, PetViewData.from(pet, false));

        pet.feed();
        pet.restore(snapshot);
        assertEquals(original, PetViewData.from(pet, false));
    }

    @Test
    void snapshotCannotBeAppliedToAnotherPetEvenWithTheSameTypeAndNickname() {
        Pet first = new Pet(PetType.KIRBY, "Buddy", 50, 80, 60, 20);
        Pet second = new Pet(PetType.KIRBY, "Buddy", 10, 20, 30, 5);
        PetViewData before = PetViewData.from(second, false);

        assertThrows(IllegalArgumentException.class, () -> second.restore(first.createMemento()));

        assertEquals(before, PetViewData.from(second, false));
    }

    @Test
    void nullSnapshotIsRejectedWithoutMutation() {
        Pet pet = new Pet(PetType.KIRBY, "Buddy", 50, 80, 60, 20);
        PetViewData before = PetViewData.from(pet, false);

        assertThrows(NullPointerException.class, () -> pet.restore(null));

        assertEquals(before, PetViewData.from(pet, false));
    }
}
