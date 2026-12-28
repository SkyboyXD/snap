package anglepick;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** The saved angles, kept in config/anglepick.json. */
final class Angles {
    record Angle(String name, float yaw, float pitch) {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("anglepick.json");
    static final List<Angle> LIST = new ArrayList<>();

    static void load() {
        if (!Files.exists(FILE)) return;
        try {
            List<Angle> saved = GSON.fromJson(Files.readString(FILE), new TypeToken<List<Angle>>() {}.getType());
            if (saved != null) LIST.addAll(saved);
        } catch (IOException | RuntimeException e) {
            // Keep a copy of an unreadable file so the next save doesn't destroy it.
            try {
                Files.copy(FILE, FILE.resolveSibling("anglepick.json.broken"));
            } catch (IOException ignored) {
            }
        }
    }

    static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(LIST));
        } catch (IOException e) {
            System.err.println("[AnglePick] Could not save angles: " + e);
        }
    }
}
