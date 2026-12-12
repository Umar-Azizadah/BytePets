package bytepets.application;

import bytepets.application.command.FeedCommand;
import bytepets.application.command.PetCommand;
import bytepets.application.command.PlayCommand;
import bytepets.application.command.SleepCommand;
import bytepets.domain.ActionResult;
import bytepets.domain.Pet;
import bytepets.domain.PetType;
import bytepets.domain.observer.PetViewData;
import bytepets.domain.play.GentlePlayStrategy;
import bytepets.domain.play.TrainingStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CommandManagerTest {
    @ParameterizedTest
    @CsvSource({
            "OSHAWOTT, FEED", "KIRBY, FEED", "OSHAWOTT, TRAINING", "KIRBY, TRAINING",
            "OSHAWOTT, GENTLE", "KIRBY, GENTLE", "OSHAWOTT, SLEEP", "KIRBY, SLEEP"
    })
    void everyCommandValidatesWithoutMutationAndUndoRestoresCompletePriorData(PetType type, String action) {
        Pet pet = new Pet(type, "Buddy", 10, 98, 90, 20);
        CommandManager manager = new CommandManager(pet);
        PetCommand command = commandFor(action, pet);
        PetViewData before = PetViewData.from(pet, false);

        assertSame(pet, command.target());
        assertTrue(command.validate().success());
        assertEquals(before, PetViewData.from(pet, false));
        assertTrue(manager.execute(command).success());
        assertNotEquals(before, PetViewData.from(pet, false));
        assertTrue(manager.canUndo());
        assertTrue(manager.undo().success());
        assertFalse(manager.canUndo());
        assertEquals(before, PetViewData.from(pet, false));
        assertFalse(manager.undo().success());
    }

    @Test
    void onlyTheLatestSuccessfulActionIsUndoable() {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 40, 50, 60, 20);
        CommandManager manager = new CommandManager(pet);
        assertTrue(manager.execute(new FeedCommand(pet)).success());
        PetViewData afterFeed = PetViewData.from(pet, false);
        assertTrue(manager.execute(new PlayCommand(pet, new GentlePlayStrategy())).success());

        assertTrue(manager.undo().success());

        assertEquals(afterFeed, PetViewData.from(pet, false));
        assertFalse(manager.undo().success());
    }

    @Test
    void failedActionPreservesThePreviousUndoSlot() {
        Pet pet = new Pet(PetType.KIRBY, "Buddy", 50, 80, 60, 5);
        CommandManager manager = new CommandManager(pet);
        PetViewData original = PetViewData.from(pet, false);
        manager.execute(new FeedCommand(pet));
        PetViewData afterFeed = PetViewData.from(pet, true);

        assertFalse(manager.execute(new FeedCommand(pet)).success());
        assertEquals(afterFeed, PetViewData.from(pet, manager.canUndo()));
        assertTrue(manager.undo().success());
        assertEquals(original, PetViewData.from(pet, false));
    }

    @Test
    void fullEnergyNoOpPreservesThePreviousUndoSlot() {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 30, 50, 70, 20);
        CommandManager manager = new CommandManager(pet);
        PetViewData before = PetViewData.from(pet, false);
        manager.execute(new SleepCommand(pet));

        assertFalse(manager.execute(new SleepCommand(pet)).success());
        assertTrue(manager.undo().success());

        assertEquals(before, PetViewData.from(pet, false));
    }

    @Test
    void failureDuringExecutionDoesNotInstallTheCandidateSnapshot() {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 30, 50, 70, 20);
        CommandManager manager = new CommandManager(pet);
        PetViewData original = PetViewData.from(pet, false);
        manager.execute(new FeedCommand(pet));
        PetCommand rejectedAtExecution = new PetCommand() {
            public Pet target() { return pet; }
            public ActionResult validate() { return new ActionResult(true, "Ready"); }
            public ActionResult execute() { return new ActionResult(false, "Rejected"); }
        };

        assertFalse(manager.execute(rejectedAtExecution).success());
        assertTrue(manager.undo().success());

        assertEquals(original, PetViewData.from(pet, false));
    }

    @Test
    void commandForAnotherReceiverCannotMutateEitherPetOrReplaceHistory() {
        Pet pet = new Pet(PetType.OSHAWOTT, "Buddy", 30, 50, 70, 20);
        Pet other = new Pet(PetType.OSHAWOTT, "Buddy", 30, 50, 70, 20);
        CommandManager manager = new CommandManager(pet);
        manager.execute(new FeedCommand(pet));
        PetViewData before = PetViewData.from(pet, true);
        PetViewData otherBefore = PetViewData.from(other, false);

        assertFalse(manager.execute(new FeedCommand(other)).success());

        assertEquals(before, PetViewData.from(pet, manager.canUndo()));
        assertEquals(otherBefore, PetViewData.from(other, false));
    }

    @ParameterizedTest
    @CsvSource({"TRAINING, 69, 21", "FEED, 70, 80", "SLEEP, 100, 0"})
    void undoRecomputesMoodAfterAnActionCrossesAThreshold(String action, int hunger, int energy) {
        Pet pet = new Pet(PetType.KIRBY, "Buddy", hunger, 50, energy, 20);
        CommandManager manager = new CommandManager(pet);
        PetViewData original = PetViewData.from(pet, false);

        assertTrue(manager.execute(commandFor(action, pet)).success());
        assertNotEquals(original.mood(), pet.getState().name());
        assertTrue(manager.undo().success());

        assertEquals(original, PetViewData.from(pet, false));
    }

    @Test
    void undoWithNoHistoryLeavesThePetUnchanged() {
        Pet pet = new Pet(PetType.KIRBY, "Buddy", 50, 80, 60, 20);
        CommandManager manager = new CommandManager(pet);
        PetViewData before = PetViewData.from(pet, false);

        assertFalse(manager.undo().success());

        assertEquals(before, PetViewData.from(pet, false));
    }

    private static PetCommand commandFor(String action, Pet pet) {
        return switch (action) {
            case "FEED" -> new FeedCommand(pet);
            case "TRAINING" -> new PlayCommand(pet, new TrainingStrategy());
            case "GENTLE" -> new PlayCommand(pet, new GentlePlayStrategy());
            case "SLEEP" -> new SleepCommand(pet);
            default -> throw new IllegalArgumentException(action);
        };
    }
}
