package com.echohunter.mixin;

import com.echohunter.EchoHunterMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
public abstract class ServerWorldSoundMixin {
    @Inject(
            method = "playSound(Lnet/minecraft/entity/player/PlayerEntity;DDDLnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/sound/SoundCategory;FFJ)V",
            at = @At("TAIL")
    )
    private void echohunter$onPlaySound(PlayerEntity except, double x, double y, double z,
                                        RegistryEntry<SoundEvent> sound, SoundCategory category,
                                        float volume, float pitch, long seed, CallbackInfo ci) {
        if (!EchoHunterMod.isGameActive()) return;
        ServerWorld self = (ServerWorld) (Object) this;
        if (volume < 0.08f) return;

        float intensity = Math.min(1.0f, Math.max(0.32f, volume * 0.78f));

        // Color coding by sound source category
        float r = 0.22f, g = 0.75f, b = 0.98f; // default cyan
        if (category == SoundCategory.PLAYERS) {
            r = 0.98f; g = 0.42f; b = 0.35f; // red/amber for player noise
        } else if (category == SoundCategory.BLOCKS) {
            r = 0.28f; g = 0.88f; b = 0.52f; // emerald green for block sounds
        } else if (category == SoundCategory.HOSTILE) {
            r = 0.95f; g = 0.25f; b = 0.25f; // bright red for hostile mobs
        } else if (category == SoundCategory.NEUTRAL) {
            r = 0.98f; g = 0.80f; b = 0.22f; // yellow for passive mobs
        }

        EchoHunterMod.sendWaveToHunter(self.getServer(), x, y, z, intensity, r, g, b);
    }
}
