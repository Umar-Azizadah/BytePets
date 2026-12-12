package bytepets.domain.appearance;

import java.util.List;

public final class BowDecorator extends AccessoryDecorator {
    public BowDecorator(PetAppearance wrapped) {
        super(wrapped);
    }

    @Override
    public String description() {
        return wrapped.description() + " with a bow";
    }

    @Override
    public List<AppearanceLayer> layers() {
        return appendLayer(AppearanceLayer.BOW);
    }
}
