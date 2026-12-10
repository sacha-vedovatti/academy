package com.siickzz.ktsacademy.network.payload;

import com.siickzz.ktsacademy.KTSAcademy;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Client -> server, answer to {@link ServerHelloPayload}: tells the server this player
 * has the mod installed (and which version), so client-only features can be enabled for them.
 */
public record ClientHelloPayload(String clientVersion) implements CustomPayload {
    public static final Id<ClientHelloPayload> ID = new Id<>(KTSAcademy.id("client_hello"));
    public static final PacketCodec<RegistryByteBuf, ClientHelloPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, ClientHelloPayload::clientVersion,
            ClientHelloPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
