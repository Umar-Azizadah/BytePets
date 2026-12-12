package bytepets.application.command;

import bytepets.domain.ActionResult;
import bytepets.domain.Pet;
import bytepets.domain.play.PlayStrategy;

import java.util.Objects;

public final class PlayCommand implements PetCommand {
    private final Pet pet;
    private final PlayStrategy strategy;

    public PlayCommand(Pet pet, PlayStrategy strategy) {
        this.pet = Objects.requireNonNull(pet);
        this.strategy = Objects.requireNonNull(strategy);
    }

    @Override
    public Pet target() {
        return pet;
    }

    @Override
    public ActionResult validate() {
        return pet.validatePlay(strategy);
    }

    @Override
    public ActionResult execute() {
        return pet.play(strategy);
    }
}
