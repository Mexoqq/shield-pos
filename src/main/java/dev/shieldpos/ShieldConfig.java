package dev.shieldpos;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Shield-only transform, applied in item space (the arm is NOT affected). */
public class ShieldConfig {
    public float x = 0f, y = 0f, z = 0f;          // translation (blocks; 0.01 = 1/100)
    public float rotX = 0f, rotY = 0f, rotZ = 0f; // degrees
    public float scale = 1f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("shieldpos.json");
    public static ShieldConfig INSTANCE = new ShieldConfig();

    // debug readout (not saved): how often the held-item hook ran
    public static transient int dbgItemCalls = 0, dbgShieldCalls = 0, dbgApplied = 0;
    public static transient String dbgLastShieldCtx = "-";
    public static transient String dbgLastItems = "-";

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                ShieldConfig c = GSON.fromJson(Files.readString(FILE), ShieldConfig.class);
                if (c != null) INSTANCE = c;
            } else save();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(INSTANCE)); } catch (Exception e) { e.printStackTrace(); }
    }

    public void reset() { x = y = z = rotX = rotY = rotZ = 0f; scale = 1f; }
}
