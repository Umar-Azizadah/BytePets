package bytepets.application.command;

import bytepets.domain.ActionResult;
import bytepets.domain.Pet;

/**
 * Commands bind a receiver and arguments; validate must not mutate the pet.
 * Execution reports success only for a committed model change, never a rejection or no-op.
 */
public interface PetCommand {
    Pet target();

    ActionResult validate();

    ActionResult execute();
}
