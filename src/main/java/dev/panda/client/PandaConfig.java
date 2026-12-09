package dev.panda.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PandaConfig {
    public static final int[] PRESET_COLORS = {
            0x55FF55, 0xFFFFFF, 0x55FFFF, 0xFFFF55, 0xFF55FF, 0xFF5555, 0xFFAA00, 0x5555FF
    };
    public static final String[] PRESET_NAMES = {
            "Green", "White", "Aqua", "Yellow", "Pink", "Red", "Orange", "Blue"
    };

    private static final Logger LOGGER = LoggerFactory.getLogger("PandaClient");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static PandaConfig instance = new PandaConfig();

    public int version = 0;
    public boolean hudEnabled = true;
    public boolean showBadge = true;
    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showPing = true;
    public boolean customBranding = true;
    public boolean titleWatermark = true;
    public int textColor = 0x55FF55;

    public int badgeX = 4;
    public int badgeY = 4;
    public int fpsX = 4;
    public int fpsY = 22;
    public int coordsX = 4;
    public int coordsY = 40;
    public int pingX = 4;
    public int pingY = 58;

    public float badgeScale = 1.0f;
    public float fpsScale = 1.0f;
    public float coordsScale = 1.0f;
    public float pingScale = 1.0f;

    private PandaConfig() {
    }

    public static PandaConfig get() {
        return instance;
    }

    public void resetPositions() {
        badgeX = 4;
        badgeY = 4;
        fpsX = 4;
        fpsY = 22;
        coordsX = 4;
        coordsY = 40;
        pingX = 4;
        pingY = 58;
        badgeScale = 1.0f;
        fpsScale = 1.0f;
        coordsScale = 1.0f;
        pingScale = 1.0f;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("pandaclient.json");
    }

    public static void load() {
        Path path = path();
        if (Files.isRegularFile(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                PandaConfig loaded = GSON.fromJson(reader, PandaConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (IOException | RuntimeException e) {
                LOGGER.warn("Could not read pandaclient.json, using defaults", e);
            }
        }
        if (instance.version < 2) {
            instance.version = 2;
            instance.textColor = 0x55FF55;
            instance.resetPositions();
        }
        instance.textColor &= 0xFFFFFF;
        save();
    }

    public static void save() {
        Path path = path();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not write pandaclient.json", e);
        }
    }
}
