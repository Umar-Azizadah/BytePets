package bytepets.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class PetTest {
    @ParameterizedTest
    @CsvSource({"OSHAWOTT, 0, 0, 0, 0", "KIRBY, 100, 100, 100, 2147483647"})
    void constructorAcceptsBoundaryValues(PetType type, int hunger, int happiness, int energy, int coins) {
        Pet pet = new Pet(type, " Buddy ", hunger, happiness, energy, coins);

        assertStats(pet, hunger, happiness, energy, coins);
        assertEquals("Buddy", pet.getNickname());
    }

    static Stream<Arguments> invalidStats() {
        return Stream.of(
                Arguments.of(-1, 50, 50, 20), Arguments.of(101, 50, 50, 20),
                Arguments.of(50, -1, 50, 20), Arguments.of(50, 101, 50, 20),
                Arguments.of(50, 50, -1, 20), Arguments.of(50, 50, 101, 20),
                Arguments.of(50, 50, 50, -1));
    }

    @ParameterizedTest
    @MethodSource("invalidStats")
    void constructorRejectsInvalidStats(int hunger, int happiness, int energy, int coins) {
        assertThrows(IllegalArgumentException.class,
                () -> new Pet(PetType.OSHAWOTT, "Buddy", hunger, happiness, energy, coins));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t\n", "abcdefghijklmnopqrstu"})
    void directConstructionAlsoValidatesTheName(String nickname) {
        assertThrows(IllegalArgumentException.class,
                () -> new Pet(PetType.KIRBY, nickname, 50, 80, 60, 20));
    }

    @Test
    void petTypeIsRequired() {
        assertThrows(NullPointerException.class, () -> new Pet(null, "Buddy", 50, 50, 50, 20));
    }

    @ParameterizedTest
    @CsvSource({"OSHAWOTT, 35", "KIRBY, 30"})
    void feedAppliesCostHappinessAndCharacterHungerReduction(PetType type, int expectedHunger) {
        Pet pet = new Pet(type, "Buddy", 60, 50, 40, 20);
        String previousMessage = pet.getLastActionMessage();

        ActionResult result = pet.feed();

        assertTrue(result.success());
        assertStats(pet, expectedHunger, 55, 40, 15);
        assertEquals(type, pet.getType());
        assertEquals("Buddy", pet.getNickname());
        assertEquals(result.message(), pet.getLastActionMessage());
        assertTrue(result.message().contains("Buddy"));
        assertNotEquals(previousMessage, result.message());
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void feedClampsStatsAndAcceptsExactlyFiveCoins(PetType type) {
        Pet pet = new Pet(type, "Buddy", 10, 98, 0, 5);

        assertTrue(pet.feed().success());

        assertStats(pet, 0, 100, 0, 0);
    }

    @ParameterizedTest
    @CsvSource({"OSHAWOTT, 0", "OSHAWOTT, 4", "KIRBY, 0", "KIRBY, 4"})
    void insufficientCoinsPreserveAllPetData(PetType type, int coins) {
        Pet pet = new Pet(type, "Buddy", 100, 50, 0, coins);
        List<Object> before = valuesOf(pet);

        ActionResult result = pet.feed();

        assertFalse(result.success());
        assertTrue(result.message().contains("5 coins"));
        assertEquals(before, valuesOf(pet));
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void feedingAtZeroHungerIsStillAnAllowedPurchase(PetType type) {
        Pet pet = new Pet(type, "Buddy", 0, 100, 100, 10);

        assertTrue(pet.feed().success());

        assertStats(pet, 0, 100, 100, 5);
    }

    @ParameterizedTest
    @CsvSource({"0, 30", "70, 100", "71, 100", "99, 100"})
    void sleepRestoresEnergyAndRaisesHunger(int initialEnergy, int expectedEnergy) {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 40, 50, initialEnergy, 20);

        ActionResult result = pet.sleep();

        assertTrue(result.success());
        assertStats(pet, 50, 50, expectedEnergy, 20);
        assertEquals(result.message(), pet.getLastActionMessage());
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void sleepRemainsAvailableAtMaximumHungerAndZeroCoins(PetType type) {
        Pet pet = new Pet(type, "Buddy", 100, 0, 0, 0);

        for (int count = 0; count < 4; count++) {
            assertTrue(pet.sleep().success());
        }

        assertStats(pet, 100, 0, 100, 0);
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void sleepClampsHunger(PetType type) {
        Pet pet = new Pet(type, "Buddy", 95, 50, 20, 0);

        assertTrue(pet.sleep().success());

        assertStats(pet, 100, 50, 50, 0);
    }

    @ParameterizedTest
    @EnumSource(PetType.class)
    void fullEnergySleepPreservesAllPetData(PetType type) {
        Pet pet = new Pet(type, "Buddy", 50, 50, 70, 10);
        pet.sleep();
        List<Object> before = valuesOf(pet);

        ActionResult result = pet.sleep();

        assertFalse(result.success());
        assertTrue(result.message().contains("full energy"));
        assertEquals(before, valuesOf(pet));
    }

    @Test
    void charactersHaveDifferentWelcomeFeedAndSleepResponses() {
        Pet oshawott = new Pet(PetType.OSHAWOTT, "Buddy", 50, 50, 50, 20);
        Pet kirby = new Pet(PetType.KIRBY, "Buddy", 50, 50, 50, 20);

        assertNotEquals(oshawott.getLastActionMessage(), kirby.getLastActionMessage());
        assertNotEquals(oshawott.feed().message(), kirby.feed().message());
        assertNotEquals(oshawott.sleep().message(), kirby.sleep().message());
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
                pet.getEnergy(), pet.getCoins(), pet.getLastActionMessage());
    }
}
