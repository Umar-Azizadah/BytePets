package bytepets.domain.appearance;

import bytepets.domain.PetType;

import java.util.List;
import java.util.Objects;

public final class BaseAppearance implements PetAppearance {
    private final PetType type;
    private final String nickname;

    public BaseAppearance(PetType type, String nickname) {
        this.type = Objects.requireNonNull(type);
        this.nickname = Objects.requireNonNull(nickname);
    }

    @Override
    public String description() {
        return nickname + " the " + (type == PetType.OSHAWOTT ? "Oshawott" : "Kirby");
    }

    @Override
    public List<AppearanceLayer> layers() {
        return List.of(type == PetType.OSHAWOTT ? AppearanceLayer.OSHAWOTT : AppearanceLayer.KIRBY);
    }
}
