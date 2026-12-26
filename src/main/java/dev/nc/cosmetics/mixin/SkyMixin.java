package dev.nc.cosmetics.mixin;

import dev.nc.cosmetics.NcClient;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void nc$sky(ClientLevel level, float partialTick, Camera camera, SkyRenderState state, CallbackInfo ci) {
        switch (NcClient.config.sky) {
            case 1 -> { state.skyColor = 0xFFE8743B; state.sunriseAndSunsetColor = 0xFFFFB347; }
            case 2 -> { state.skyColor = 0xFF120A2E; state.sunriseAndSunsetColor = 0x806A2FBF; state.starBrightness = 1.0f; }
            case 3 -> { state.skyColor = 0xFFF29AD0; state.sunriseAndSunsetColor = 0xFFC77DFF; }
            default -> { }
        }
    }
}
