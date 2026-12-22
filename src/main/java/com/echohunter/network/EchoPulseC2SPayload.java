package com.echohunter.network;

import com.echohunter.EchoHunterMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record EchoPulseC2SPayload() implements CustomPayload {
    public static final Id<EchoPulseC2SPayload> ID = new Id<>(EchoHunterMod.id("echo_pulse_c2s"));
    public static final PacketCodec<RegistryByteBuf, EchoPulseC2SPayload> CODEC =
            PacketCodec.unit(new EchoPulseC2SPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
