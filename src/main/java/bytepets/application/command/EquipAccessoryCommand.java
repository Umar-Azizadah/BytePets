package bytepets.application.command;

import bytepets.domain.AccessoryType;
import bytepets.domain.ActionResult;
import bytepets.domain.Pet;

import java.util.Objects;

public final class EquipAccessoryCommand implements PetCommand {
    private final Pet pet;
    private final AccessoryType accessory;
    private final boolean selected;

    public EquipAccessoryCommand(Pet pet, AccessoryType accessory, boolean selected) {
        this.pet = Objects.requireNonNull(pet);
        this.accessory = Objects.requireNonNull(accessory);
        this.selected = selected;
    }

    @Override
    public Pet target() {
        return pet;
    }

    @Override
    public ActionResult validate() {
        return pet.validateEquip(accessory, selected);
    }

    @Override
    public ActionResult execute() {
        return pet.equip(accessory, selected);
    }
}
