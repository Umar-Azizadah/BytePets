package bytepets.application;

import bytepets.application.command.FeedCommand;
import bytepets.domain.AccessoryType;
import bytepets.domain.Pet;
import bytepets.domain.PetType;
import bytepets.domain.observer.PetViewData;
import bytepets.domain.play.GentlePlayStrategy;
import bytepets.domain.play.TrainingStrategy;
import bytepets.persistence.PetSaveRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PetPersistenceAcceptanceTest {
    @TempDir
    Path directory;

    @ParameterizedTest
    @EnumSource(PetType.class)
    void customizedPetLoadsInFreshSessionAndKeepsItsCharacterBonus(PetType type) {
        PetSaveRepository repository = new PetSaveRepository(directory.resolve("pet.properties"));
        PetSession original = new PetSession(repository);
        original.adopt(type, "ぽよ 🐾");
        original.sleep();
        original.play(new GentlePlayStrategy());
        original.equip(AccessoryType.BOW, true);
        original.equip(AccessoryType.HAT, true);
        PetViewData saved = original.getView().orElseThrow();
        List<PetViewData> saveEvents = new ArrayList<>();
        original.addListener(saveEvents::add);

        assertTrue(original.save().success());
        assertEquals(saved, original.getView().orElseThrow());
        assertTrue(saveEvents.isEmpty());
        PetSession fresh = new PetSession(repository);
        List<PetViewData> loadedEvents = new ArrayList<>();
        fresh.addListener(loadedEvents::add);
        assertTrue(fresh.getView().isEmpty());
        assertTrue(fresh.load().success());
        assertEquals(withoutUndo(saved), fresh.getView().orElseThrow());
        assertEquals(List.of(withoutUndo(saved)), loadedEvents);
        assertFalse(fresh.undo().success());

        int beforeFeedHunger = fresh.getView().orElseThrow().hunger();
        assertTrue(fresh.feed().success());
        assertEquals(beforeFeedHunger - (type == PetType.KIRBY ? 30 : 25),
                fresh.getView().orElseThrow().hunger());
        int beforePlayCoins = fresh.getView().orElseThrow().coins();
        assertTrue(fresh.play(new TrainingStrategy()).success());
        assertEquals(beforePlayCoins + (type == PetType.OSHAWOTT ? 7 : 6),
                fresh.getView().orElseThrow().coins());
    }

    @ParameterizedTest
    @ValueSource(strings = {"missing", "truncated", "malformed", "unsupported", "invalid-accessory"})
    void failedLoadPreservesModelUndoAndEventCount(String problem) throws IOException {
        Path file = directory.resolve("pet.properties");
        PetSaveRepository repository = new PetSaveRepository(file);
        if (problem.equals("unsupported") || problem.equals("invalid-accessory")) {
            repository.save(new Pet(PetType.KIRBY, "Saved", 50, 80, 60, 20));
            String text = Files.readString(file);
            Files.writeString(file, problem.equals("unsupported")
                    ? text.replace("version=1", "version=99") : text.replace("accessories=", "accessories=SCARF"));
        } else if (!problem.equals("missing")) {
            Files.writeString(file, problem.equals("malformed") ? "nickname=\\uZZZZ" : "version=1");
        }
        PetSession session = new PetSession(repository);
        session.adopt(PetType.OSHAWOTT, "Active");
        PetViewData initial = session.getView().orElseThrow();
        session.equip(AccessoryType.HAT, true);
        PetViewData before = session.getView().orElseThrow();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);

        assertFalse(session.load().success());

        assertEquals(before, session.getView().orElseThrow());
        assertTrue(events.isEmpty());
        assertTrue(session.undo().success());
        assertEquals(initial, session.getView().orElseThrow());
        assertEquals(1, events.size());
    }

    @Test
    void failedLoadWithoutAPetLeavesTheSessionEmpty() {
        PetSession session = new PetSession(new PetSaveRepository(directory.resolve("missing.properties")));

        assertFalse(session.load().success());

        assertTrue(session.getView().isEmpty());
    }

    @Test
    void successfulLoadClearsOldHistoryAndRejectsCommandsForTheReplacedPet() throws IOException {
        PetSaveRepository repository = new PetSaveRepository(directory.resolve("pet.properties"));
        Pet saved = new Pet(PetType.KIRBY, "Saved", 50, 80, 60, 20);
        repository.save(saved);
        Pet old = new Pet(PetType.OSHAWOTT, "Old", 35, 60, 75, 20);
        PetSession session = new PetSession(old, repository);
        session.feed();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);

        assertTrue(session.load().success());

        assertEquals(PetViewData.from(saved, false), session.getView().orElseThrow());
        assertFalse(session.undo().success());
        assertFalse(session.execute(new FeedCommand(old)).success());
        assertEquals(1, events.size());
    }

    @Test
    void failedSavePreservesModelUndoAndThePreviousUsableSave() throws IOException {
        Path file = directory.resolve("pet.properties");
        PetSaveRepository repository = new PetSaveRepository(file);
        Pet saved = new Pet(PetType.KIRBY, "Saved", 50, 80, 60, 20);
        repository.save(saved);
        byte[] bytes = Files.readAllBytes(file);
        Pet cannotEncode = new Pet(PetType.OSHAWOTT, "\uD800", 35, 60, 75, 20);
        PetSession session = new PetSession(cannotEncode, repository);
        session.feed();
        PetViewData before = session.getView().orElseThrow();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);

        assertFalse(session.save().success());

        assertEquals(before, session.getView().orElseThrow());
        assertTrue(events.isEmpty());
        assertArrayEquals(bytes, Files.readAllBytes(file));
        assertEquals(PetViewData.from(saved, false), PetViewData.from(repository.load(), false));
        assertTrue(session.undo().success());
    }

    @Test
    void newAdoptionCannotOverwriteTheSaveUntilExplicitSave() {
        PetSaveRepository repository = new PetSaveRepository(directory.resolve("pet.properties"));
        PetSession session = new PetSession(repository);
        session.adopt(PetType.OSHAWOTT, "First");
        assertTrue(session.save().success());
        PetViewData first = session.getView().orElseThrow();
        session.feed();
        assertFalse(session.adopt(PetType.KIRBY, "Second", false).success());
        assertTrue(session.adopt(PetType.KIRBY, "Second", true).success());
        PetSession disk = new PetSession(repository);
        assertTrue(disk.load().success());
        assertEquals(first, disk.getView().orElseThrow());

        assertTrue(session.save().success());
        assertTrue(disk.load().success());
        assertEquals("Second", disk.getView().orElseThrow().nickname());
        assertEquals(PetType.KIRBY, disk.getView().orElseThrow().type());
    }

    @Test
    void savingWithoutAPetCreatesNoFileOrNotification() {
        Path file = directory.resolve("pet.properties");
        PetSession session = new PetSession(new PetSaveRepository(file));
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);

        assertFalse(session.save().success());

        assertFalse(Files.exists(file));
        assertTrue(events.isEmpty());
    }

    private static PetViewData withoutUndo(PetViewData view) {
        return new PetViewData(view.type(), view.nickname(), view.hunger(), view.happiness(), view.energy(),
                view.coins(), view.mood(), view.lastActionMessage(), false, view.accessories(),
                view.appearanceDescription(), view.layers());
    }
}
