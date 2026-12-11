package bytepets.domain;

import java.util.Objects;

/** Mutable pet data and rules, independent of JavaFX and persistence. */
public final class Pet {
    private static final int MAX_STAT = 100;
    private static final int FOOD_COST = 5;

    private final PetType type;
    private final String nickname;
    private int hunger;
    private int happiness;
    private int energy;
    private int coins;
    private String lastActionMessage;

    /** Initial data must be valid; action effects are clamped instead of rejected. */
    public Pet(PetType type, String nickname, int hunger, int happiness, int energy, int coins) {
        this.type = Objects.requireNonNull(type, "Pet type is required");
        this.nickname = validateNickname(nickname);
        this.hunger = validateStat("Hunger", hunger);
        this.happiness = validateStat("Happiness", happiness);
        this.energy = validateStat("Energy", energy);
        if (coins < 0) {
            throw new IllegalArgumentException("Coins cannot be negative");
        }
        this.coins = coins;
        this.lastActionMessage = type == PetType.OSHAWOTT
                ? this.nickname + " the Oshawott is ready for an adventure!"
                : this.nickname + " the Kirby says poyo! Let's find a snack.";
    }

    public ActionResult feed() {
        if (coins < FOOD_COST) {
            return new ActionResult(false, "Feeding costs 5 coins. Earn more through play.");
        }

        coins -= FOOD_COST;
        hunger = clampStat(hunger - feedingHungerReduction());
        happiness = clampStat(happiness + 5);
        return completeAction(type == PetType.OSHAWOTT
                ? nickname + " munches happily, ready for more training!"
                : nickname + " cheers: poyo! That snack really hit the spot!");
    }

    /** Rest is free at every hunger level, including when the player has no coins. */
    public ActionResult sleep() {
        if (energy == MAX_STAT) {
            return new ActionResult(false, nickname + " already has full energy.");
        }

        energy = clampStat(energy + 30);
        hunger = clampStat(hunger + 10);
        return completeAction(type == PetType.OSHAWOTT
                ? nickname + " curls up for a rest before the next adventure."
                : nickname + " takes a cozy nap and dreams about snacks.");
    }

    private int feedingHungerReduction() {
        return type == PetType.KIRBY ? 30 : 25;
    }

    private ActionResult completeAction(String message) {
        lastActionMessage = message;
        return new ActionResult(true, message);
    }

    private static String validateNickname(String nickname) {
        if (nickname == null) {
            throw new IllegalArgumentException("Nickname is required");
        }
        String trimmed = nickname.strip();
        int length = trimmed.codePointCount(0, trimmed.length());
        if (length < 1 || length > 20) {
            throw new IllegalArgumentException("Nickname must contain 1 to 20 characters");
        }
        return trimmed;
    }

    private static int validateStat(String name, int value) {
        if (value < 0 || value > MAX_STAT) {
            throw new IllegalArgumentException(name + " must be between 0 and 100");
        }
        return value;
    }

    private static int clampStat(int value) {
        return Math.max(0, Math.min(MAX_STAT, value));
    }

    public PetType getType() {
        return type;
    }

    public String getNickname() {
        return nickname;
    }

    public int getHunger() {
        return hunger;
    }

    public int getHappiness() {
        return happiness;
    }

    public int getEnergy() {
        return energy;
    }

    public int getCoins() {
        return coins;
    }

    public String getLastActionMessage() {
        return lastActionMessage;
    }
}
