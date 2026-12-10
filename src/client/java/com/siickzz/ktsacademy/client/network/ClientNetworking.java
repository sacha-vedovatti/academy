package com.siickzz.ktsacademy.client.network;

import com.siickzz.ktsacademy.KTSAcademy;
import com.siickzz.ktsacademy.client.ClientSession;
import com.siickzz.ktsacademy.network.payload.ClientHelloPayload;
import com.siickzz.ktsacademy.network.payload.ServerHelloPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client side of the networking. Payload types themselves are registered
 * in the common code ({@link com.siickzz.ktsacademy.core.network.AcademyNetworking}).
 */
public final class ClientNetworking {
    private ClientNetworking() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ServerHelloPayload.ID, (payload, context) -> {
            ClientSession.connect(payload.serverVersion());
            KTSAcademy.LOGGER.info("Connected to an Academy server (v{})", payload.serverVersion());
            context.responseSender().sendPacket(new ClientHelloPayload(KTSAcademy.version()));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientSession.reset());
    }
}
