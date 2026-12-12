package bytepets.domain.state;

import bytepets.domain.play.PlayStrategy;

public final class TiredState implements PetState {
    @Override
    public String name() {
        return "Tired";
    }

    @Override
    public boolean permits(PlayStrategy strategy) {
        return false;
    }

    @Override
    public String responseTone() {
        return "Feeling tired; time to rest.";
    }
}
