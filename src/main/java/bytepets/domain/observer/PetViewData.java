package bytepets.domain.observer;

import bytepets.domain.Pet;
import bytepets.domain.PetType;
import bytepets.domain.AccessoryType;
import bytepets.domain.appearance.AppearanceLayer;
import bytepets.domain.appearance.BaseAppearance;
import bytepets.domain.appearance.BowDecorator;
import bytepets.domain.appearance.HatDecorator;
import bytepets.domain.appearance.PetAppearance;

import java.util.List;
import java.util.Set;

/** Detached immutable data for rendering; includes the application's Undo availability. */
public record PetViewData(PetType type, String nickname, int hunger, int happiness,
                          int energy, int coins, String mood, String lastActionMessage,
                          boolean canUndo, Set<AccessoryType> accessories,
                          String appearanceDescription, List<AppearanceLayer> layers) {
    public PetViewData {
        accessories = Set.copyOf(accessories);
        layers = List.copyOf(layers);
    }

    public static PetViewData from(Pet pet, boolean canUndo) {
        Set<AccessoryType> accessories = pet.getAccessories();
        PetAppearance appearance = new BaseAppearance(pet.getType(), pet.getNickname());
        if (accessories.contains(AccessoryType.HAT)) {
            appearance = new HatDecorator(appearance);
        }
        if (accessories.contains(AccessoryType.BOW)) {
            appearance = new BowDecorator(appearance);
        }
        return new PetViewData(pet.getType(), pet.getNickname(), pet.getHunger(), pet.getHappiness(),
                pet.getEnergy(), pet.getCoins(), pet.getState().name(), pet.getLastActionMessage(), canUndo,
                accessories, appearance.description(), appearance.layers());
    }
}
