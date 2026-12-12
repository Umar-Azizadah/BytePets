package bytepets.domain.play;

public final class GentlePlayStrategy implements PlayStrategy {
    @Override
    public String name() {
        return "Gentle Play";
    }

    @Override
    public int energyCost() {
        return 5;
    }

    @Override
    public PlayEffects effects() {
        return new PlayEffects(5, 5, 2);
    }
}
