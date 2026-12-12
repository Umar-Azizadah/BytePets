package bytepets.domain.play;

public final class TrainingStrategy implements PlayStrategy {
    @Override
    public String name() {
        return "Training";
    }

    @Override
    public int energyCost() {
        return 20;
    }

    @Override
    public PlayEffects effects() {
        return new PlayEffects(15, 20, 6);
    }
}
