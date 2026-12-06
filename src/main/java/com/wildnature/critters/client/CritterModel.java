package com.wildnature.critters.client;

import com.wildnature.critters.entity.CritterPlan;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/**
 * One model class for all body plans. Each plan builds its own parts (see layer()); animation looks parts up by name
 * and skips the ones a plan does not have.
 *
 * Texture sheet (64x32), shared by every species:
 *   body colour (0,0)   accent colour (32,0)   leg colour (0,16)   wing pattern (32,16)
 * Each region is 32x16 pixels.
 */
public class CritterModel extends EntityModel<CritterRenderState> {
    private static final int[] BODY = {0, 0}, ACC = {32, 0}, LEG = {0, 16}, WING = {32, 16};
    private static final String[] NAMES = {
            "body", "head", "abdomen", "antL", "antR", "wingL", "wingR", "wing2L", "wing2R", "legL", "legR",
            "seg0", "seg1", "seg2", "seg3", "seg4", "eyeL", "eyeR",
            "legL1", "legL2", "legL3", "legL4", "legR1", "legR2", "legR3", "legR4", "sprite"
    };
    private static final float[] SPIDER_BASE = {0.7f, 0.25f, -0.25f, -0.7f};

    private final Map<String, ModelPart> parts = new HashMap<>();

    public CritterModel(ModelPart root) {
        super(root);
        for (String n : NAMES) {
            if (root.hasChild(n)) parts.put(n, root.getChild(n));
        }
    }

