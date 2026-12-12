package bytepets.domain;

import bytepets.domain.factory.KirbyCreator;
import bytepets.domain.factory.OshawottCreator;
import bytepets.domain.play.GentlePlayStrategy;
import bytepets.domain.play.TrainingStrategy;
import bytepets.domain.state.HappyState;
import bytepets.domain.state.HungryState;
import bytepets.domain.state.PetState;
import bytepets.domain.state.TiredState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class PetMoodTest {
    @ParameterizedTest
    @CsvSource({
            "0, 0, Tired", "20, 69, Tired", "20, 70, Tired", "20, 100, Tired",
            "21, 69, Happy", "21, 70, Hungry", "100, 69, Happy", "100, 100, Hungry"
    })
    void moodUsesEnergyThenHungerEvenAtZeroHappiness(int energy, int hunger, String expected) {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", hunger, 0, energy, 0);

        assertEquals(expected, pet.getState().name());
    }

    static Stream<Arguments> permissions() {
        return Stream.of(
                Arguments.of(new HappyState(), true, true),
                Arguments.of(new HungryState(), false, true),
                Arguments.of(new TiredState(), false, false));
    }

    @ParameterizedTest
    @MethodSource("permissions")
    void concreteStatesControlPlayPermission(PetState state, boolean training, boolean gentle) {
        assertAll(
                () -> assertEquals(training, state.permits(new TrainingStrategy())),
                () -> assertEquals(gentle, state.permits(new GentlePlayStrategy())));
    }

    @Test
    void statesHaveDistinctFeedbackTones() {
        assertEquals(3, Set.of(new HappyState().responseTone(), new HungryState().responseTone(),
                new TiredState().responseTone()).size());
    }

    @Test
    void adoptedCharactersStartHappy() {
        assertAll(
                () -> assertInstanceOf(HappyState.class, new OshawottCreator().adopt("Mizu").getState()),
                () -> assertInstanceOf(HappyState.class, new KirbyCreator().adopt("Poyo").getState()));
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void playSleepAndFeedRecomputeStateAndResponseTone(PetType type) {
        Pet pet = new Pet(type, "Buddy", 69, 50, 21, 100);

        assertTrue(pet.play(new TrainingStrategy()).success());
        assertInstanceOf(TiredState.class, pet.getState());
        assertTrue(pet.getLastActionMessage().endsWith(pet.getState().responseTone()));

        assertTrue(pet.sleep().success());
        assertInstanceOf(HungryState.class, pet.getState());
        assertTrue(pet.getLastActionMessage().endsWith(pet.getState().responseTone()));

        assertTrue(pet.feed().success());
        assertInstanceOf(HappyState.class, pet.getState());
        assertTrue(pet.getLastActionMessage().endsWith(pet.getState().responseTone()));
    }
}
