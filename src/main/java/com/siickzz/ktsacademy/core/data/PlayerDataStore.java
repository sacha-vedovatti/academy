package com.siickzz.ktsacademy.core.data;

import com.google.gson.JsonParseException;
import com.siickzz.ktsacademy.KTSAcademy;
import com.siickzz.ktsacademy.core.config.ConfigManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Per-player data saved as JSON inside the world: {@code <world>/ktsacademy/<name>/<uuid>.json}.
 * <p>
 * Data is loaded lazily, kept in memory while the player is online and written back
 * when they disconnect or when the server stops. Typical use inside a module:
 * <pre>{@code
 * private final PlayerDataStore<Wallet> wallets = new PlayerDataStore<>("economy", Wallet.class, Wallet::new);
 * wallets.get(player.getUuid()).balance += 10;
 * wallets.markDirty(player.getUuid());
 * }</pre>
 * Create the store inside {@link com.siickzz.ktsacademy.core.module.AcademyModule#initialize()}.
 */
public final class PlayerDataStore<T> {
    private final String name;
    private final Class<T> type;
    private final Supplier<T> factory;
    private final Map<UUID, T> cache = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> dirty = new ConcurrentHashMap<>();
    private Path directory;

    public PlayerDataStore(String name, Class<T> type, Supplier<T> factory) {
        this.name = name;
        this.type = type;
        this.factory = factory;

        ServerLifecycleEvents.SERVER_STARTED.register(this::bind);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> unload(handler.getPlayer().getUuid()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> saveAll());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            cache.clear();
            dirty.clear();
            directory = null;
        });
    }

    private void bind(MinecraftServer server) {
        directory = server.getSavePath(WorldSavePath.ROOT).resolve(KTSAcademy.MOD_ID).resolve(name);
    }

    /** Returns the player's data, loading it from disk (or creating it) if needed. */
    public T get(UUID uuid) {
        return cache.computeIfAbsent(uuid, this::read);
    }

    /** Flags the data as modified so it gets written on the next save. */
    public void markDirty(UUID uuid) {
        dirty.put(uuid, true);
    }

    public void save(UUID uuid) {
        T data = cache.get(uuid);
        if (data == null || dirty.remove(uuid) == null || directory == null) {
            return;
        }

        Path file = file(uuid);
        try {
            Files.createDirectories(directory);

            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                ConfigManager.GSON.toJson(data, writer);
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            KTSAcademy.LOGGER.error("Could not save {} data for {}", name, uuid, e);
        }
    }

    public void saveAll() {
        cache.keySet().forEach(this::save);
    }

    public void unload(UUID uuid) {
        save(uuid);
        cache.remove(uuid);
    }

    private T read(UUID uuid) {
        if (directory == null) {
            throw new IllegalStateException("PlayerDataStore '" + name + "' used before the server started");
        }

        Path file = file(uuid);
        if (Files.notExists(file)) {
            return factory.get();
        }

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            T data = ConfigManager.GSON.fromJson(reader, type);
            return data != null ? data : factory.get();
        } catch (IOException | JsonParseException e) {
            KTSAcademy.LOGGER.error("Could not read {} data for {}, starting fresh", name, uuid, e);
            return factory.get();
        }
    }

    private Path file(UUID uuid) {
        return directory.resolve(uuid + ".json");
    }
}
