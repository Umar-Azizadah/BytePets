package bytepets.domain.observer;

import bytepets.domain.Pet;
import bytepets.domain.PetType;

/** Detached immutable data for rendering; includes the application's Undo availability. */
public record PetViewData(PetType type, String nickname, int hunger, int happiness,
                          int energy, int coins, String mood, String lastActionMessage,
                          boolean canUndo) {
    public static PetViewData from(Pet pet, boolean canUndo) {
        return new PetViewData(pet.getType(), pet.getNickname(), pet.getHunger(), pet.getHappiness(),
                pet.getEnergy(), pet.getCoins(), pet.getState().name(), pet.getLastActionMessage(), canUndo);
    }
}
