package dev.nc.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Ailes, couronne et auréole en vraie 3D (unités : blocs, Y vers le bas, dos vers +Z). */
class CosmeticLayer extends RenderLayer<AvatarRenderState, EntityModel<AvatarRenderState>> {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("nccosmetics", "textures/white.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    private CosmeticLayer(RenderLayerParent<AvatarRenderState, EntityModel<AvatarRenderState>> parent) {
        super(parent);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void register() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer) {
                helper.register((RenderLayer) new CosmeticLayer((RenderLayerParent) renderer));
            }
        });
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state,
                       float yRot, float xRot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || state.id != mc.player.getId() || state.isInvisible) return;
        if (!(getParentModel() instanceof HumanoidModel<?> model)) return;
        Config c = NcClient.config;
        float time = state.ageInTicks;

        if (c.angelWings || c.darkWings) {
            int main = c.darkWings ? 0xFF17121F : 0xFFF5F0FF;
            int edge = c.darkWings ? 0xFF3A2A55 : 0xFFD8CCF0;
            float flap = 25f + 15f * (float) Math.sin(time * 0.12f);
            for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                model.body.translateAndRotate(pose);
                pose.translate(side * 0.08f, 0.2f, 0.17f);
                pose.mulPose(Axis.YP.rotationDegrees(-side * flap));
                draw(pose, out, light, wing(side, main, edge));
                pose.popPose();
            }
        }

        pose.pushPose();
        model.head.translateAndRotate(pose);
        if (c.crown) {
            draw(pose, out, FULL_BRIGHT, v -> {
                float r = 0.27f;
                float[][] corners = {{-r, -r}, {r, -r}, {r, r}, {-r, r}};
                for (int s = 0; s < 4; s++) {
                    float[] a = corners[s], b = corners[(s + 1) % 4];
                    v.quad(a[0], -0.52f, a[1], b[0], -0.52f, b[1], b[0], -0.62f, b[1], a[0], -0.62f, a[1], 0xFFFFC928);
                    for (int i = 0; i < 3; i++) {
                        float t0 = i / 3f, t1 = (i + 1) / 3f, tm = (t0 + t1) / 2f;
                        float x0 = a[0] + (b[0] - a[0]) * t0, z0 = a[1] + (b[1] - a[1]) * t0;
                        float x1 = a[0] + (b[0] - a[0]) * t1, z1 = a[1] + (b[1] - a[1]) * t1;
                        float xm = a[0] + (b[0] - a[0]) * tm, zm = a[1] + (b[1] - a[1]) * tm;
                        v.quad(x0, -0.62f, z0, x1, -0.62f, z1, xm, -0.76f, zm, xm, -0.76f, zm, 0xFFFFE27A);
                    }
                }
            });
        }
        if (c.halo) {
            draw(pose, out, FULL_BRIGHT, v -> {
                float y = c.crown ? -0.9f : -0.75f;
                for (int i = 0; i < 24; i++) {
                    float a = (float) (i * Math.PI / 12), b = (float) ((i + 1) * Math.PI / 12);
                    float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                    float cb = (float) Math.cos(b), sb = (float) Math.sin(b);
                    v.quad(ca * 0.25f, y, sa * 0.25f, cb * 0.25f, y, sb * 0.25f,
                            cb * 0.33f, y, sb * 0.33f, ca * 0.33f, y, sa * 0.33f, 0xFFE9D4FF);
                }
            });
        }
        pose.popPose();
    }

    private interface Quads {
        void quad(float x1, float y1, float z1, float x2, float y2, float z2,
                  float x3, float y3, float z3, float x4, float y4, float z4, int color);
    }

    private interface Shape {
        void build(Quads quads);
    }

    private static Shape wing(int side, int main, int edge) {
        return v -> {
            for (int i = 0; i < 10; i++) {
                float t = i / 9f;
                float x = side * (0.05f + t * 0.95f);
                float next = x + side * 0.13f;
                float top = -(float) Math.sin(t * Math.PI * 0.75) * 0.45f;
                float length = 0.35f + (float) Math.sin(t * Math.PI * 0.8) * 0.45f;
                float z = i * 0.004f;
                v.quad(x, top, z, next, top, z, next + side * 0.06f, top + length, z,
                        x + side * 0.08f, top + length + 0.1f, z, i % 2 == 0 ? main : edge);
                v.quad(x, top - 0.06f, z + 0.01f, next, top - 0.06f, z + 0.01f, next, top + 0.14f, z + 0.01f,
                        x, top + 0.14f, z + 0.01f, main);
            }
        };
    }

    private static void draw(PoseStack pose, SubmitNodeCollector out, int light, Shape shape) {
        out.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE), (matrix, buffer) ->
                shape.build((x1, y1, z1, x2, y2, z2, x3, y3, z3, x4, y4, z4, color) -> {
                    vertex(buffer, matrix, x1, y1, z1, color, light);
                    vertex(buffer, matrix, x2, y2, z2, color, light);
                    vertex(buffer, matrix, x3, y3, z3, color, light);
                    vertex(buffer, matrix, x4, y4, z4, color, light);
                }));
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose matrix, float x, float y, float z,
                               int color, int light) {
        buffer.addVertex(matrix, x, y, z).setColor(color).setUv(0, 0)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(matrix, 0, -1, 0);
    }
}
