package bytepets.domain;

import bytepets.domain.play.PlayEffects;
import bytepets.domain.play.PlayStrategy;
import bytepets.domain.play.TrainingStrategy;
import bytepets.domain.state.MoodResolver;
import bytepets.domain.state.PetState;

import java.util.Objects;
import java.util.EnumSet;
import java.util.Set;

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
    private PetState state;
    private final EnumSet<AccessoryType> accessories = EnumSet.noneOf(AccessoryType.class);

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
        this.state = MoodResolver.resolve(this);
        this.lastActionMessage = type == PetType.OSHAWOTT
                ? this.nickname + " the Oshawott is ready for an adventure!"
                : this.nickname + " the Kirby says poyo! Let's find a snack.";
    }

    /** Complete, validated model values for loading; no commands or history are reconstructed. */
    public Pet(PetType type, String nickname, int hunger, int happiness, int energy, int coins,
               Set<AccessoryType> accessories, String lastActionMessage) {
        this(type, nickname, hunger, happiness, energy, coins);
        Set<AccessoryType> copy = Set.copyOf(accessories);
        if (lastActionMessage == null || lastActionMessage.isBlank()) {
            throw new IllegalArgumentException("Successful message is required");
        }
        this.accessories.addAll(copy);
        this.lastActionMessage = lastActionMessage;
    }

    public ActionResult validateFeed() {
        if (coins < FOOD_COST) {
            return new ActionResult(false, "Feeding costs 5 coins. Earn more through play.");
        }
        return new ActionResult(true, "Ready to feed.");
    }

    public ActionResult feed() {
        ActionResult validation = validateFeed();
        if (!validation.success()) {
            return validation;
        }

        coins -= FOOD_COST;
        hunger = clampStat(hunger - feedingHungerReduction());
        happiness = clampStat(happiness + 5);
        return completeAction(type == PetType.OSHAWOTT
                ? nickname + " munches happily, ready for more training!"
                : nickname + " cheers: poyo! That snack really hit the spot!");
    }

    public ActionResult validateSleep() {
        if (energy == MAX_STAT) {
            return new ActionResult(false, nickname + " already has full energy.");
        }
        return new ActionResult(true, "Ready to rest.");
    }

    /** Rest is free at every hunger level, including when the player has no coins. */
    public ActionResult sleep() {
        ActionResult validation = validateSleep();
        if (!validation.success()) {
            return validation;
        }

        energy = clampStat(energy + 30);
        hunger = clampStat(hunger + 10);
        return completeAction(type == PetType.OSHAWOTT
                ? nickname + " curls up for a rest before the next adventure."
                : nickname + " takes a cozy nap and dreams about snacks.");
    }

    /** Read-only eligibility check shared with PlayCommand. */
    public ActionResult validatePlay(PlayStrategy strategy) {
        Objects.requireNonNull(strategy, "Play activity is required");
        if (!state.permits(strategy)) {
            return new ActionResult(false,
                    nickname + " cannot do " + strategy.name() + " right now. " + state.responseTone());
        }
        if (strategy.energyCost() < 0) {
            throw new IllegalArgumentException("Activity energy cost cannot be negative");
        }
        if (energy < strategy.energyCost()) {
            return new ActionResult(false, strategy.name() + " needs " + strategy.energyCost() + " energy.");
        }
        long nextCoins = (long) coins + strategy.effects().coinReward() + trainingBonus(strategy);
        if (nextCoins > Integer.MAX_VALUE) {
            return new ActionResult(false, "Coin balance is full. Feed your pet before earning more coins.");
        }
        return new ActionResult(true, "Ready for " + strategy.name() + ".");
    }

    public ActionResult play(PlayStrategy strategy) {
        ActionResult validation = validatePlay(strategy);
        if (!validation.success()) {
            return validation;
        }

        PlayEffects effects = strategy.effects();
        energy = clampStat(energy - strategy.energyCost());
        hunger = clampStat((long) hunger + effects.hungerIncrease());
        happiness = clampStat((long) happiness + effects.happinessIncrease());
        coins = (int) ((long) coins + effects.coinReward() + trainingBonus(strategy));
        return completeAction(type == PetType.OSHAWOTT
                ? nickname + " gives " + strategy.name() + " an enthusiastic effort!"
                : nickname + " enjoys " + strategy.name() + ". Poyo!");
    }

    public ActionResult validateEquip(AccessoryType accessory, boolean selected) {
        Objects.requireNonNull(accessory, "Accessory is required");
        if (accessories.contains(accessory) == selected) {
            return new ActionResult(false, "Accessory selection is unchanged.");
        }
        return new ActionResult(true, "Ready to customize.");
    }

    public ActionResult equip(AccessoryType accessory, boolean selected) {
        ActionResult validation = validateEquip(accessory, selected);
        if (!validation.success()) {
            return validation;
        }
        if (selected) {
            accessories.add(accessory);
        } else {
            accessories.remove(accessory);
        }
        return completeAction(nickname + (selected ? " put on " : " removed ")
                + (accessory == AccessoryType.HAT ? "a hat." : "a bow."));
    }

    public Set<AccessoryType> getAccessories() {
        return Set.copyOf(accessories);
    }

    public PetMemento createMemento() {
        return new PetMemento(this);
    }

    public void restore(PetMemento memento) {
        Objects.requireNonNull(memento, "Snapshot is required");
        if (!memento.belongsTo(this)) {
            throw new IllegalArgumentException("Snapshot belongs to a different pet");
        }
        hunger = memento.hunger;
        happiness = memento.happiness;
        energy = memento.energy;
        coins = memento.coins;
        lastActionMessage = memento.lastActionMessage;
        accessories.clear();
        accessories.addAll(memento.accessories);
        state = MoodResolver.resolve(this);
    }

    private int trainingBonus(PlayStrategy strategy) {
        return type == PetType.OSHAWOTT && strategy instanceof TrainingStrategy ? 1 : 0;
    }

    private int feedingHungerReduction() {
        return type == PetType.KIRBY ? 30 : 25;
    }

    private ActionResult completeAction(String message) {
        state = MoodResolver.resolve(this);
        lastActionMessage = message + " " + state.responseTone();
        return new ActionResult(true, lastActionMessage);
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

    private static int clampStat(long value) {
        return (int) Math.max(0, Math.min(MAX_STAT, value));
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

    public PetState getState() {
        return state;
    }
}
