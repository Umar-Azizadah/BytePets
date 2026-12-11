package bytepets.domain.factory;

import bytepets.domain.Pet;
import bytepets.domain.PetType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class PetCreatorTest {
    static Stream<Arguments> characters() {
        return Stream.of(
                Arguments.of(new OshawottCreator(), PetType.OSHAWOTT, 35, 60, 75),
                Arguments.of(new KirbyCreator(), PetType.KIRBY, 50, 80, 60));
    }

    @ParameterizedTest
    @MethodSource("characters")
    void adoptionUsesCharacterDefaults(PetCreator creator, PetType type,
                                      int hunger, int happiness, int energy) {
        Pet pet = creator.adopt("Buddy");

        assertAll(
                () -> assertEquals(type, pet.getType()),
                () -> assertEquals("Buddy", pet.getNickname()),
                () -> assertEquals(hunger, pet.getHunger()),
                () -> assertEquals(happiness, pet.getHappiness()),
                () -> assertEquals(energy, pet.getEnergy()),
                () -> assertEquals(20, pet.getCoins()),
                () -> assertTrue(pet.getLastActionMessage().contains("Buddy")));
    }

    @ParameterizedTest
    @MethodSource("characters")
    void adoptionsAreIndependent(PetCreator creator) {
        Pet first = creator.adopt("First");
        Pet second = creator.adopt("Second");
        int secondHunger = second.getHunger();
        String secondMessage = second.getLastActionMessage();

        first.feed();

        assertAll(
                () -> assertNotSame(first, second),
                () -> assertEquals("Second", second.getNickname()),
                () -> assertEquals(secondHunger, second.getHunger()),
                () -> assertEquals(20, second.getCoins()),
                () -> assertEquals(secondMessage, second.getLastActionMessage()));
    }

    static Stream<String> validNicknames() {
        return Stream.of("A", "a".repeat(20), "🐾".repeat(20), "ぽよ", "  Mizu  ", "\u2003Mizu\u2003");
    }

    @ParameterizedTest
    @MethodSource("validNicknames")
    void bothCreatorsAcceptTrimmedUnicodeNames(String nickname) {
        assertAll(
                () -> assertEquals(nickname.strip(), new OshawottCreator().adopt(nickname).getNickname()),
                () -> assertEquals(nickname.strip(), new KirbyCreator().adopt(nickname).getNickname()));
    }

    static Stream<String> invalidNicknames() {
        return Stream.of(null, "", "   ", "\t\n", "a".repeat(21), "🐾".repeat(21));
    }

    @ParameterizedTest
    @MethodSource("invalidNicknames")
    void bothCreatorsRejectInvalidNames(String nickname) {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new OshawottCreator().adopt(nickname)),
                () -> assertThrows(IllegalArgumentException.class, () -> new KirbyCreator().adopt(nickname)));
    }
}
