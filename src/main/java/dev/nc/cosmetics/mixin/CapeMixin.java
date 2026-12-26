package dev.nc.cosmetics.mixin;

import dev.nc.cosmetics.NcClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class CapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void nc$cape(CallbackInfoReturnable<PlayerSkin> cir) {
        if (!NcClient.config.cape || (Object) this != Minecraft.getInstance().player) return;
        PlayerSkin s = cir.getReturnValue();
        ClientAsset.Texture cape = new ClientAsset.ResourceTexture(
                Identifier.fromNamespaceAndPath("nccosmetics", "capes/nc"));
        cir.setReturnValue(new PlayerSkin(s.body(), cape, cape, s.model(), s.secure()));
    }
}
