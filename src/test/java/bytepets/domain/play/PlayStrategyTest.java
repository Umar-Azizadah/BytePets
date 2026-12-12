package bytepets.domain.play;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayStrategyTest {
    @Test
    void activitiesSupplyTheirSpecifiedCostsAndEffects() {
        PlayStrategy training = new TrainingStrategy();
        PlayStrategy gentle = new GentlePlayStrategy();

        assertAll(
                () -> assertEquals(20, training.energyCost()),
                () -> assertEquals(new PlayEffects(15, 20, 6), training.effects()),
                () -> assertEquals(5, gentle.energyCost()),
                () -> assertEquals(new PlayEffects(5, 5, 2), gentle.effects()));
    }

    @Test
    void effectsCannotIntroduceNegativeRewardsOrReversedCosts() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new PlayEffects(-1, 0, 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new PlayEffects(0, -1, 0)),
                () -> assertThrows(IllegalArgumentException.class, () -> new PlayEffects(0, 0, -1)));
    }
}
