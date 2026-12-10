package com.siickzz.ktsacademy.core.module;

import com.siickzz.ktsacademy.KTSAcademy;
import com.siickzz.ktsacademy.core.config.AcademyConfig;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Keeps track of every {@link AcademyModule} and forwards the server lifecycle to the enabled ones.
 */
public final class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();

    private final Map<String, AcademyModule> registered = new LinkedHashMap<>();
    private final List<AcademyModule> enabled = new ArrayList<>();
    private boolean initialized = false;

    private ModuleManager() {}

    public static ModuleManager get() {
        return INSTANCE;
    }

    public void register(AcademyModule module) {
        if (initialized) {
            throw new IllegalStateException("Modules must be registered before initialization: " + module.id());
        }
        if (registered.putIfAbsent(module.id(), module) != null) {
            throw new IllegalArgumentException("Duplicate module id: " + module.id());
        }
    }

    public void initialize() {
        AcademyConfig config = AcademyConfig.get();

        for (AcademyModule module : registered.values()) {
            if (!config.isModuleEnabled(module.id())) {
                KTSAcademy.LOGGER.info("Module '{}' is disabled", module.id());
                continue;
            }
            try {
                module.initialize();
                enabled.add(module);
                KTSAcademy.LOGGER.info("Module '{}' enabled", module.id());
            } catch (RuntimeException e) {
                KTSAcademy.LOGGER.error("Module '{}' failed to initialize and was disabled", module.id(), e);
            }
        }
        AcademyConfig.save();
        initialized = true;
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> enabled.forEach(module -> module.registerCommands(dispatcher, registryAccess, environment)));
        ServerLifecycleEvents.SERVER_STARTED.register(server -> forEachEnabled(m -> m.onServerStarted(server)));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> forEachEnabled(m -> m.onServerStopping(server)));
    }

    public void reload(MinecraftServer server) {
        forEachEnabled(module -> module.reload(server));
    }

    public Map<String, AcademyModule> registered() {
        return Collections.unmodifiableMap(registered);
    }

    public boolean isEnabled(String moduleId) {
        return enabled.stream().anyMatch(module -> module.id().equals(moduleId));
    }

    private void forEachEnabled(Consumer<AcademyModule> action) {
        for (AcademyModule module : enabled) {
            try {
                action.accept(module);
            } catch (RuntimeException e) {
                KTSAcademy.LOGGER.error("Error in module '{}'", module.id(), e);
            }
        }
    }
}
