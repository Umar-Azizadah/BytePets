package bytepets.domain.appearance;

import java.util.List;

public final class HatDecorator extends AccessoryDecorator {
    public HatDecorator(PetAppearance wrapped) {
        super(wrapped);
    }

    @Override
    public String description() {
        return wrapped.description() + " with a hat";
    }

    @Override
    public List<AppearanceLayer> layers() {
        return appendLayer(AppearanceLayer.HAT);
    }
}
