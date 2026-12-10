package com.siickzz.ktsacademy.core.module;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

/**
 * A self-contained server feature (economy, quests, announcer...).
 * <p>
 * Each module lives in its own package under {@code modules/}, owns its config file
 * and registers its own events and commands. Modules can be disabled from
 * {@code config/ktsacademy/academy.json} without touching the code.
 */
public interface AcademyModule {

    /** Unique, stable id used in the config ({@code snake_case}). */
    String id();

    /** Called once at startup when the module is enabled: load config, subscribe to events. */
    void initialize();

    default void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) {}

    default void onServerStarted(MinecraftServer server) {}

    /** Save data here: the world is still available. */
    default void onServerStopping(MinecraftServer server) {}

    /** Called by {@code /academy reload}: re-read the module's config. */
    default void reload(MinecraftServer server) {
    }
}
