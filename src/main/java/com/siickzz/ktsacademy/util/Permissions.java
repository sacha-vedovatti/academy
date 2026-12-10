package com.siickzz.ktsacademy.util;

import net.minecraft.server.command.ServerCommandSource;

import java.util.function.Predicate;

/**
 * Permission levels used by commands. Centralised here so that a permission API
 * (LuckPerms via fabric-permissions-api) can be plugged in later in one place.
 */
public final class Permissions {
    public static final int PLAYER = 0;
    public static final int MODERATOR = 2;
    public static final int ADMIN = 3;

    private Permissions() {}

    public static Predicate<ServerCommandSource> require(int level) {
        return source -> source.hasPermissionLevel(level);
    }
}
