package bytepets.application;

import bytepets.application.command.FeedCommand;
import bytepets.domain.Pet;
import bytepets.domain.PetType;
import bytepets.domain.observer.PetViewData;
import bytepets.domain.play.GentlePlayStrategy;
import bytepets.domain.play.TrainingStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Acceptance flows through the real session, commands, history and observers, without JavaFX. */
class PetSessionAcceptanceTest {
    @ParameterizedTest
    @CsvSource({"OSHAWOTT, 35, 60, 75", "KIRBY, 50, 80, 60"})
    void adoptsTheSelectedCharacterAndPublishesOneInitialView(
            PetType type, int hunger, int happiness, int energy) {
        PetSession session = new PetSession();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);

        assertTrue(session.adopt(type, " Buddy ").success());
        PetViewData view = session.getView().orElseThrow();

        assertAll(
                () -> assertEquals(type, view.type()),
                () -> assertEquals("Buddy", view.nickname()),
                () -> assertEquals(hunger, view.hunger()),
                () -> assertEquals(happiness, view.happiness()),
                () -> assertEquals(energy, view.energy()),
                () -> assertEquals(20, view.coins()),
                () -> assertEquals("Happy", view.mood()),
                () -> assertFalse(view.canUndo()),
                () -> assertEquals(List.of(view), events));
    }

    @ParameterizedTest
    @CsvSource({
            "OSHAWOTT, 0, 100, 0, 100", "KIRBY, 0, 100, 0, 100",
            "OSHAWOTT, 21, 70, 0, 0", "KIRBY, 21, 70, 0, 0",
            "OSHAWOTT, 99, 0, 7, 50", "KIRBY, 99, 0, 7, 50",
            "OSHAWOTT, 100, 69, 20, 50", "KIRBY, 100, 69, 20, 50"
    })
    void recoveryUsesRealSessionCommandsAndNotifications(
            PetType type, int energy, int hunger, int coins, int happiness) {
        PetSession session = new PetSession(new Pet(type, "Buddy", hunger, happiness, energy, coins));
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);

        int restCount = 0;
        while (session.getView().orElseThrow().energy() < 100) {
            assertTrue(session.sleep().success());
            restCount++;
        }
        for (int count = 0; count < 5; count++) {
            assertTrue(session.play(new GentlePlayStrategy()).success());
        }
        assertEquals(75, session.getView().orElseThrow().energy());
        assertEquals(coins + 10, session.getView().orElseThrow().coins());
        assertTrue(session.feed().success());
        assertTrue(session.feed().success());
        PetViewData recovered = session.getView().orElseThrow();

        if (energy == 0 && hunger == 100) {
            assertEquals(type == PetType.OSHAWOTT ? 50 : 40, recovered.hunger());
        }
        assertTrue(recovered.hunger() < 70);
        assertEquals(coins, recovered.coins());
        assertEquals("Happy", recovered.mood());
        assertEquals(restCount + 7, events.size());
        assertTrue(events.stream().allMatch(PetViewData::canUndo));
        assertTrue(session.play(new TrainingStrategy()).success());
        assertEquals(coins + (type == PetType.OSHAWOTT ? 7 : 6), session.getView().orElseThrow().coins());
        assertEquals(restCount + 8, events.size());
    }

    @Test
    void failedFeedAndFullEnergyRestPreserveProgressUndoAndEventCount() {
        PetSession session = new PetSession(new Pet(PetType.KIRBY, "Buddy", 50, 80, 100, 5));
        PetViewData initial = session.getView().orElseThrow();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);
        assertTrue(session.feed().success());
        PetViewData afterFeed = session.getView().orElseThrow();

        assertFalse(session.feed().success());
        assertFalse(session.sleep().success());
        assertEquals(afterFeed, session.getView().orElseThrow());
        assertEquals(1, events.size());
        assertTrue(session.undo().success());
        assertEquals(initial, session.getView().orElseThrow());
        assertEquals(2, events.size());
        assertFalse(session.undo().success());
        assertEquals(2, events.size());
    }

    @Test
    void blockedTrainingKeepsThePriorSuccessfulMessageAndUndo() {
        PetSession session = new PetSession(new Pet(PetType.OSHAWOTT, "Buddy", 100, 50, 30, 5));
        PetViewData initial = session.getView().orElseThrow();
        assertTrue(session.feed().success());
        PetViewData beforeFailure = session.getView().orElseThrow();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);

        assertFalse(session.play(new TrainingStrategy()).success());
        assertEquals(beforeFailure, session.getView().orElseThrow());
        assertTrue(events.isEmpty());
        assertTrue(session.undo().success());
        assertEquals(initial, session.getView().orElseThrow());
        assertEquals(1, events.size());
    }

    @Test
    void canceledOrInvalidReplacementPreservesHistoryAndConfirmedAdoptionClearsIt() {
        PetSession session = new PetSession();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);
        assertTrue(session.adopt(PetType.OSHAWOTT, "First").success());
        assertTrue(session.feed().success());
        PetViewData before = session.getView().orElseThrow();

        assertFalse(session.adopt(PetType.KIRBY, "Second").success());
        assertFalse(session.adopt(PetType.KIRBY, "Second", false).success());
        assertFalse(session.adopt(PetType.KIRBY, " ", true).success());
        assertFalse(session.adopt(null, "Second", true).success());
        assertEquals(before, session.getView().orElseThrow());
        assertEquals(2, events.size());

        assertTrue(session.adopt(PetType.KIRBY, "Second", true).success());
        assertEquals("Second", session.getView().orElseThrow().nickname());
        assertEquals(PetType.KIRBY, session.getView().orElseThrow().type());
        assertFalse(session.getView().orElseThrow().canUndo());
        assertFalse(session.undo().success());
        assertEquals(3, events.size());
    }

    @Test
    void actionsWithoutAnActivePetAreUnavailableWithoutNotifications() {
        PetSession session = new PetSession();
        List<PetViewData> events = new ArrayList<>();
        session.addListener(events::add);

        assertFalse(session.feed().success());
        assertFalse(session.sleep().success());
        assertFalse(session.play(new GentlePlayStrategy()).success());
        assertFalse(session.undo().success());
        assertFalse(session.adopt(PetType.OSHAWOTT, " ").success());
        assertTrue(session.getView().isEmpty());
        assertTrue(events.isEmpty());
    }

    @Test
    void commandsCapturedBeforeReplacementCannotAffectTheNewSessionPet() {
        Pet old = new Pet(PetType.OSHAWOTT, "Old", 30, 50, 70, 20);
        PetSession session = new PetSession(old);
        FeedCommand stale = new FeedCommand(old);
        assertTrue(session.adopt(PetType.KIRBY, "New", true).success());
        PetViewData before = session.getView().orElseThrow();

        assertFalse(session.execute(stale).success());

        assertEquals(before, session.getView().orElseThrow());
        assertEquals(20, old.getCoins());
    }
}
