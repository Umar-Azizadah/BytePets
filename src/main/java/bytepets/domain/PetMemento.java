package bytepets.domain;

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

    PetMemento(Pet pet) {
        originator = pet;
        type = pet.getType();
        nickname = pet.getNickname();
        hunger = pet.getHunger();
        happiness = pet.getHappiness();
        energy = pet.getEnergy();
        coins = pet.getCoins();
        lastActionMessage = pet.getLastActionMessage();
    }

    boolean belongsTo(Pet pet) {
        return originator == pet;
    }
}
