package com.siickzz.ktsacademy.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.siickzz.ktsacademy.KTSAcademy;
import com.siickzz.ktsacademy.core.config.AcademyConfig;
import com.siickzz.ktsacademy.core.module.ModuleManager;
import com.siickzz.ktsacademy.util.Messages;
import com.siickzz.ktsacademy.util.Permissions;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import static net.minecraft.server.command.CommandManager.literal;

/**
 * {@code /academy} - admin command of the mod.
 * <ul>
 *     <li>{@code /academy version}</li>
 *     <li>{@code /academy modules}</li>
 *     <li>{@code /academy reload}</li>
 * </ul>
 */
public final class AcademyCommand {
    private AcademyCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("academy").executes(AcademyCommand::version).then(literal("version").executes(AcademyCommand::version)).then(literal("modules").requires(Permissions.require(Permissions.ADMIN))
            .executes(AcademyCommand::modules)).then(literal("reload").requires(Permissions.require(Permissions.ADMIN)).executes(AcademyCommand::reload)));
    }

    private static int version(CommandContext<ServerCommandSource> context) {
        Messages.feedback(context.getSource(), Messages.info(KTSAcademy.MOD_NAME + " v" + KTSAcademy.version()));
        return 1;
    }

    private static int modules(CommandContext<ServerCommandSource> context) {
        ModuleManager manager = ModuleManager.get();

        Messages.feedback(context.getSource(), Messages.info("Modules:"));
        manager.registered().keySet().forEach(id -> {
            boolean enabled = manager.isEnabled(id);
            Messages.feedback(context.getSource(), Text.literal(" - " + id + " ").append(Text.literal(enabled ? "ON" : "OFF").formatted(enabled ? Formatting.GREEN : Formatting.RED)));
        });
        return manager.registered().size();
    }

    private static int reload(CommandContext<ServerCommandSource> context) {
        AcademyConfig.load();
        ModuleManager.get().reload(context.getSource().getServer());
        context.getSource().sendFeedback(() -> Messages.success("Configuration reloaded."), true);
        return 1;
    }
}