    // ---------------------------------------------------------------- geometry
    private static void box(PartDefinition r, String name, int[] uv, float x, float y, float z, float w, float h, float d,
                            float px, float py, float pz, float rx, float ry, float rz) {
        r.addOrReplaceChild(name, CubeListBuilder.create().texOffs(uv[0], uv[1]).addBox(x, y, z, w, h, d),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    private static void box(PartDefinition r, String name, int[] uv, float x, float y, float z, float w, float h, float d,
                            float px, float py, float pz) {
        box(r, name, uv, x, y, z, w, h, d, px, py, pz, 0, 0, 0);
    }

    /** Model space: +Y is DOWN and y=24 is the ground; the front of the creature is -Z. */
    public static LayerDefinition layer(CritterPlan plan) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();
        switch (plan) {
            case BUTTERFLY -> {
                box(r, "body", BODY, -0.8f, -0.8f, -2.5f, 1.6f, 1.6f, 6f, 0, 22, 0);
                box(r, "head", ACC, -1f, -1f, -1.5f, 2f, 2f, 2f, 0, 22, -3f);
                box(r, "antL", LEG, 0, -3f, 0, 0.4f, 3f, 0.4f, 0.5f, 21.2f, -4.2f, -0.6f, 0, 0.3f);
                box(r, "antR", LEG, 0, -3f, 0, 0.4f, 3f, 0.4f, -0.9f, 21.2f, -4.2f, -0.6f, 0, -0.3f);
                box(r, "wingL", WING, 0, -0.2f, -3f, 7f, 0.4f, 7f, 0.8f, 22, -0.5f);
                box(r, "wingR", WING, -7f, -0.2f, -3f, 7f, 0.4f, 7f, -0.8f, 22, -0.5f);
                box(r, "wing2L", WING, 0, -0.2f, 0, 5f, 0.4f, 5f, 0.8f, 22, 1.5f);
                box(r, "wing2R", WING, -5f, -0.2f, 0, 5f, 0.4f, 5f, -0.8f, 22, 1.5f);
            }
            case BEE -> {
                box(r, "body", BODY, -2.5f, -2.5f, -3.5f, 5f, 5f, 7f, 0, 20.5f, 0);
                box(r, "abdomen", ACC, -2.6f, -2.6f, 0.5f, 5.2f, 5.2f, 3.5f, 0, 20.5f, 0);
                box(r, "head", ACC, -2f, -2f, -2.5f, 4f, 4f, 2.5f, 0, 20.5f, -3.5f);
                box(r, "antL", LEG, 0, -2.5f, 0, 0.4f, 2.5f, 0.4f, 0.8f, 19f, -6f, -0.6f, 0, 0.2f);
                box(r, "antR", LEG, 0, -2.5f, 0, 0.4f, 2.5f, 0.4f, -1.2f, 19f, -6f, -0.6f, 0, -0.2f);
                box(r, "wingL", WING, 0, -0.15f, -1.5f, 4.5f, 0.3f, 3.5f, 1.5f, 18.2f, -1.5f);
                box(r, "wingR", WING, -4.5f, -0.15f, -1.5f, 4.5f, 0.3f, 3.5f, -1.5f, 18.2f, -1.5f);
            }
            case DRAGONFLY -> {
                box(r, "body", BODY, -1.5f, -1.5f, -2f, 3f, 3f, 4f, 0, 20.5f, -2f);
                box(r, "head", ACC, -1.8f, -1.5f, -1.8f, 3.6f, 3f, 2.4f, 0, 20.5f, -5f);
                box(r, "abdomen", ACC, -0.6f, -0.6f, 0, 1.2f, 1.2f, 12f, 0, 20.5f, 0);
                box(r, "wingL", WING, 0, -0.15f, -1.5f, 8f, 0.3f, 3f, 1.2f, 19f, -2.8f);
                box(r, "wingR", WING, -8f, -0.15f, -1.5f, 8f, 0.3f, 3f, -1.2f, 19f, -2.8f);
                box(r, "wing2L", WING, 0, -0.15f, -1.5f, 8f, 0.3f, 3f, 1.2f, 19f, -0.3f);
                box(r, "wing2R", WING, -8f, -0.15f, -1.5f, 8f, 0.3f, 3f, -1.2f, 19f, -0.3f);
            }
            case BEETLE -> {
                box(r, "body", BODY, -3f, -2.2f, -3.5f, 6f, 3.6f, 7f, 0, 22, 0);
                box(r, "head", ACC, -1.5f, -1.2f, -2f, 3f, 2.4f, 2f, 0, 22, -3.5f);
                box(r, "antL", LEG, 0, -2.5f, 0, 0.4f, 2.5f, 0.4f, 0.7f, 21.2f, -5.2f, -0.9f, 0, 0.3f);
                box(r, "antR", LEG, 0, -2.5f, 0, 0.4f, 2.5f, 0.4f, -1.1f, 21.2f, -5.2f, -0.9f, 0, -0.3f);
                box(r, "legL", LEG, 0, 0, -3f, 3.5f, 0.5f, 6f, 2.5f, 23.2f, 0);
                box(r, "legR", LEG, -3.5f, 0, -3f, 3.5f, 0.5f, 6f, -2.5f, 23.2f, 0);
            }
            case CRAWLER -> {
                box(r, "seg0", ACC, -1.6f, -1.6f, -1.6f, 3.2f, 3.2f, 3.2f, 0, 22.4f, -6.5f);
                box(r, "seg1", BODY, -1.5f, -1.5f, -1.5f, 3f, 3f, 3f, 0, 22.5f, -3.3f);
                box(r, "seg2", BODY, -1.5f, -1.5f, -1.5f, 3f, 3f, 3f, 0, 22.5f, -0.1f);
                box(r, "seg3", BODY, -1.5f, -1.5f, -1.5f, 3f, 3f, 3f, 0, 22.5f, 3.1f);
                box(r, "seg4", ACC, -1.2f, -1.2f, -1.2f, 2.4f, 2.4f, 2.4f, 0, 22.8f, 6f);
                box(r, "antL", LEG, 0, -2.5f, 0, 0.4f, 2.5f, 0.4f, 0.7f, 21.5f, -7.5f, -0.9f, 0, 0.3f);
                box(r, "antR", LEG, 0, -2.5f, 0, 0.4f, 2.5f, 0.4f, -1.1f, 21.5f, -7.5f, -0.9f, 0, -0.3f);
            }
            case SPIDER -> {
                box(r, "body", BODY, -2.5f, -2f, 0, 5f, 4f, 5f, 0, 21, -0.5f);
                box(r, "head", ACC, -1.8f, -1.5f, -3f, 3.6f, 3f, 3f, 0, 21, -0.5f);
                for (int i = 0; i < 4; i++) {
                    float z = -2f + i * 1.6f;
                    box(r, "legL" + (i + 1), LEG, 0, -0.25f, -0.25f, 8f, 0.5f, 0.5f, 1.5f, 21.3f, z, 0, SPIDER_BASE[i], 0.4f);
                    box(r, "legR" + (i + 1), LEG, -8f, -0.25f, -0.25f, 8f, 0.5f, 0.5f, -1.5f, 21.3f, z, 0, -SPIDER_BASE[i], -0.4f);
                }
            }
            case HOPPER -> {
                box(r, "body", BODY, -3f, -2f, -3.5f, 6f, 4f, 7f, 0, 21.5f, 0);
                box(r, "head", BODY, -2.5f, -1.5f, -2.5f, 5f, 3f, 2.5f, 0, 20.5f, -3.5f);
                box(r, "eyeL", ACC, -0.7f, -0.7f, -0.7f, 1.4f, 1.4f, 1.4f, 1.5f, 19f, -4.5f);
                box(r, "eyeR", ACC, -0.7f, -0.7f, -0.7f, 1.4f, 1.4f, 1.4f, -1.5f, 19f, -4.5f);
                box(r, "legL", BODY, -0.2f, 0, -1f, 1.6f, 3f, 4f, 3f, 21f, 1.5f);
                box(r, "legR", BODY, -1.4f, 0, -1f, 1.6f, 3f, 4f, -3f, 21f, 1.5f);
                box(r, "wingL", WING, 0, -0.15f, 0, 1.8f, 0.3f, 6f, 0.8f, 19.4f, -1f);
                box(r, "wingR", WING, -1.8f, -0.15f, 0, 1.8f, 0.3f, 6f, -0.8f, 19.4f, -1f);
            }
            case SPRITE -> {
                // one very thin 16x16 quad; the picture is the front face, the back face is left transparent
                box(r, "sprite", BODY, -8f, -8f, -0.01f, 16f, 16f, 0.02f, 0, 16, 0);
            }
            case SNAIL -> {
                box(r, "body", BODY, -1.6f, -1.2f, -5f, 3.2f, 2.4f, 9f, 0, 22.8f, 0);
                box(r, "antL", LEG, 0, -3f, 0, 0.4f, 3f, 0.4f, 0.8f, 21.8f, -5f, -0.3f, 0, 0.2f);
                box(r, "antR", LEG, 0, -3f, 0, 0.4f, 3f, 0.4f, -1.2f, 21.8f, -5f, -0.3f, 0, -0.2f);
                box(r, "abdomen", ACC, -2.5f, -5.5f, -2f, 5f, 5.5f, 5f, 0, 22, 1f);
            }
        }
        return plan == CritterPlan.SPRITE ? LayerDefinition.create(mesh, 32, 16) : LayerDefinition.create(mesh, 64, 32);
    }

    // ---------------------------------------------------------------- animation
    private void rot(String name, float x, float y, float z) {
        ModelPart p = parts.get(name);
        if (p != null) { p.xRot = x; p.yRot = y; p.zRot = z; }
    }

    private void show(String name, boolean v) {
        ModelPart p = parts.get(name);
        if (p != null) p.visible = v;
    }

    private float yRotOf(String name) {
        ModelPart p = parts.get(name);
        return p == null ? 0 : p.yRot;
    }

    @Override
    public void setupAnim(CritterRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        boolean wings = s.hasWings;
        for (String w : new String[]{"wingL", "wingR", "wing2L", "wing2R"}) show(w, wings);

        float a = 0f;
        switch (s.plan) {
            case BUTTERFLY -> a = s.flying ? 0.2f + 0.9f * (0.5f + 0.5f * Mth.sin(t * 1.5f)) : 0.9f + 0.08f * Mth.sin(t * 0.15f);
            case BEE -> a = s.flying ? 0.1f + 0.7f * (0.5f + 0.5f * Mth.sin(t * 3.2f)) : 0.15f;
            case DRAGONFLY -> a = s.flying ? 0.05f + 0.18f * Mth.sin(t * 3.4f) : 0f;
            case HOPPER -> a = s.flying ? 0.2f + 0.6f * (0.5f + 0.5f * Mth.sin(t * 2.8f)) : 0f;
            default -> { }
        }
        rot("wingL", 0, 0, -a);
        rot("wingR", 0, 0, a);
        rot("wing2L", 0, 0, -a * 0.9f);
        rot("wing2R", 0, 0, a * 0.9f);

        float walk = s.moving ? Mth.sin(t * 0.9f) * 0.35f : 0f;
        switch (s.plan) {
            case BUTTERFLY -> {
                rot("antL", -0.6f + 0.08f * Mth.sin(t * 0.3f), 0, 0.3f);
                rot("antR", -0.6f + 0.08f * Mth.sin(t * 0.3f + 1f), 0, -0.3f);
            }
            case BEETLE -> {
                rot("legL", 0, walk, 0);
                rot("legR", 0, -walk, 0);
                rot("antL", -0.9f + 0.1f * Mth.sin(t * 0.25f), 0, 0.3f);
                rot("antR", -0.9f + 0.1f * Mth.sin(t * 0.25f + 1f), 0, -0.3f);
            }
            case CRAWLER -> {
                float amp = s.moving ? 0.3f : 0.05f;
                for (int i = 0; i <= 4; i++) rot("seg" + i, 0, Mth.sin(t * 0.4f - i * 0.9f) * amp, 0);
                rot("antL", -0.9f + 0.1f * Mth.sin(t * 0.3f), 0, 0.3f);
                rot("antR", -0.9f + 0.1f * Mth.sin(t * 0.3f + 1f), 0, -0.3f);
            }
            case SPIDER -> {
                for (int i = 0; i < 4; i++) {
                    float wig = s.moving ? Mth.sin(t * 0.9f + i * 1.6f) * 0.3f : 0f;
                    rot("legL" + (i + 1), 0, SPIDER_BASE[i] + wig, 0.4f);
                    rot("legR" + (i + 1), 0, -(SPIDER_BASE[i] + wig), -0.4f);
                }
            }
            case HOPPER -> {
                float kick = s.flying ? -0.9f : 0f;
                rot("legL", kick, 0, 0);
                rot("legR", kick, 0, 0);
                rot("body", s.flying ? -0.4f : 0f, 0, 0);
            }
            case SNAIL -> {
                rot("antL", -0.3f + 0.15f * Mth.sin(t * 0.12f), 0, 0.2f);
                rot("antR", -0.3f + 0.15f * Mth.sin(t * 0.12f + 1.3f), 0, -0.2f);
            }
            default -> { }
        }
    }
}
