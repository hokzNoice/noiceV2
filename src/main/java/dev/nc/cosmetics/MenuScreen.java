package dev.nc.cosmetics;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

class MenuScreen extends Screen {
    private record Toggle(String name, BooleanSupplier value, Runnable flip) {}

    private static final int W = 320, H = 170, CARD_W = 150, CARD_H = 22;
    private final List<Toggle> toggles;
    private static final String[] SKIES = {"Normal", "Coucher doré", "Galaxie", "Rose"};

    MenuScreen() {
        super(Component.literal("NC Cosmetics"));
        Config c = NcClient.config;
        toggles = List.of(
            new Toggle("Cape NC", () -> c.cape, () -> c.cape = !c.cape),
            new Toggle("Ailes d'ange", () -> c.angelWings, () -> { c.angelWings = !c.angelWings; c.darkWings = false; }),
            new Toggle("Ailes nocturnes", () -> c.darkWings, () -> { c.darkWings = !c.darkWings; c.angelWings = false; }),
            new Toggle("Auréole", () -> c.halo, () -> c.halo = !c.halo),
            new Toggle("Couronne", () -> c.crown, () -> c.crown = !c.crown),
            new Toggle("Cercles de saut", () -> c.jumpCircles, () -> c.jumpCircles = !c.jumpCircles),
            new Toggle("Effets de coup", () -> c.hitEffects, () -> c.hitEffects = !c.hitEffects),
            new Toggle("Onde de choc", () -> c.shockwave, () -> c.shockwave = !c.shockwave),
            new Toggle("HUD", () -> c.hud, () -> c.hud = !c.hud));
    }

    private int cardX(int i) { return width / 2 - W / 2 + 7 + (i % 2) * (CARD_W + 6); }

    private int cardY(int i) { return height / 2 - H / 2 + 28 + (i / 2) * (CARD_H + 5); }

    private boolean over(int i, double mx, double my) {
        return mx >= cardX(i) && mx < cardX(i) + CARD_W && my >= cardY(i) && my < cardY(i) + CARD_H;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int left = width / 2 - W / 2, top = height / 2 - H / 2;
        g.fill(left, top, left + W, top + H, 0xF0100C1C);
        g.fill(left, top, left + W, top + 2, 0xFFB469FF);
        g.drawString(font, "NC Cosmetics", left + 8, top + 10, 0xFFD9B8FF, true);
        g.drawString(font, "Maj droite : fermer", left + W - 8 - font.width("Maj droite : fermer"), top + 10, 0xFF8D84A8, false);

        for (int i = 0; i < toggles.size(); i++) {
            Toggle t = toggles.get(i);
            boolean on = t.value().getAsBoolean();
            int x = cardX(i), y = cardY(i);
            g.fill(x, y, x + CARD_W, y + CARD_H, over(i, mouseX, mouseY) ? 0xFF2D2445 : 0xFF1D172E);
            g.drawString(font, t.name(), x + 8, y + 7, 0xFFFFFFFF, false);
            int sx = x + CARD_W - 30, sy = y + 5;
            g.fill(sx, sy, sx + 22, sy + 12, on ? 0xFFB469FF : 0xFF48425A);
            int knob = on ? sx + 12 : sx + 2;
            g.fill(knob, sy + 2, knob + 8, sy + 10, 0xFFFFFFFF);
        }
        renderSky(g, mouseX, mouseY);
    }

    private void renderSky(GuiGraphics g, int mouseX, int mouseY) {
        int i = toggles.size(), x = cardX(i), y = cardY(i);
        g.fill(x, y, x + CARD_W, y + CARD_H, over(i, mouseX, mouseY) ? 0xFF2D2445 : 0xFF1D172E);
        g.drawString(font, "Ciel : " + SKIES[Math.floorMod(NcClient.config.sky, SKIES.length)], x + 8, y + 7, 0xFFD9B8FF, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < toggles.size(); i++) {
            if (event.button() == 0 && over(i, event.x(), event.y())) {
                toggles.get(i).flip().run();
                NcClient.config.save();
                return true;
            }
        }
        if (event.button() == 0 && over(toggles.size(), event.x(), event.y())) {
            NcClient.config.sky = Math.floorMod(NcClient.config.sky + 1, SKIES.length);
            NcClient.config.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
