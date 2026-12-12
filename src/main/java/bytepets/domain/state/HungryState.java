package bytepets.domain.state;

import bytepets.domain.play.GentlePlayStrategy;
import bytepets.domain.play.PlayStrategy;

public final class HungryState implements PetState {
    @Override
    public String name() {
        return "Hungry";
    }

    @Override
    public boolean permits(PlayStrategy strategy) {
        return strategy instanceof GentlePlayStrategy;
    }

    @Override
    public String responseTone() {
        return "Feeling hungry; a snack would help.";
    }
}
