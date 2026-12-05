package dev.shieldpos;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Shield-only transforms. Two sets: while holding, and while blocking (right click). */
public class ShieldConfig {
    public static class T {
        public float x = 0f, y = 0f, z = 0f;          // move (blocks)
        public float rotX = 0f, rotY = 0f, rotZ = 0f; // degrees
        public float scale = 1f;
        public void reset() { x = y = z = rotX = rotY = rotZ = 0f; scale = 1f; }
    }

    public T hold = new T();
    public T block = new T();

    /** while the editor is on the "Blocking" tab, show that transform even when not blocking */
    public static transient boolean previewBlock = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("shieldpos.json");
    public static ShieldConfig INSTANCE = new ShieldConfig();

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                ShieldConfig c = GSON.fromJson(Files.readString(FILE), ShieldConfig.class);
                if (c != null) { if (c.hold == null) c.hold = new T(); if (c.block == null) c.block = new T(); INSTANCE = c; }
            } else save();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(INSTANCE)); } catch (Exception e) { e.printStackTrace(); }
    }

    public void resetAll() { hold.reset(); block.reset(); }
}
