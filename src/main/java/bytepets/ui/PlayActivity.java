package bytepets.ui;

import bytepets.domain.play.GentlePlayStrategy;
import bytepets.domain.play.PlayStrategy;
import bytepets.domain.play.TrainingStrategy;

/** Bounded presentation mapping; gameplay rules remain in the existing strategies and Pet. */
enum PlayActivity {
    TRAINING(new TrainingStrategy(), SpriteFrames.Clip.TRAINING),
    GENTLE_PLAY(new GentlePlayStrategy(), SpriteFrames.Clip.GENTLE);

    private final PlayStrategy strategy;
    private final SpriteFrames.Clip clip;

    PlayActivity(PlayStrategy strategy, SpriteFrames.Clip clip) {
        this.strategy = strategy;
        this.clip = clip;
    }

    String label() {
        return strategy.name();
    }

    PlayStrategy strategy() {
        return strategy;
    }

    SpriteFrames.Clip clip() {
        return clip;
    }
}
