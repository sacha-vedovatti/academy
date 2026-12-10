package com.siickzz.ktsacademy.util;

import com.siickzz.ktsacademy.core.config.AcademyConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Builds and sends chat messages with the server prefix.
 * <p>
 * Messages are plain (literal) text on purpose: players without the mod installed
 * cannot resolve translation keys from our lang files.
 */
public final class Messages {
    private Messages() {}

    public static MutableText prefixed(Text message) {
        return Text.literal(AcademyConfig.get().prefix).append(message);
    }

    public static MutableText info(String message) {
        return prefixed(Text.literal(message).formatted(Formatting.GRAY));
    }

    public static MutableText success(String message) {
        return prefixed(Text.literal(message).formatted(Formatting.GREEN));
    }

    public static MutableText error(String message) {
        return prefixed(Text.literal(message).formatted(Formatting.RED));
    }

    public static void send(ServerPlayerEntity player, Text message) {
        player.sendMessage(message, false);
    }

    public static void actionBar(ServerPlayerEntity player, Text message) {
        player.sendMessage(message, true);
    }

    public static void broadcast(MinecraftServer server, Text message) {
        server.getPlayerManager().broadcast(message, false);
    }

    public static void feedback(ServerCommandSource source, Text message) {
        source.sendFeedback(() -> message, false);
    }

    /** Replaces {@code {key}} placeholders: {@code format("Hi {player}", "player", name)}. */
    public static String format(String template, String... keyValues) {
        String result = template;

        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            result = result.replace("{" + keyValues[i] + "}", keyValues[i + 1]);
        }
        return result;
    }
}
