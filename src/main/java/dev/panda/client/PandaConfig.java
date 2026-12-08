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
            0xFFFFFF, 0x55FF55, 0x55FFFF, 0xFFFF55, 0xFF55FF, 0xFF5555, 0xFFAA00, 0x5555FF
    };
    public static final String[] PRESET_NAMES = {
            "White", "Green", "Aqua", "Yellow", "Pink", "Red", "Orange", "Blue"
    };

    private static final Logger LOGGER = LoggerFactory.getLogger("PandaClient");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static PandaConfig instance = new PandaConfig();

    public boolean hudEnabled = true;
    public boolean showBadge = true;
    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showPing = true;
    public boolean customBranding = true;
    public boolean titleWatermark = true;
    public int textColor = 0xFFFFFF;

    private PandaConfig() {
    }

    public static PandaConfig get() {
        return instance;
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
