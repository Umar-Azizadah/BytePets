package bytepets.domain.observer;

@FunctionalInterface
public interface PetListener {
    void onChanged(PetViewData view);
}
