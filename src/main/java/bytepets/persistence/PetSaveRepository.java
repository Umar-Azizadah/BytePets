package bytepets.persistence;

import bytepets.domain.AccessoryType;
import bytepets.domain.Pet;
import bytepets.domain.PetType;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

/** One versioned local slot. File errors never install a partial model. */
public final class PetSaveRepository {
    private final Path savePath;

    public PetSaveRepository() {
        this(Path.of(System.getProperty("user.home"), ".bytepets", "pet.properties"));
    }

    public PetSaveRepository(Path savePath) {
        this.savePath = Objects.requireNonNull(savePath).toAbsolutePath().normalize();
    }

    public void save(Pet pet) throws IOException {
        Objects.requireNonNull(pet);
        Properties values = toProperties(pet);
        Path parent = savePath.getParent();
        Files.createDirectories(parent);
        Path staged = Files.createTempFile(parent, ".bytepets-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(staged, StandardCharsets.UTF_8)) {
                values.store(writer, "BytePets save version 1");
            }
            try {
                Files.move(staged, savePath, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                if (Files.exists(savePath, LinkOption.NOFOLLOW_LINKS)) {
                    throw new IOException("Atomic replacement is unavailable; the previous save was kept.",
                            exception);
                }
                // First save only: do not overwrite a file that appeared in the meantime.
                Files.move(staged, savePath);
            }
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(staged);
            } catch (IOException cleanupFailure) {
                exception.addSuppressed(cleanupFailure);
            }
            throw exception;
        }
    }

    public Pet load() throws IOException {
        Properties values = new Properties();
        try {
            try (Reader reader = Files.newBufferedReader(savePath, StandardCharsets.UTF_8)) {
                values.load(reader);
            }
            if (!required(values, "version").equals("1")) {
                throw new IOException("Unsupported save version.");
            }
            return new Pet(PetType.valueOf(required(values, "type")), required(values, "nickname"),
                    number(values, "hunger"), number(values, "happiness"), number(values, "energy"),
                    number(values, "coins"), parseAccessories(required(values, "accessories")),
                    required(values, "lastActionMessage"));
        } catch (IllegalArgumentException exception) {
            throw new IOException("Invalid save data: " + exception.getMessage(), exception);
        }
    }

    private static Properties toProperties(Pet pet) {
        Properties values = new Properties();
        values.setProperty("version", "1");
        values.setProperty("type", pet.getType().name());
        values.setProperty("nickname", pet.getNickname());
        values.setProperty("hunger", Integer.toString(pet.getHunger()));
        values.setProperty("happiness", Integer.toString(pet.getHappiness()));
        values.setProperty("energy", Integer.toString(pet.getEnergy()));
        values.setProperty("coins", Integer.toString(pet.getCoins()));
        List<String> accessories = new ArrayList<>();
        for (AccessoryType accessory : AccessoryType.values()) {
            if (pet.getAccessories().contains(accessory)) {
                accessories.add(accessory.name());
            }
        }
        values.setProperty("accessories", String.join(",", accessories));
        values.setProperty("lastActionMessage", pet.getLastActionMessage());
        return values;
    }

    private static String required(Properties values, String key) throws IOException {
        String value = values.getProperty(key);
        if (value == null) {
            throw new IOException("Missing save field: " + key);
        }
        return value;
    }

    private static int number(Properties values, String key) throws IOException {
        return Integer.parseInt(required(values, key).strip());
    }

    private static Set<AccessoryType> parseAccessories(String encoded) throws IOException {
        Set<AccessoryType> result = EnumSet.noneOf(AccessoryType.class);
        if (!encoded.isBlank()) {
            for (String token : encoded.split(",", -1)) {
                AccessoryType accessory = AccessoryType.valueOf(token.strip());
                if (!result.add(accessory)) {
                    throw new IOException("Duplicate accessory in save: " + token);
                }
            }
        }
        return result;
    }
}
