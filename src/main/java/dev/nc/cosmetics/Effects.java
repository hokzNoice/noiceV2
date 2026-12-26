package dev.nc.cosmetics;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;

/** Tous les effets sont en particules, visibles seulement par toi. */
final class Effects {
    private static final class Ring {
        final double x, y, z;
        final int color;
        int age;
        Ring(double x, double y, double z, int color) {
            this.x = x; this.y = y; this.z = z; this.color = color;
        }
    }

    private static final List<Ring> RINGS = new ArrayList<>();
    private static boolean wasOnGround = true;

    static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        if (p == null || level == null) {
            RINGS.clear();
            return;
        }
        if (mc.isPaused()) return;
        Config c = NcClient.config;

        boolean onGround = p.onGround();
        if (c.jumpCircles && wasOnGround && !onGround && p.getDeltaMovement().y > 0) {
            RINGS.add(new Ring(p.getX(), p.yo + 0.05, p.getZ(), 0xB469FF));
        }
        wasOnGround = onGround;

        RINGS.removeIf(r -> {
            double radius = 0.3 + r.age * 0.2;
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI * 2 / 40;
                dust(level, r.color, 0.5f, r.x + Math.cos(a) * radius, r.y, r.z + Math.sin(a) * radius);
            }
            return ++r.age > 8;
        });
    }

    static void hit(Entity target) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (NcClient.config.shockwave) {
            RINGS.add(new Ring(target.getX(), target.getY() + 0.1, target.getZ(), 0x6FD6FF));
        }
        if (NcClient.config.hitEffects) {
            double x = target.getX(), y = target.getY() + target.getBbHeight() * 0.6, z = target.getZ();
            for (int i = 0; i < 30; i++) {
                mc.level.addParticle(ParticleTypes.END_ROD, x, y, z,
                        (Math.random() - 0.5) * 0.5, (Math.random() - 0.3) * 0.4, (Math.random() - 0.5) * 0.5);
            }
            for (int i = 0; i < 60; i++) {
                dust(mc.level, i % 2 == 0 ? 0xB469FF : 0x6FD6FF, 1.2f,
                        x + (Math.random() - 0.5) * 1.6, y + (Math.random() - 0.5) * 1.4, z + (Math.random() - 0.5) * 1.6);
            }
        }
    }

    private static void dust(ClientLevel level, int color, float size, double x, double y, double z) {
        level.addParticle(new DustParticleOptions(color, size), x, y, z, 0, 0, 0);
    }
}
