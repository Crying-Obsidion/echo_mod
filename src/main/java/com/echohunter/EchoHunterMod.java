package com.echohunter;

import com.echohunter.command.EchoHuntCommand;
import com.echohunter.network.EchoModePayload;
import com.echohunter.network.EchoPulseC2SPayload;
import com.echohunter.network.EchoWavePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class EchoHunterMod implements ModInitializer {
    public static final String MOD_ID = "echohunter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static volatile UUID hunterUuid = null;
    private static volatile boolean gameActive = false;

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    public static boolean isGameActive() {
        return gameActive;
    }

    public static UUID getHunterUuid() {
        return hunterUuid;
    }

    public static void setHunter(MinecraftServer server, ServerPlayerEntity hunter) {
        hunterUuid = hunter.getUuid();
        gameActive = true;
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            boolean isHunter = p.getUuid().equals(hunterUuid);
            ServerPlayNetworking.send(p, new EchoModePayload(isHunter));
        }
        // Start with an initial welcome pulse so the hunter sees the effect immediately
        sendWaveToHunter(server, hunter.getX(), hunter.getY() + 1.0, hunter.getZ(), 1.0f, 0.22f, 0.75f, 0.98f);
    }

    public static void stopGame(MinecraftServer server) {
        gameActive = false;
        hunterUuid = null;
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(p, new EchoModePayload(false));
        }
    }

    public static void sendWaveToHunter(MinecraftServer server, double x, double y, double z,
                                        float intensity, float r, float g, float b) {
        if (!gameActive || hunterUuid == null) return;
        ServerPlayerEntity hunter = server.getPlayerManager().getPlayer(hunterUuid);
        if (hunter == null) return;
        double dist = hunter.getPos().distanceTo(new net.minecraft.util.math.Vec3d(x, y, z));
        if (dist > 48.0) return;

        float attenuated = (float) Math.max(0.18, intensity * (1.0 - dist / 52.0));
        ServerPlayNetworking.send(hunter, new EchoWavePayload(x, y, z, attenuated, r, g, b));
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(EchoModePayload.ID, EchoModePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(EchoWavePayload.ID, EchoWavePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(EchoPulseC2SPayload.ID, EchoPulseC2SPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(EchoPulseC2SPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            MinecraftServer server = context.server();
            server.execute(() -> {
                player.getServerWorld().playSound(
                        null,
                        player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE,
                        SoundCategory.PLAYERS,
                        1.2f, 1.15f
                );
                // If this player is the hunter, trigger a strong cyan echo wave
                if (gameActive && player.getUuid().equals(hunterUuid)) {
                    sendWaveToHunter(server, player.getX(), player.getY() + 1.0, player.getZ(),
                            1.0f, 0.22f, 0.75f, 0.98f);
                } else if (gameActive) {
                    // Non-hunter sound reveals them in bright red/amber
                    sendWaveToHunter(server, player.getX(), player.getY() + 1.0, player.getZ(),
                            0.95f, 0.98f, 0.42f, 0.35f);
                }
            });
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            boolean isHunter = gameActive && handler.getPlayer().getUuid().equals(hunterUuid);
            ServerPlayNetworking.send(handler.getPlayer(), new EchoModePayload(isHunter));
        });

        CommandRegistrationCallback.EVENT.register(EchoHuntCommand::register);

        LOGGER.info("Echo Hunter (Эхо-Охотник) loaded for Minecraft 1.21.1 Fabric!");
    }
}
