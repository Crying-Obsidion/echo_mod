package com.echohunter.mixin;

import com.echohunter.client.EchoHunterClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow private PostEffectProcessor postProcessor;
    @Shadow abstract void loadPostProcessor(Identifier id);
    @Shadow public abstract void disablePostProcessor();

    @Inject(method = "render", at = @At("HEAD"))
    private void echohunter$updateShader(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
        if (EchoHunterClient.isHunterVisionEnabled()) {
            if (this.postProcessor == null) {
                this.loadPostProcessor(EchoHunterClient.ECHO_SHADER_ID);
            }
            if (this.postProcessor != null) {
                EchoHunterClient.applyUniforms(this.postProcessor);
            }
        } else if (EchoHunterClient.consumeDisableRequest()) {
            this.disablePostProcessor();
        }
    }
}
