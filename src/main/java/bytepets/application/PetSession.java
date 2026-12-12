package bytepets.application;

import bytepets.application.command.FeedCommand;
import bytepets.application.command.PetCommand;
import bytepets.application.command.PlayCommand;
import bytepets.application.command.SleepCommand;
import bytepets.application.command.EquipAccessoryCommand;
import bytepets.domain.AccessoryType;
import bytepets.domain.ActionResult;
import bytepets.domain.Pet;
import bytepets.domain.PetType;
import bytepets.domain.factory.KirbyCreator;
import bytepets.domain.factory.OshawottCreator;
import bytepets.domain.observer.PetListener;
import bytepets.domain.observer.PetViewData;
import bytepets.domain.play.PlayStrategy;
import bytepets.persistence.PetSaveRepository;

import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Application boundary: all future UI mutations pass through this session. */
public final class PetSession {
    private static final System.Logger LOGGER = System.getLogger(PetSession.class.getName());
    private final List<PetListener> listeners = new ArrayList<>();
    private Pet pet;
    private CommandManager commandManager;
    private final PetSaveRepository repository;

    public PetSession() {
        this(new PetSaveRepository());
    }

    public PetSession(PetSaveRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    // Package access supports explicit boundary-state fixtures without a player-facing debug API.
    PetSession(Pet initialPet) {
        this(initialPet, new PetSaveRepository());
    }

    PetSession(Pet initialPet, PetSaveRepository repository) {
        this(repository);
        install(Objects.requireNonNull(initialPet));
    }

    public ActionResult adopt(PetType type, String nickname) {
        return adopt(type, nickname, false);
    }

    public ActionResult adopt(PetType type, String nickname, boolean confirmReplacement) {
        if (type == null) {
            return new ActionResult(false, "Choose a character first.");
        }

        Pet candidate;
        try {
            candidate = switch (type) {
                case OSHAWOTT -> new OshawottCreator().adopt(nickname);
                case KIRBY -> new KirbyCreator().adopt(nickname);
            };
        } catch (IllegalArgumentException exception) {
            return new ActionResult(false, exception.getMessage());
        }
        if (pet != null && !confirmReplacement) {
            return new ActionResult(false, "Confirm replacement before adopting a new pet.");
        }

        install(candidate);
        publishChange();
        return new ActionResult(true, candidate.getLastActionMessage());
    }

    public ActionResult feed() {
        return pet == null ? noPet() : execute(new FeedCommand(pet));
    }

    public ActionResult play(PlayStrategy strategy) {
        return pet == null ? noPet() : execute(new PlayCommand(pet, strategy));
    }

    public ActionResult sleep() {
        return pet == null ? noPet() : execute(new SleepCommand(pet));
    }

    public ActionResult equip(AccessoryType accessory, boolean selected) {
        return pet == null ? noPet() : execute(new EquipAccessoryCommand(pet, accessory, selected));
    }

    public ActionResult save() {
        if (pet == null) {
            return noPet();
        }
        try {
            repository.save(pet);
            return new ActionResult(true, "Pet saved.");
        } catch (IOException exception) {
            return new ActionResult(false, "Could not save pet: " + exception.getMessage());
        }
    }

    public ActionResult load() {
        Pet candidate;
        try {
            candidate = repository.load();
        } catch (IOException exception) {
            return new ActionResult(false, "Could not load pet: " + exception.getMessage());
        }
        install(candidate);
        publishChange();
        return new ActionResult(true, "Pet loaded.");
    }

    public ActionResult execute(PetCommand command) {
        Objects.requireNonNull(command);
        if (pet == null) {
            return noPet();
        }
        ActionResult result = commandManager.execute(command);
        if (result.success()) {
            publishChange();
        }
        return result;
    }

    public ActionResult undo() {
        if (pet == null) {
            return noPet();
        }
        ActionResult result = commandManager.undo();
        if (result.success()) {
            publishChange();
        }
        return result;
    }

    public Optional<PetViewData> getView() {
        return pet == null ? Optional.empty()
                : Optional.of(PetViewData.from(pet, commandManager.canUndo()));
    }

    public void addListener(PetListener listener) {
        Objects.requireNonNull(listener);
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(PetListener listener) {
        listeners.remove(listener);
    }

    private void install(Pet candidate) {
        pet = candidate;
        commandManager = new CommandManager(candidate);
    }

    private ActionResult noPet() {
        return new ActionResult(false, "Adopt a pet first.");
    }

    private void publishChange() {
        PetViewData view = getView().orElseThrow();
        for (PetListener listener : List.copyOf(listeners)) {
            try {
                listener.onChanged(view);
            } catch (RuntimeException exception) {
                // A rendering callback must not turn an already committed action into a failure.
                LOGGER.log(System.Logger.Level.WARNING, "Pet listener failed", exception);
            }
        }
    }
}
