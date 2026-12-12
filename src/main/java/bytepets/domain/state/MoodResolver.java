package bytepets.domain.state;

import bytepets.domain.Pet;

/** Selects a State; permission and feedback behavior live in the State objects. */
public final class MoodResolver {
    private MoodResolver() {
    }

    public static PetState resolve(Pet pet) {
        if (pet.getEnergy() <= 20) {
            return new TiredState();
        }
        if (pet.getHunger() >= 70) {
            return new HungryState();
        }
        return new HappyState();
    }
}
