package com.siickzz.ktsacademy.core.network;

import com.siickzz.ktsacademy.KTSAcademy;
import com.siickzz.ktsacademy.network.payload.ClientHelloPayload;
import com.siickzz.ktsacademy.network.payload.ServerHelloPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registers every payload type and handles the server side of the handshake.
 * <p>
 * The mod is optional on the client: vanilla/modpack clients without it can still join,
 * they simply never receive Academy packets.
 */
public final class AcademyNetworking {
    /** Players that have the mod installed -> their mod version. */
    private static final Map<UUID, String> MODDED_CLIENTS = new ConcurrentHashMap<>();

    private AcademyNetworking() {}

    public static void registerCommon() {
        // Payload types must be registered on both sides, before any packet is sent.
        PayloadTypeRegistry.playS2C().register(ServerHelloPayload.ID, ServerHelloPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ClientHelloPayload.ID, ClientHelloPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ClientHelloPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            MODDED_CLIENTS.put(player.getUuid(), payload.clientVersion());
            KTSAcademy.LOGGER.info("{} joined with {} v{}", player.getName().getString(), KTSAcademy.MOD_NAME, payload.clientVersion());
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler.getPlayer(), ServerHelloPayload.ID)) {
                sender.sendPacket(new ServerHelloPayload(KTSAcademy.version()));
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> MODDED_CLIENTS.remove(handler.getPlayer().getUuid()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> MODDED_CLIENTS.clear());
    }

    public static boolean hasMod(ServerPlayerEntity player) {
        return MODDED_CLIENTS.containsKey(player.getUuid());
    }

    public static Optional<String> clientVersion(ServerPlayerEntity player) {
        return Optional.ofNullable(MODDED_CLIENTS.get(player.getUuid()));
    }
}
