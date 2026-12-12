package bytepets.persistence;

import bytepets.domain.AccessoryType;
import bytepets.domain.Pet;
import bytepets.domain.PetType;
import bytepets.domain.appearance.AppearanceLayer;
import bytepets.domain.observer.PetViewData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class PetSaveRepositoryTest {
    @TempDir
    Path directory;

    @ParameterizedTest
    @EnumSource(PetType.class)
    void roundTripPreservesUnicodeAllFieldsAndOnlyTheSpecifiedSaveKeys(PetType type) throws IOException {
        Path file = directory.resolve("nested/pet.properties");
        PetSaveRepository repository = new PetSaveRepository(file);
        Pet original = new Pet(type, "ぽよ 🐾", 100, 0, 20, Integer.MAX_VALUE,
                Set.of(AccessoryType.BOW, AccessoryType.HAT), "前のメッセージ 🐾\nStill here.");

        repository.save(original);
        Pet loaded = repository.load();

        assertEquals(PetViewData.from(original, false), PetViewData.from(loaded, false));
        assertEquals("Tired", loaded.getState().name());
        assertNotSame(original, loaded);
        Properties stored = readProperties(file);
        assertEquals(Set.of("version", "type", "nickname", "hunger", "happiness", "energy", "coins",
                "accessories", "lastActionMessage"), stored.stringPropertyNames());
        assertEquals("HAT,BOW", stored.getProperty("accessories"));
        assertEquals("1", stored.getProperty("version"));
    }

    @Test
    void explicitSecondSaveReplacesTheSlotWithoutLeavingStagingFiles() throws IOException {
        Path file = directory.resolve("pet.properties");
        PetSaveRepository repository = new PetSaveRepository(file);
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 35, 60, 75, 20);
        repository.save(pet);
        pet.feed();
        pet.equip(AccessoryType.BOW, true);

        repository.save(pet);

        assertEquals(PetViewData.from(pet, false), PetViewData.from(repository.load(), false));
        try (Stream<Path> files = Files.list(directory)) {
            assertEquals(List.of(file), files.toList());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"version", "type", "nickname", "hunger", "happiness", "energy", "coins",
            "accessories", "lastActionMessage"})
    void missingRequiredFieldIsRejected(String key) throws IOException {
        Properties values = validProperties();
        values.remove(key);
        Path file = directory.resolve("pet.properties");
        writeProperties(file, values);

        assertThrows(IOException.class, () -> new PetSaveRepository(file).load());
    }

    static Stream<Arguments> invalidFields() {
        return Stream.of(
                Arguments.of("version", "2"), Arguments.of("type", "UNKNOWN"),
                Arguments.of("nickname", " "), Arguments.of("nickname", "🐾".repeat(21)),
                Arguments.of("hunger", "-1"), Arguments.of("hunger", "101"),
                Arguments.of("happiness", "-1"), Arguments.of("happiness", "101"),
                Arguments.of("energy", "-1"), Arguments.of("energy", "101"),
                Arguments.of("coins", "-1"), Arguments.of("coins", "2147483648"),
                Arguments.of("coins", "not-a-number"), Arguments.of("lastActionMessage", ""),
                Arguments.of("accessories", "SCARF"), Arguments.of("accessories", "HAT,HAT"),
                Arguments.of("accessories", "HAT,"));
    }

    @ParameterizedTest
    @MethodSource("invalidFields")
    void malformedOrUnsupportedValuesAreRejected(String key, String value) throws IOException {
        Properties values = validProperties();
        values.setProperty(key, value);
        Path file = directory.resolve("pet.properties");
        writeProperties(file, values);

        assertThrows(IOException.class, () -> new PetSaveRepository(file).load());
    }

    @Test
    void missingTruncatedMalformedPropertiesAndInvalidUtf8AreRejected() throws IOException {
        Path file = directory.resolve("pet.properties");
        PetSaveRepository repository = new PetSaveRepository(file);
        assertThrows(IOException.class, repository::load);
        Files.writeString(file, "version=1\ntype=KIRBY\n");
        assertThrows(IOException.class, repository::load);
        Files.writeString(file, "nickname=\\uZZZZ");
        assertThrows(IOException.class, repository::load);
        Files.write(file, new byte[]{(byte) 0xc3, 0x28});
        assertThrows(IOException.class, repository::load);
    }

    @Test
    void accessoryInputOrderIsNormalizedAndEmptySelectionIsSupported() throws IOException {
        Path file = directory.resolve("pet.properties");
        Properties values = validProperties();
        values.setProperty("accessories", "BOW,HAT");
        writeProperties(file, values);
        assertEquals(List.of(AppearanceLayer.KIRBY, AppearanceLayer.HAT, AppearanceLayer.BOW),
                PetViewData.from(new PetSaveRepository(file).load(), false).layers());

        values.setProperty("accessories", "");
        writeProperties(file, values);
        assertTrue(new PetSaveRepository(file).load().getAccessories().isEmpty());
    }

    @Test
    void serializationFailurePreservesOldSaveAndCleansUpTheStagedFile() throws IOException {
        Path file = directory.resolve("pet.properties");
        PetSaveRepository repository = new PetSaveRepository(file);
        Pet old = new Pet(PetType.KIRBY, "Saved", 50, 80, 60, 20);
        repository.save(old);
        byte[] originalBytes = Files.readAllBytes(file);
        // An unpaired surrogate cannot be encoded as UTF-8: a portable real write failure.
        Pet cannotEncode = new Pet(PetType.OSHAWOTT, "\uD800", 35, 60, 75, 20);

        assertThrows(IOException.class, () -> repository.save(cannotEncode));

        assertArrayEquals(originalBytes, Files.readAllBytes(file));
        assertEquals(PetViewData.from(old, false), PetViewData.from(repository.load(), false));
        try (Stream<Path> files = Files.list(directory)) {
            assertEquals(List.of(file), files.toList());
        }
    }

    @Test
    void pathWhoseParentIsAFileFailsWithoutChangingThatFile() throws IOException {
        Path blocked = directory.resolve("blocked");
        Files.writeString(blocked, "Keep this");
        PetSaveRepository repository = new PetSaveRepository(blocked.resolve("pet.properties"));

        assertThrows(IOException.class,
                () -> repository.save(new Pet(PetType.KIRBY, "Buddy", 50, 80, 60, 20)));

        assertEquals("Keep this", Files.readString(blocked));
    }

    private static Properties validProperties() {
        Properties result = new Properties();
        result.setProperty("version", "1");
        result.setProperty("type", "KIRBY");
        result.setProperty("nickname", "Buddy");
        result.setProperty("hunger", "50");
        result.setProperty("happiness", "80");
        result.setProperty("energy", "60");
        result.setProperty("coins", "20");
        result.setProperty("accessories", "");
        result.setProperty("lastActionMessage", "Saved message");
        return result;
    }

    private static void writeProperties(Path file, Properties values) throws IOException {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            values.store(writer, "Fixture");
        }
    }

    private static Properties readProperties(Path file) throws IOException {
        Properties values = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            values.load(reader);
        }
        return values;
    }
}
