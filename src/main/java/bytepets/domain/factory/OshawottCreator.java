package bytepets.domain.factory;

import bytepets.domain.Pet;
import bytepets.domain.PetType;

public final class OshawottCreator extends PetCreator {
    @Override
    protected Pet createPet(String nickname) {
        return new Pet(PetType.OSHAWOTT, nickname, 35, 60, 75, 20);
    }
}
