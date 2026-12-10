package com.siickzz.ktsacademy.network.payload;

import com.siickzz.ktsacademy.KTSAcademy;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Server -> client, sent on join: tells a modded client it is on an Academy server.
 */
public record ServerHelloPayload(String serverVersion) implements CustomPayload {
    public static final Id<ServerHelloPayload> ID = new Id<>(KTSAcademy.id("server_hello"));
    public static final PacketCodec<RegistryByteBuf, ServerHelloPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, ServerHelloPayload::serverVersion,
            ServerHelloPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
