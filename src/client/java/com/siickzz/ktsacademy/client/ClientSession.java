package com.siickzz.ktsacademy.client;

import java.util.Optional;

/**
 * What the client knows about the server it is connected to.
 * Use {@link #isOnAcademyServer()} to enable client features only on our server.
 */
public final class ClientSession {
    private static String serverVersion = null;

    private ClientSession() {}

    public static boolean isOnAcademyServer() {
        return serverVersion != null;
    }

    public static Optional<String> serverVersion() {
        return Optional.ofNullable(serverVersion);
    }

    public static void connect(String version) {
        serverVersion = version;
    }

    public static void reset() {
        serverVersion = null;
    }
}
