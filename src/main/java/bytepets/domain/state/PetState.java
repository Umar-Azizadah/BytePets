package bytepets.domain.state;

import bytepets.domain.play.PlayStrategy;

/** Mood-dependent behavior, separate from activity costs and rewards. */
public interface PetState {
    String name();

    boolean permits(PlayStrategy strategy);

    String responseTone();
}
