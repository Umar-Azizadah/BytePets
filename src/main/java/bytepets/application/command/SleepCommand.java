package bytepets.application.command;

import bytepets.domain.ActionResult;
import bytepets.domain.Pet;

import java.util.Objects;

public final class SleepCommand implements PetCommand {
    private final Pet pet;

    public SleepCommand(Pet pet) {
        this.pet = Objects.requireNonNull(pet);
    }

    @Override
    public Pet target() {
        return pet;
    }

    @Override
    public ActionResult validate() {
        return pet.validateSleep();
    }

    @Override
    public ActionResult execute() {
        return pet.sleep();
    }
}
