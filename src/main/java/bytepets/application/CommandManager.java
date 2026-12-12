package bytepets.application;

import bytepets.application.command.PetCommand;
import bytepets.domain.ActionResult;
import bytepets.domain.Pet;
import bytepets.domain.PetMemento;

import java.util.Objects;

/** Caretaker of one opaque prior snapshot for one pet. */
public final class CommandManager {
    private final Pet pet;
    private PetMemento undoSnapshot;

    public CommandManager(Pet pet) {
        this.pet = Objects.requireNonNull(pet);
    }

    public ActionResult execute(PetCommand command) {
        Objects.requireNonNull(command);
        if (command.target() != pet) {
            return new ActionResult(false, "This action does not target the active pet.");
        }
        ActionResult validation = command.validate();
        if (!validation.success()) {
            return validation;
        }

        PetMemento candidate = pet.createMemento();
        ActionResult result = command.execute();
        if (result.success()) {
            undoSnapshot = candidate;
        }
        return result;
    }

    public ActionResult undo() {
        if (undoSnapshot == null) {
            return new ActionResult(false, "There is no action to undo.");
        }
        pet.restore(undoSnapshot);
        undoSnapshot = null;
        return new ActionResult(true, "Last action undone.");
    }

    public boolean canUndo() {
        return undoSnapshot != null;
    }
}
