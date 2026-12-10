package com.siickzz.ktsacademy.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.siickzz.ktsacademy.KTSAcademy;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

/**
 * Reads and writes JSON config files located in {@code config/ktsacademy/}.
 * <p>
 * A missing file is created from the defaults. A broken file is never overwritten:
 * the defaults are used in memory and an error is logged so the admin can fix it.
 */
public final class ConfigManager {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private ConfigManager() {}

    public static Path directory() {
        return FabricLoader.getInstance().getConfigDir().resolve(KTSAcademy.MOD_ID);
    }

    public static <T> T load(String fileName, Class<T> type, Supplier<T> defaults) {
        Path file = directory().resolve(fileName);
        if (Files.notExists(file)) {
            T config = defaults.get();
            save(fileName, config);
            return config;
        }

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            T config = GSON.fromJson(reader, type);

            if (config == null) {
                throw new JsonParseException("file is empty");
            }
            save(fileName, config);
            return config;
        } catch (IOException | JsonParseException e) {
            KTSAcademy.LOGGER.error("Could not read config {}, using defaults: {}", file, e.getMessage());
            return defaults.get();
        }
    }

    public static void save(String fileName, Object config) {
        Path file = directory().resolve(fileName);

        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            KTSAcademy.LOGGER.error("Could not write config {}", file, e);
        }
    }
}
