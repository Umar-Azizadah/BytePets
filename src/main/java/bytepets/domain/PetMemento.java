package bytepets.domain;

import java.util.Set;

/** Immutable snapshot: only the domain package can inspect its stored values. */
public final class PetMemento {
    private final Pet originator;
    final PetType type;
    final String nickname;
    final int hunger;
    final int happiness;
    final int energy;
    final int coins;
    final String lastActionMessage;
    final Set<AccessoryType> accessories;

    PetMemento(Pet pet) {
        originator = pet;
        type = pet.getType();
        nickname = pet.getNickname();
        hunger = pet.getHunger();
        happiness = pet.getHappiness();
        energy = pet.getEnergy();
        coins = pet.getCoins();
        lastActionMessage = pet.getLastActionMessage();
        accessories = Set.copyOf(pet.getAccessories());
    }

    boolean belongsTo(Pet pet) {
        return originator == pet;
    }
}
