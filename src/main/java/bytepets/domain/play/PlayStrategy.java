package bytepets.domain.play;

/** An activity supplies values, never direct access to a pet's mutable data. */
public interface PlayStrategy {
    String name();

    int energyCost();

    PlayEffects effects();
}
