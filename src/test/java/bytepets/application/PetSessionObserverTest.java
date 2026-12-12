package bytepets.application;

import bytepets.domain.PetType;
import bytepets.domain.observer.PetListener;
import bytepets.domain.observer.PetViewData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PetSessionObserverTest {
    @Test
    void listenersSeeOneCompletedViewPerChangeAndCanUnsubscribe() {
        PetSession session = new PetSession();
        List<PetViewData> first = new ArrayList<>();
        List<PetViewData> second = new ArrayList<>();
        PetListener listener = view -> {
            assertEquals(view, session.getView().orElseThrow());
            first.add(view);
        };
        session.addListener(listener);
        session.addListener(listener);
        session.addListener(second::add);
        assertTrue(first.isEmpty());

        session.adopt(PetType.OSHAWOTT, "Buddy");
        session.feed();
        session.sleep();
        session.undo();
        session.undo(); // Empty history: no update.

        assertEquals(4, first.size());
        assertEquals(first, second);
        assertFalse(first.get(0).canUndo());
        assertTrue(first.get(1).canUndo());
        assertTrue(first.get(2).canUndo());
        assertFalse(first.get(3).canUndo());

        session.removeListener(listener);
        session.feed();
        assertEquals(4, first.size());
        assertEquals(5, second.size());
    }

    @Test
    void retainedViewsDoNotChangeWhenThePetOrHistoryChanges() {
        PetSession session = new PetSession();
        session.adopt(PetType.KIRBY, "Buddy");
        PetViewData before = session.getView().orElseThrow();

        session.feed();
        PetViewData after = session.getView().orElseThrow();

        assertEquals(20, before.coins());
        assertFalse(before.canUndo());
        assertEquals(15, after.coins());
        assertTrue(after.canUndo());
        session.undo();
        assertEquals(before, session.getView().orElseThrow());
        assertEquals(15, after.coins());
        assertTrue(after.canUndo());
    }

    @Test
    void removalDuringNotificationAppliesToSubsequentEvents() {
        PetSession session = new PetSession();
        List<PetViewData> second = new ArrayList<>();
        PetListener removed = second::add;
        session.addListener(view -> session.removeListener(removed));
        session.addListener(removed);

        session.adopt(PetType.KIRBY, "Buddy");
        session.feed();

        assertEquals(1, second.size());
        assertEquals(20, second.getFirst().coins());
    }

    @Test
    void faultyListenerCannotInvalidateACommittedActionOrBlockOtherListeners() {
        PetSession session = new PetSession();
        session.adopt(PetType.KIRBY, "Buddy");
        session.addListener(view -> { throw new IllegalStateException("Test callback failure"); });
        List<PetViewData> received = new ArrayList<>();
        session.addListener(received::add);

        assertTrue(session.feed().success());

        assertEquals(1, received.size());
        assertEquals(15, received.getFirst().coins());
        assertTrue(received.getFirst().canUndo());
    }
}
