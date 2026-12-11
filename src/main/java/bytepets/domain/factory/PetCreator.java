package bytepets.domain.factory;

import bytepets.domain.Pet;

/** Factory Method: adoption delegates character creation to an overridden method. */
public abstract class PetCreator {
    public final Pet adopt(String nickname) {
        return createPet(nickname);
    }

    protected abstract Pet createPet(String nickname);
}
