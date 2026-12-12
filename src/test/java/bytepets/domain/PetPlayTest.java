package bytepets.domain;

import bytepets.domain.play.GentlePlayStrategy;
import bytepets.domain.play.PlayEffects;
import bytepets.domain.play.PlayStrategy;
import bytepets.domain.play.TrainingStrategy;
import bytepets.domain.state.HappyState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class PetPlayTest {
    @ParameterizedTest
    @CsvSource({"OSHAWOTT, 27", "KIRBY, 26"})
    void trainingAppliesBaseEffectsAndOshawottBonusOnce(PetType type, int expectedCoins) {
        Pet pet = new Pet(type, "Buddy", 40, 50, 80, 20);

        ActionResult result = pet.play(new TrainingStrategy());

        assertTrue(result.success());
        assertStats(pet, 55, 70, 60, expectedCoins);
        assertEquals(type, pet.getType());
        assertEquals("Buddy", pet.getNickname());
        assertEquals(result.message(), pet.getLastActionMessage());
        assertTrue(result.message().contains("Training"));
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void gentlePlayEarnsCoinsAtMaximumHungerAndHappiness(PetType type) {
        Pet pet = new Pet(type, "Buddy", 100, 100, 21, 0);

        assertTrue(pet.play(new GentlePlayStrategy()).success());

        assertStats(pet, 100, 100, 16, 2);
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void trainingClampsHappinessAndCanTransitionToHungry(PetType type) {
        Pet pet = new Pet(type, "Buddy", 69, 99, 100, 0);

        assertTrue(pet.play(new TrainingStrategy()).success());

        assertEquals(84, pet.getHunger());
        assertEquals(100, pet.getHappiness());
        assertEquals("Hungry", pet.getState().name());
    }

    static Stream<Arguments> blockedPlays() {
        return Stream.of(
                Arguments.of(20, 0, new TrainingStrategy()),
                Arguments.of(20, 0, new GentlePlayStrategy()),
                Arguments.of(0, 100, new TrainingStrategy()),
                Arguments.of(0, 100, new GentlePlayStrategy()),
                Arguments.of(21, 70, new TrainingStrategy()));
    }

    @ParameterizedTest
    @MethodSource("blockedPlays")
    void rejectedPlayAndValidationPreserveAllData(int energy, int hunger, PlayStrategy strategy) {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", hunger, 50, energy, 20);
        List<Object> before = valuesOf(pet);

        assertFalse(pet.validatePlay(strategy).success());
        ActionResult result = pet.play(strategy);

        assertFalse(result.success());
        assertTrue(result.message().contains(pet.getState().responseTone()));
        assertEquals(before, valuesOf(pet));
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void successfulValidationDoesNotApplyEffectsOrChangeState(PetType type) {
        Pet pet = new Pet(type, "Buddy", 50, 50, 50, 20);
        List<Object> before = valuesOf(pet);

        assertTrue(pet.validatePlay(new TrainingStrategy()).success());

        assertEquals(before, valuesOf(pet));
    }

    @ParameterizedTest
    @CsvSource({"29, false", "30, true"})
    void checksEnergyCostIndependentlyOfMood(int energy, boolean allowed) {
        // Test-only activity: a cost above the Tired threshold makes this branch reachable.
        PlayStrategy costFixture = new PlayStrategy() {
            public String name() { return "Cost check"; }
            public int energyCost() { return 30; }
            public PlayEffects effects() { return new PlayEffects(0, 0, 0); }
        };
        Pet pet = new Pet(PetType.KIRBY, "Buddy", 0, 50, energy, 0);
        List<Object> before = valuesOf(pet);

        assertInstanceOf(HappyState.class, pet.getState());
        assertEquals(allowed, pet.validatePlay(costFixture).success());
        assertEquals(before, valuesOf(pet));
        assertEquals(allowed, pet.play(costFixture).success());
        if (allowed) {
            assertEquals(0, pet.getEnergy());
        } else {
            assertEquals(before, valuesOf(pet));
        }
    }

    @Test
    void strategiesCanBeSwitchedOnTheSamePet() {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 0, 0, 100, 0);

        assertTrue(pet.play(new TrainingStrategy()).success());
        assertTrue(pet.play(new GentlePlayStrategy()).success());

        assertStats(pet, 20, 25, 75, 9);
    }

    @ParameterizedTest
    @CsvSource({
            "OSHAWOTT, 0, 100, 0, 100", "KIRBY, 0, 100, 0, 100",
            "OSHAWOTT, 21, 70, 0, 0", "KIRBY, 21, 70, 0, 0",
            "OSHAWOTT, 99, 0, 7, 50", "KIRBY, 99, 0, 7, 50",
            "OSHAWOTT, 100, 69, 20, 50", "KIRBY, 100, 69, 20, 50"
    })
    void restGentlePlayFeedRecoversWithoutUndoOrReplacement(
            PetType type, int energy, int hunger, int coins, int happiness) {
        Pet pet = new Pet(type, "Buddy", hunger, happiness, energy, coins);

        while (pet.getEnergy() < 100) {
            assertTrue(pet.sleep().success());
        }
        for (int count = 0; count < 5; count++) {
            assertTrue(pet.play(new GentlePlayStrategy()).success());
        }
        assertEquals(75, pet.getEnergy());
        assertEquals(coins + 10, pet.getCoins());
        assertTrue(pet.feed().success());
        assertTrue(pet.feed().success());

        assertEquals(coins, pet.getCoins());
        assertTrue(pet.getHunger() < 70);
        assertInstanceOf(HappyState.class, pet.getState());
        if (energy == 0 && hunger == 100) {
            assertEquals(type == PetType.OSHAWOTT ? 50 : 40, pet.getHunger());
        }
        assertTrue(pet.play(new TrainingStrategy()).success());
    }

    @ParameterizedTest
    @CsvSource({"OSHAWOTT, 7", "KIRBY, 6"})
    void trainingCanReachTheMaximumRepresentableCoinBalance(PetType type, int reward) {
        Pet pet = new Pet(type, "Buddy", 0, 0, 100, Integer.MAX_VALUE - reward);

        assertTrue(pet.play(new TrainingStrategy()).success());

        assertEquals(Integer.MAX_VALUE, pet.getCoins());
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void overflowingRewardIsRejectedBeforeAnyMutationAndSpendingAllowsPlayAgain(PetType type) {
        Pet pet = new Pet(type, "Buddy", 0, 0, 100, Integer.MAX_VALUE);
        List<Object> before = valuesOf(pet);

        assertFalse(pet.play(new TrainingStrategy()).success());
        assertFalse(pet.play(new GentlePlayStrategy()).success());
        assertEquals(before, valuesOf(pet));
        assertTrue(pet.feed().success());
        assertTrue(pet.play(new GentlePlayStrategy()).success());
    }

    @Test
    void nullActivityIsRejectedWithoutMutation() {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 0, 50, 100, 0);
        List<Object> before = valuesOf(pet);

        assertThrows(NullPointerException.class, () -> pet.play(null));

        assertEquals(before, valuesOf(pet));
    }

    private static void assertStats(Pet pet, int hunger, int happiness, int energy, int coins) {
        assertAll(
                () -> assertEquals(hunger, pet.getHunger(), "hunger"),
                () -> assertEquals(happiness, pet.getHappiness(), "happiness"),
                () -> assertEquals(energy, pet.getEnergy(), "energy"),
                () -> assertEquals(coins, pet.getCoins(), "coins"));
    }

    private static List<Object> valuesOf(Pet pet) {
        return List.of(pet.getType(), pet.getNickname(), pet.getHunger(), pet.getHappiness(),
                pet.getEnergy(), pet.getCoins(), pet.getLastActionMessage(), pet.getState());
    }
}
