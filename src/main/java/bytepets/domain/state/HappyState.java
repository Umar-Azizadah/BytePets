package bytepets.domain.state;

import bytepets.domain.play.PlayStrategy;

public final class HappyState implements PetState {
    @Override
    public String name() {
        return "Happy";
    }

    @Override
    public boolean permits(PlayStrategy strategy) {
        return true;
    }

    @Override
    public String responseTone() {
        return "Ready for more fun!";
    }
}
