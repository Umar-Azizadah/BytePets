package bytepets.domain.factory;

import bytepets.domain.Pet;
import bytepets.domain.PetType;

public final class KirbyCreator extends PetCreator {
    @Override
    protected Pet createPet(String nickname) {
        return new Pet(PetType.KIRBY, nickname, 50, 80, 60, 20);
    }
}
