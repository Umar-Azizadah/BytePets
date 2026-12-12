package bytepets.domain.appearance;

import java.util.List;
import java.util.Objects;
import java.util.ArrayList;

/** Both operations delegate to the wrapped appearance before the accessory extends them. */
public abstract class AccessoryDecorator implements PetAppearance {
    protected final PetAppearance wrapped;

    protected AccessoryDecorator(PetAppearance wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped);
    }

    protected List<AppearanceLayer> appendLayer(AppearanceLayer layer) {
        List<AppearanceLayer> result = new ArrayList<>(wrapped.layers());
        result.add(layer);
        return List.copyOf(result);
    }
}
