package com.echohunter.network;

import com.echohunter.EchoHunterMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record EchoWavePayload(double x, double y, double z, float intensity, float r, float g, float b)
        implements CustomPayload {
    public static final Id<EchoWavePayload> ID = new Id<>(EchoHunterMod.id("echo_wave"));

    public static final PacketCodec<RegistryByteBuf, EchoWavePayload> CODEC = PacketCodec.of(
            (value, buf) -> {
                buf.writeDouble(value.x());
                buf.writeDouble(value.y());
                buf.writeDouble(value.z());
                buf.writeFloat(value.intensity());
                buf.writeFloat(value.r());
                buf.writeFloat(value.g());
                buf.writeFloat(value.b());
            },
            buf -> new EchoWavePayload(
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat()
            )
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
