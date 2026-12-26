package dev.nc.cosmetics;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import org.lwjgl.glfw.GLFW;

public class NcClient implements ClientModInitializer {
    public static Config config = new Config();

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("nccosmetics", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nccosmetics.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        CosmeticLayer.register();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new MenuScreen());
            Effects.tick(mc);
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player) Effects.hit(entity);
            return InteractionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nccosmetics", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!config.hud || mc.player == null || mc.options.hideGui) return;
            String[] lines = {
                "NC Cosmetics",
                "FPS: " + mc.getFps(),
                String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())
            };
            for (int i = 0; i < lines.length; i++) {
                int y = 6 + i * 14;
                g.fill(4, y - 3, 12 + mc.font.width(lines[i]), y + 10, 0xB0140F24);
                g.fill(4, y - 3, 6, y + 10, 0xFFB469FF);
                g.drawString(mc.font, lines[i], 9, y, 0xFFFFFFFF, true);
            }
        });
    }
}
