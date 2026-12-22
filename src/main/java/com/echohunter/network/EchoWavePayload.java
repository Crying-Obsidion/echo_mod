package com.echohunter.network;

import com.echohunter.EchoHunterMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record EchoWavePayload(double x, double y, double z, float intensity, float r, float g, float b)
        implements CustomPayload {
    public static final Id<EchoWavePayload> ID = new Id<>(EchoHunterMod.id("echo_wave"));
    public static final PacketCodec<RegistryByteBuf, EchoWavePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.DOUBLE, EchoWavePayload::x,
            PacketCodecs.DOUBLE, EchoWavePayload::y,
            PacketCodecs.DOUBLE, EchoWavePayload::z,
            PacketCodecs.FLOAT, EchoWavePayload::intensity,
            PacketCodecs.FLOAT, EchoWavePayload::r,
            PacketCodecs.FLOAT, EchoWavePayload::g,
            PacketCodecs.FLOAT, EchoWavePayload::b,
            EchoWavePayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
