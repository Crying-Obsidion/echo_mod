package com.echohunter.network;

import com.echohunter.EchoHunterMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record EchoModePayload(boolean enabled) implements CustomPayload {
    public static final Id<EchoModePayload> ID = new Id<>(EchoHunterMod.id("echo_mode"));
    public static final PacketCodec<RegistryByteBuf, EchoModePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, EchoModePayload::enabled,
            EchoModePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
