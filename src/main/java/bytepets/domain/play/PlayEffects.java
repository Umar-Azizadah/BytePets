package bytepets.domain.play;

/** Pure activity rewards/costs; energy cost is supplied separately by the strategy. */
public record PlayEffects(int hungerIncrease, int happinessIncrease, int coinReward) {
    public PlayEffects {
        if (hungerIncrease < 0 || happinessIncrease < 0 || coinReward < 0) {
            throw new IllegalArgumentException("Play effects must be nonnegative");
        }
    }
}
