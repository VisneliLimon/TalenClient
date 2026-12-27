package com.talenclient.cosmetics;

import com.talenclient.TalenClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.awt.Color;

public class TalenCosmeticFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static final Identifier WHITE_TEX = new Identifier(TalenClient.MOD_ID, "textures/cosmetics/white.png");
    private static final int FULLBRIGHT = LightmapTextureManager.MAX_LIGHT_COORDINATE;

    public TalenCosmeticFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> ctx) {
        super(ctx);
    }

    private static int chromaRgb(float offset) {
        float hue = ((System.currentTimeMillis() % 4000L) / 4000.0f + offset) % 1.0f;
        return Color.HSBtoRGB(hue, 0.85f, 1.0f) & 0xFFFFFF;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (TalenClient.getInstance() == null || player.isInvisible()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null) return;

        boolean isSelf = (player == mc.player);
        boolean firstPerson = isSelf && mc.options.getPerspective().isFirstPerson();
        if (firstPerson) return;

        CosmeticManager cm = TalenClient.getInstance().getCosmeticManager();
        String hatId = isSelf ? cm.getEquippedHat() : cm.getRemoteHat(player.getUuid());
        String petId = isSelf ? cm.getEquippedPet() : cm.getRemotePet(player.getUuid());
        String auraId = isSelf ? cm.getEquippedAura() : cm.getRemoteAura(player.getUuid());
        String wingId = isSelf ? cm.getEquippedWings() : cm.getRemoteWings(player.getUuid());

        boolean hasHat = hatId != null && !"none".equals(hatId);
        boolean hasPet = petId != null && !"none".equals(petId);
        boolean hasAura = auraId != null && !"none".equals(auraId);
        boolean wearingElytra = player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        boolean hasWings = !wearingElytra && wingId != null && !"none".equals(wingId);
        if (!hasHat && !hasPet && !hasAura && !hasWings) return;

        float time = (player.age + tickDelta) * 0.05f;
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX));

        if (hasHat) {
            CosmeticManager.CosmeticItem item = cm.findItem(hatId);
            if (item != null) {
                boolean isChroma = "hat_chroma_halo".equals(hatId);
                int c1 = isChroma ? chromaRgb(0.0f) : item.accentRgb;
                int c2 = isChroma ? chromaRgb(0.35f) : item.trimRgb;
                render3DHalo(matrices, vc, time, c1, c2);
            }
        }

        if (hasPet) {
            CosmeticManager.CosmeticItem item = cm.findItem(petId);
            if (item != null) {
                if (petId.startsWith("pet_ground_")) {
                    render3DGroundPet(matrices, vc, petId, time, limbAngle, limbDistance, item.primaryRgb, item.accentRgb, item.trimRgb);
                } else {
                    render3DFlyingPet(matrices, vc, petId, time, item.primaryRgb, item.accentRgb, item.trimRgb);
                }
            }
        }

        if (hasAura) {
            CosmeticManager.CosmeticItem item = cm.findItem(auraId);
            if (item != null) {
                boolean isChroma = "aura_chroma".equals(auraId);
                int c1 = isChroma ? chromaRgb(0.0f) : item.accentRgb;
                int c2 = isChroma ? chromaRgb(0.45f) : item.trimRgb;
                render3DGroundAura(matrices, vc, time, c1, c2);
            }
        }

        if (hasWings) {
            CosmeticManager.CosmeticItem item = cm.findItem(wingId);
            if (item != null) {
                boolean isChroma = "wing_chroma_prism".equals(wingId);
                int c1 = isChroma ? chromaRgb(0.0f) : item.accentRgb;
                int c2 = isChroma ? chromaRgb(0.4f) : item.trimRgb;
                render3DWings(matrices, vc, time, item.primaryRgb, c1, c2);
            }
        }
    }

    // 1. Dual-Color & Chroma 3D Glowing Halo
    private void render3DHalo(MatrixStack matrices, VertexConsumer vc, float time, int accentRgb, int trimRgb) {
        matrices.push();
        float bob = (float) Math.sin(time * 2.4f) * 0.035f;
        matrices.translate(0.0f, -0.82f + bob, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 48f));

        draw3DRing(matrices, vc, 0.34f, 0.050f, 0.038f, 16, accentRgb, 95);
        draw3DRing(matrices, vc, 0.34f, 0.024f, 0.022f, 16, accentRgb, 240);
        draw3DRing(matrices, vc, 0.31f, 0.012f, 0.014f, 16, trimRgb, 255);

        for (int i = 0; i < 4; i++) {
            double ang = (i * Math.PI / 2.0) + time * 1.1;
            float cx = (float) Math.cos(ang) * 0.40f;
            float cz = (float) Math.sin(ang) * 0.40f;
            matrices.push();
            matrices.translate(cx, 0.0f, cz);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 120f + i * 90f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45f));
            drawBox(matrices, vc, 0.038f, 0.038f, 0.038f, (i % 2 == 0) ? trimRgb : accentRgb, 245);
            matrices.pop();
        }
        matrices.pop();
    }

    // 2A. 3D FLYING PETS (hovering & flapping cleanly in the air off right shoulder!)
    private void render3DFlyingPet(MatrixStack matrices, VertexConsumer vc, String petId, float time, int primaryRgb, int accentRgb, int trimRgb) {
        matrices.push();
        float bob = (float) Math.sin(time * 3.0f) * 0.09f;
        float sway = (float) Math.cos(time * 1.6f) * 0.04f;
        matrices.translate(-0.82f + sway, -0.24f + bob, 0.24f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.sin(time * 1.4f) * 14f));

        if ("pet_fly_dragon".equals(petId)) {
            // Mini 3D Ender Dragon (head + snout + horns + purple glowing eyes + wide dragon wings + tail!)
            drawBox(matrices, vc, 0.22f, 0.18f, 0.28f, primaryRgb, 250); // torso
            // Head + snout
            matrices.push();
            matrices.translate(0.0f, -0.05f, -0.20f);
            drawBox(matrices, vc, 0.16f, 0.14f, 0.16f, primaryRgb, 255);
            matrices.translate(0.0f, 0.02f, -0.10f);
            drawBox(matrices, vc, 0.11f, 0.08f, 0.10f, 0x1F1826, 255); // snout
            matrices.pop();
            // Glowing purple dragon eyes
            matrices.push(); matrices.translate(-0.05f, -0.06f, -0.285f); drawBox(matrices, vc, 0.04f, 0.03f, 0.01f, accentRgb, 255); matrices.pop();
            matrices.push(); matrices.translate(0.05f, -0.06f, -0.285f); drawBox(matrices, vc, 0.04f, 0.03f, 0.01f, accentRgb, 255); matrices.pop();
            // Twin horns
            matrices.push(); matrices.translate(-0.05f, -0.14f, -0.16f); drawBox(matrices, vc, 0.03f, 0.07f, 0.04f, trimRgb, 250); matrices.pop();
            matrices.push(); matrices.translate(0.05f, -0.14f, -0.16f); drawBox(matrices, vc, 0.03f, 0.07f, 0.04f, trimRgb, 250); matrices.pop();
            // Flapping Dragon Wings
            float flap = (float) Math.sin(time * 8.5f) * 32f;
            for (int side = -1; side <= 1; side += 2) {
                matrices.push();
                matrices.translate(side * 0.11f, -0.04f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (-15f - flap)));
                matrices.translate(side * 0.16f, 0.0f, 0.0f);
                drawBox(matrices, vc, 0.32f, 0.025f, 0.18f, primaryRgb, 235);
                drawBox(matrices, vc, 0.28f, 0.018f, 0.10f, accentRgb, 210);
                matrices.pop();
            }
            // Segmented wagging dragon tail
            matrices.push();
            matrices.translate(0.0f, 0.02f, 0.22f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.sin(time * 5f) * 18f));
            drawBox(matrices, vc, 0.07f, 0.07f, 0.24f, primaryRgb, 245);
            drawBox(matrices, vc, 0.03f, 0.09f, 0.20f, accentRgb, 230);
            matrices.pop();
        } else if ("pet_fly_phoenix".equals(petId)) {
            // Mini 3D Phoenix Bird (ember body + gold beak + crest + blazing flapping wings + fiery tail!)
            drawBox(matrices, vc, 0.18f, 0.16f, 0.22f, accentRgb, 245);
            // Head + golden beak + flame crest
            matrices.push();
            matrices.translate(0.0f, -0.09f, -0.14f);
            drawBox(matrices, vc, 0.14f, 0.13f, 0.14f, accentRgb, 255);
            matrices.translate(0.0f, 0.01f, -0.09f);
            drawBox(matrices, vc, 0.05f, 0.04f, 0.08f, trimRgb, 255); // beak
            matrices.pop();
            matrices.push(); matrices.translate(0.0f, -0.18f, -0.12f); drawBox(matrices, vc, 0.04f, 0.07f, 0.08f, trimRgb, 255); matrices.pop();
            // Flapping Fire Wings
            float flap = (float) Math.sin(time * 9.5f) * 34f;
            for (int side = -1; side <= 1; side += 2) {
                matrices.push();
                matrices.translate(side * 0.09f, -0.02f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (-18f - flap)));
                matrices.translate(side * 0.15f, 0.0f, 0.0f);
                drawBox(matrices, vc, 0.30f, 0.025f, 0.16f, accentRgb, 235);
                drawBox(matrices, vc, 0.22f, 0.02f, 0.10f, trimRgb, 245);
                matrices.pop();
            }
            // Fiery tail plume
            matrices.push();
            matrices.translate(0.0f, 0.04f, 0.20f);
            drawBox(matrices, vc, 0.12f, 0.03f, 0.22f, trimRgb, 230);
            matrices.pop();
        } else if ("pet_fly_drone".equals(petId)) {
            // Mini 3D Cyber Holo-Drone (sleek core + cyan visor + dual gyro rings!)
            drawBox(matrices, vc, 0.20f, 0.16f, 0.20f, primaryRgb, 250);
            drawBox(matrices, vc, 0.16f, 0.05f, 0.21f, accentRgb, 255);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(time * 75f));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 95f));
            draw3DRing(matrices, vc, 0.20f, 0.016f, 0.016f, 16, accentRgb, 225);
            matrices.pop();
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(time * 85f));
            draw3DRing(matrices, vc, 0.24f, 0.012f, 0.012f, 16, trimRgb, 200);
            matrices.pop();
        } else {
            // Standard 10 Colored Winged Wisp Pets
            drawBox(matrices, vc, 0.24f, 0.24f, 0.24f, accentRgb, 70);
            drawBox(matrices, vc, 0.19f, 0.19f, 0.19f, primaryRgb, 245);
            drawBox(matrices, vc, 0.205f, 0.04f, 0.205f, accentRgb, 240);
            matrices.push(); matrices.translate(-0.046f, -0.015f, -0.102f); drawBox(matrices, vc, 0.036f, 0.046f, 0.012f, trimRgb, 255); matrices.pop();
            matrices.push(); matrices.translate(0.046f, -0.015f, -0.102f); drawBox(matrices, vc, 0.036f, 0.046f, 0.012f, trimRgb, 255); matrices.pop();
            float flap = (float) Math.sin(time * 10.5f) * 28f;
            for (int side = -1; side <= 1; side += 2) {
                matrices.push();
                matrices.translate(side * 0.105f, -0.01f, 0.02f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (-18f - flap)));
                matrices.translate(side * 0.08f, 0.0f, 0.0f);
                drawBox(matrices, vc, 0.16f, 0.024f, 0.10f, accentRgb, 215);
                drawBox(matrices, vc, 0.12f, 0.014f, 0.06f, trimRgb, 240);
                matrices.pop();
            }
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22f));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 95f));
            draw3DRing(matrices, vc, 0.21f, 0.012f, 0.012f, 12, trimRgb, 200);
            matrices.pop();
        }
        matrices.pop();
    }

    // 2B. 3D GROUND PETS (walking & trotting RIGHT ON THE GROUND next to the player's feet!)
    private void render3DGroundPet(MatrixStack matrices, VertexConsumer vc, String petId, float time,
                                   float limbAngle, float limbDistance, int primaryRgb, int accentRgb, int trimRgb) {
        matrices.push();
        // Feet are at y = 1.50 in PlayerEntityModel; place ground pet cleanly on the floor to the right (-X = 0.72)
        float legSwing = (float) Math.sin(limbAngle * 1.4f) * 32f * Math.min(1.0f, limbDistance);

        if ("pet_ground_slime".equals(petId)) {
            // Bouncing translucent Neon Slime on the ground!
            float bounce = Math.abs((float) Math.sin(time * 4.5f)) * (0.14f + limbDistance * 0.18f);
            float squish = 1.0f - (bounce * 0.6f);
            matrices.translate(-0.74f, 1.33f - bounce, 0.12f);
            matrices.scale(1.0f + (1.0f - squish) * 0.35f, squish, 1.0f + (1.0f - squish) * 0.35f);
            drawBox(matrices, vc, 0.34f, 0.32f, 0.34f, accentRgb, 135); // translucent jelly outer
            drawBox(matrices, vc, 0.22f, 0.20f, 0.22f, primaryRgb, 240); // inner core
            matrices.push(); matrices.translate(-0.07f, -0.02f, -0.172f); drawBox(matrices, vc, 0.05f, 0.05f, 0.01f, 0x0A0A0E, 255); matrices.pop();
            matrices.push(); matrices.translate(0.07f, -0.02f, -0.172f); drawBox(matrices, vc, 0.05f, 0.05f, 0.01f, 0x0A0A0E, 255); matrices.pop();
            matrices.pop();
            return;
        }

        // Quadruped Ground Pets: Wolf, Fox, Cat, Panda — standing on floor with 4 animated legs!
        float walkBob = Math.abs((float) Math.sin(limbAngle * 1.4f)) * 0.03f * Math.min(1.0f, limbDistance);
        matrices.translate(-0.76f, 1.24f - walkBob, 0.14f);

        boolean isPanda = "pet_ground_panda".equals(petId);
        boolean isCat = "pet_ground_cat".equals(petId);
        float bodyW = isPanda ? 0.28f : (isCat ? 0.18f : 0.22f);
        float bodyH = isPanda ? 0.22f : (isCat ? 0.15f : 0.18f);
        float bodyL = isCat ? 0.34f : 0.36f;

        // Body
        drawBox(matrices, vc, bodyW, bodyH, bodyL, isPanda ? 0xF5F5F7 : accentRgb, 255);
        if (isPanda) {
            // Classic black panda saddle stripe across shoulders
            drawBox(matrices, vc, bodyW + 0.01f, bodyH + 0.01f, 0.12f, 0x16161A, 255);
        } else {
            // Chest/belly fur highlight
            matrices.push();
            matrices.translate(0.0f, 0.04f, -0.04f);
            drawBox(matrices, vc, bodyW * 0.85f, bodyH * 0.55f, bodyL * 0.78f, trimRgb, 240);
            matrices.pop();
        }

        // Head + Snout + Ears
        matrices.push();
        matrices.translate(0.0f, -0.08f, -bodyL * 0.52f);
        float headSize = isPanda ? 0.24f : (isCat ? 0.17f : 0.20f);
        drawBox(matrices, vc, headSize, headSize * 0.92f, headSize, isPanda ? 0xF5F5F7 : accentRgb, 255);
        // Snout
        matrices.push();
        matrices.translate(0.0f, 0.03f, -headSize * 0.58f);
        drawBox(matrices, vc, headSize * 0.52f, headSize * 0.36f, 0.08f, trimRgb, 255);
        matrices.translate(0.0f, -0.015f, -0.042f);
        drawBox(matrices, vc, 0.04f, 0.025f, 0.015f, 0x111115, 255); // nose
        matrices.pop();
        // Eyes
        int eyeCol = isPanda ? 0x111115 : (isCat ? 0xFFFFFF : trimRgb);
        matrices.push(); matrices.translate(-headSize * 0.26f, -0.02f, -headSize * 0.51f); drawBox(matrices, vc, 0.045f, 0.04f, 0.012f, eyeCol, 255); matrices.pop();
        matrices.push(); matrices.translate(headSize * 0.26f, -0.02f, -headSize * 0.51f); drawBox(matrices, vc, 0.045f, 0.04f, 0.012f, eyeCol, 255); matrices.pop();
        // Ears (round black for Panda, pointy for Wolf/Fox/Cat)
        int earCol = isPanda ? 0x16161A : primaryRgb;
        matrices.push(); matrices.translate(-headSize * 0.36f, -headSize * 0.54f, 0.0f); drawBox(matrices, vc, 0.06f, 0.07f, 0.04f, earCol, 255); matrices.pop();
        matrices.push(); matrices.translate(headSize * 0.36f, -headSize * 0.54f, 0.0f); drawBox(matrices, vc, 0.06f, 0.07f, 0.04f, earCol, 255); matrices.pop();
        matrices.pop();

        // Animated Wagging Tail
        matrices.push();
        matrices.translate(0.0f, -0.02f, bodyL * 0.52f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) Math.sin(time * 6.5f) * 24f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(isCat ? 48f : -22f));
        matrices.translate(0.0f, 0.0f, 0.11f);
        drawBox(matrices, vc, isPanda ? 0.07f : 0.08f, isPanda ? 0.07f : 0.08f, isPanda ? 0.08f : 0.22f, isPanda ? 0x16161A : accentRgb, 255);
        if (!isPanda) {
            matrices.translate(0.0f, 0.0f, 0.09f);
            drawBox(matrices, vc, 0.085f, 0.085f, 0.08f, trimRgb, 255); // white/bright tail tip!
        }
        matrices.pop();

        // 4 Animated Walking Legs touching the ground!
        float legH = 0.18f;
        float legW = isPanda ? 0.08f : 0.06f;
        int legCol = isPanda ? 0x16161A : primaryRgb;
        float[][] legPos = {
                { -bodyW * 0.32f, bodyH * 0.45f, -bodyL * 0.32f,  legSwing },
                {  bodyW * 0.32f, bodyH * 0.45f, -bodyL * 0.32f, -legSwing },
                { -bodyW * 0.32f, bodyH * 0.45f,  bodyL * 0.32f, -legSwing },
                {  bodyW * 0.32f, bodyH * 0.45f,  bodyL * 0.32f,  legSwing }
        };
        for (float[] lp : legPos) {
            matrices.push();
            matrices.translate(lp[0], lp[1], lp[2]);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(lp[3]));
            matrices.translate(0.0f, legH * 0.5f, 0.0f);
            drawBox(matrices, vc, legW, legH, legW, legCol, 255);
            matrices.pop();
        }
        matrices.pop();
    }

    // 3. Dual-Color & Chroma 3D Ground Magic Circle
    private void render3DGroundAura(MatrixStack matrices, VertexConsumer vc, float time, int accentRgb, int trimRgb) {
        matrices.push();
        matrices.translate(0.0f, 1.47f, 0.0f);

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 36f));
        draw3DRing(matrices, vc, 0.80f, 0.036f, 0.008f, 24, accentRgb, 135);
        draw3DRing(matrices, vc, 0.80f, 0.015f, 0.010f, 24, trimRgb, 225);
        matrices.pop();

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-time * 52f));
        draw3DRing(matrices, vc, 0.54f, 0.022f, 0.008f, 20, trimRgb, 180);
        for (int i = 0; i < 4; i++) {
            double ang = i * Math.PI / 2.0;
            matrices.push();
            matrices.translate((float) Math.cos(ang) * 0.67f, 0.0f, (float) Math.sin(ang) * 0.67f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45f));
            drawBox(matrices, vc, 0.075f, 0.012f, 0.075f, (i % 2 == 0) ? trimRgb : accentRgb, 230);
            matrices.pop();
        }
        matrices.pop();
        matrices.pop();
    }

    // 4. Sculpted Multi-Feather 3D Animated Wings on player's back (auto-hidden when wearing Elytra)
    private void render3DWings(MatrixStack matrices, VertexConsumer vc, float time, int primaryRgb, int accentRgb, int trimRgb) {
        matrices.push();
        matrices.translate(0.0f, 0.14f, 0.16f);
        float flap = (float) Math.sin(time * 3.8f) * 16f;

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.08f, 0.0f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (24f + flap)));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -12f));

            float[] lengths = { 0.88f, 0.78f, 0.66f, 0.52f, 0.38f };
            float[] yOffsets = { -0.18f, -0.02f, 0.14f, 0.28f, 0.40f };
            float[] angles = { -16f, -6f, 5f, 16f, 26f };

            for (int f = 0; f < 5; f++) {
                matrices.push();
                matrices.translate(0.0f, yOffsets[f], 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * angles[f]));
                matrices.translate(side * (lengths[f] * 0.5f), 0.0f, 0.0f);
                drawBox(matrices, vc, lengths[f], 0.10f, 0.032f, primaryRgb, 235);
                drawBox(matrices, vc, lengths[f] * 0.94f, 0.052f, 0.042f, accentRgb, 215);
                matrices.translate(side * (lengths[f] * 0.42f), 0.0f, 0.0f);
                drawBox(matrices, vc, 0.16f, 0.07f, 0.046f, trimRgb, 240);
                matrices.pop();
            }
            matrices.pop();
        }
        matrices.pop();
    }

    private void draw3DRing(MatrixStack matrices, VertexConsumer vc, float radius, float radialW, float height, int segments, int rgb, int alpha) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        float rIn = radius - radialW * 0.5f;
        float rOut = radius + radialW * 0.5f;
        float yTop = -height * 0.5f;
        float yBot = height * 0.5f;

        Matrix4f mat = matrices.peek().getPositionMatrix();
        Matrix3f norm = matrices.peek().getNormalMatrix();

        for (int i = 0; i < segments; i++) {
            double a0 = (i * 2.0 * Math.PI) / segments;
            double a1 = ((i + 1) * 2.0 * Math.PI) / segments;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

            float ix0 = c0 * rIn, iz0 = s0 * rIn, ox0 = c0 * rOut, oz0 = s0 * rOut;
            float ix1 = c1 * rIn, iz1 = s1 * rIn, ox1 = c1 * rOut, oz1 = s1 * rOut;

            quad(vc, mat, norm, ix0, yTop, iz0, ox0, yTop, oz0, ox1, yTop, oz1, ix1, yTop, iz1, r, g, b, alpha, 0, -1, 0);
            quad(vc, mat, norm, ix1, yBot, iz1, ox1, yBot, oz1, ox0, yBot, oz0, ix0, yBot, iz0, r, g, b, alpha, 0, 1, 0);
            quad(vc, mat, norm, ox0, yTop, oz0, ox0, yBot, oz0, ox1, yBot, oz1, ox1, yTop, oz1, r, g, b, alpha, c0, 0, s0);
            quad(vc, mat, norm, ix1, yTop, iz1, ix1, yBot, iz1, ix0, yBot, iz0, ix0, yTop, iz0, r, g, b, alpha, -c0, 0, -s0);
        }
    }

    private void drawBox(MatrixStack matrices, VertexConsumer vc, float sx, float sy, float sz, int rgb, int alpha) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        float hx = sx * 0.5f, hy = sy * 0.5f, hz = sz * 0.5f;
        Matrix4f mat = matrices.peek().getPositionMatrix();
        Matrix3f norm = matrices.peek().getNormalMatrix();

        quad(vc, mat, norm, -hx, -hy, -hz, hx, -hy, -hz, hx, hy, -hz, -hx, hy, -hz, r, g, b, alpha, 0, 0, -1);
        quad(vc, mat, norm, hx, -hy, hz, -hx, -hy, hz, -hx, hy, hz, hx, hy, hz, r, g, b, alpha, 0, 0, 1);
        quad(vc, mat, norm, -hx, -hy, hz, hx, -hy, hz, hx, -hy, -hz, -hx, -hy, -hz, r, g, b, alpha, 0, -1, 0);
        quad(vc, mat, norm, -hx, hy, -hz, hx, hy, -hz, hx, hy, hz, -hx, hy, hz, r, g, b, alpha, 0, 1, 0);
        quad(vc, mat, norm, -hx, -hy, hz, -hx, -hy, -hz, -hx, hy, -hz, -hx, hy, hz, r, g, b, alpha, -1, 0, 0);
        quad(vc, mat, norm, hx, -hy, -hz, hx, -hy, hz, hx, hy, hz, hx, hy, -hz, r, g, b, alpha, 1, 0, 0);
    }

    private void quad(VertexConsumer vc, Matrix4f mat, Matrix3f norm,
                      float x1, float y1, float z1,
                      float x2, float y2, float z2,
                      float x3, float y3, float z3,
                      float x4, float y4, float z4,
                      int r, int g, int b, int a,
                      float nx, float ny, float nz) {
        vc.vertex(mat, x1, y1, z1).color(r, g, b, a).texture(0f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(FULLBRIGHT).normal(norm, nx, ny, nz).next();
        vc.vertex(mat, x2, y2, z2).color(r, g, b, a).texture(1f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(FULLBRIGHT).normal(norm, nx, ny, nz).next();
        vc.vertex(mat, x3, y3, z3).color(r, g, b, a).texture(1f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(FULLBRIGHT).normal(norm, nx, ny, nz).next();
        vc.vertex(mat, x4, y4, z4).color(r, g, b, a).texture(0f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(FULLBRIGHT).normal(norm, nx, ny, nz).next();
    }
}
