package com.echohunter.client;

import com.echohunter.EchoHunterMod;
import com.echohunter.network.EchoModePayload;
import com.echohunter.network.EchoPulseC2SPayload;
import com.echohunter.network.EchoWavePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class EchoHunterClient implements ClientModInitializer {
    public static final Identifier ECHO_SHADER_ID = EchoHunterMod.id("shaders/post/echo_vision.json");

    private static boolean hunterVisionEnabled = false;
    private static boolean pendingDisable = false;

    // Animated shader uniforms
    private static float colorReveal = 0.0f;
    private static float waveRadius = 0.0f;
    private static float waveCenterX = 0.5f;
    private static float waveCenterY = 0.5f;
    private static float waveR = 0.22f;
    private static float waveG = 0.75f;
    private static float waveB = 0.98f;
    private static int pulseCooldownTicks = 0;

    private KeyBinding pulseKey;
    private KeyBinding toggleKey;

    public static boolean isHunterVisionEnabled() {
        return hunterVisionEnabled;
    }

    public static boolean consumeDisableRequest() {
        if (pendingDisable) {
            pendingDisable = false;
            return true;
        }
        return false;
    }

    public static void setHunterVision(boolean enabled) {
        if (hunterVisionEnabled && !enabled) {
            pendingDisable = true;
        }
        hunterVisionEnabled = enabled;
        if (enabled) {
            triggerLocalWave(0.95f, 0.22f, 0.75f, 0.98f);
        }
    }

    public static void triggerLocalWave(float intensity, float r, float g, float b) {
        if (intensity > colorReveal * 0.85f) {
            colorReveal = Math.min(1.0f, intensity);
            waveRadius = 0.05f;
            waveCenterX = 0.5f;
            waveCenterY = 0.5f;
            waveR = r;
            waveG = g;
            waveB = b;
        }
    }

    public static void applyUniforms(PostEffectProcessor processor) {
        processor.setUniforms("ColorReveal", colorReveal);
        processor.setUniforms("WaveRadius", waveRadius);
        processor.setUniforms("WaveCenterX", waveCenterX);
        processor.setUniforms("WaveCenterY", waveCenterY);
        processor.setUniforms("WaveR", waveR);
        processor.setUniforms("WaveG", waveG);
        processor.setUniforms("WaveB", waveB);
        processor.setUniforms("EdgeStrength", 1.15f);
    }

    @Override
    public void onInitializeClient() {
        pulseKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.echohunter.pulse",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "key.categories.echohunter"
        ));

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.echohunter.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "key.categories.echohunter"
        ));

        ClientPlayNetworking.registerGlobalReceiver(EchoModePayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    setHunterVision(payload.enabled());
                    if (context.client().player != null) {
                        context.client().player.sendMessage(Text.literal(
                                payload.enabled()
                                        ? "§b[Эхо-Охотник] §fРежим охотника §aВКЛЮЧЁН§f. Шум возвращает цвет!"
                                        : "§b[Эхо-Охотник] §fОбычный цветной обзор возвращён."
                        ), true);
                    }
                })
        );

        ClientPlayNetworking.registerGlobalReceiver(EchoWavePayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    if (hunterVisionEnabled) {
                        triggerLocalWave(payload.intensity(), payload.r(), payload.g(), payload.b());
                    }
                })
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pulseCooldownTicks > 0) pulseCooldownTicks--;

            // Smooth wave expansion & decay back to black + outlines
            if (colorReveal > 0.002f) {
                waveRadius = Math.min(1.8f, waveRadius + 0.075f);
                colorReveal = Math.max(0.0f, colorReveal - 0.018f);
            }

            if (client.player == null) return;

            while (pulseKey.wasPressed()) {
                if (pulseCooldownTicks <= 0) {
                    pulseCooldownTicks = 25;
                    triggerLocalWave(1.0f, 0.22f, 0.75f, 0.98f);
                    if (ClientPlayNetworking.canSend(EchoPulseC2SPayload.ID)) {
                        ClientPlayNetworking.send(new EchoPulseC2SPayload());
                    }
                }
            }

            while (toggleKey.wasPressed()) {
                setHunterVision(!hunterVisionEnabled);
                client.player.sendMessage(Text.literal(
                        hunterVisionEnabled
                                ? "§b[Эхо-Охотник] §fЧерный режим с обводками: §aВКЛ"
                                : "§b[Эхо-Охотник] §fЧерный режим с обводками: §cВЫКЛ"
                ), true);
            }

            // Local client footsteps trigger subtle cyan wave when moving
            if (hunterVisionEnabled && client.player.isOnGround()) {
                double hSpeed = Math.hypot(client.player.getVelocity().x, client.player.getVelocity().z);
                if (hSpeed > 0.09 && !client.player.isSneaking() && client.world != null
                        && client.world.getTime() % 10 == 0) {
                    triggerLocalWave(0.55f, 0.22f, 0.75f, 0.98f);
                }
            }
        });
    }
}
