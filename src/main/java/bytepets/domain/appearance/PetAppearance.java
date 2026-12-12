package bytepets.domain.appearance;

import java.util.List;

public interface PetAppearance {
    String description();

    List<AppearanceLayer> layers();
}
