package com.example.client.faketils;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilderStorage;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import com.example.faketils.FakepixelRarityGlow;
import com.example.client.mixin.WorldRendererBufferBuildersAccessor;

/**
 * Jerry Island gift detector - highlights the ice block containing a gift
 * armor stand, keyed by the armor stand's equipped head ExtraAttributes.id
 * against the hand-editable target list in JerryGiftTargets
 * (config/faketils/jerry_gift_targets.json).
 *
 * Real ice position is found via JerryGiftTargets.findIceBlock() - a
 * bounding-box scan filtered to ice-family blocks, shared with
 * JerryGiftNuker. Replaces the old stand.getEyeY()-based guess, which
 * didn't account for real gift armor stands always carrying a fixed
 * non-zero head pose (Pose.Head=[0,30,30], confirmed via in-game NBT
 * dump) - getEyeY() has no awareness of pose and just assumed an upright
 * stand, landing the box at the stand's base instead of the real ice.
 *
 * Two draw modes per target, chosen by that target's "showWaypoint" flag
 * in the target list (default true for the original 3 gifts, false for
 * anything hand-added later unless the user turns it on):
 *
 *  - showWaypoint == false: normal wireframe box drawn via the regular
 *    VertexConsumerProvider - occluded by terrain like any normal world
 *    object.
 *  - showWaypoint == true: box drawn into the OutlineVertexConsumerProvider
 *    instead (reached via WorldRendererBufferBuildersAccessor exposing
 *    WorldRenderer's private bufferBuilders field) - the same machinery
 *    vanilla uses for glowing-entity outlines, rendered through terrain
 *    via WorldRenderer's entityOutlinesFramebuffer/post-processor.
 */
public class JerryGiftEsp {

    public static void register() {
        JerryGiftTargets.loadOnce();

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) return;
            if (!FakepixelRarityGlow.CONFIG.island.jerryGiftEspEnabled) return;

            int radius = FakepixelRarityGlow.CONFIG.island.jerryGiftEspRadius;
            Box searchBox = client.player.getBoundingBox().expand(radius);

            var armorStands = client.world.getEntitiesByClass(
                    ArmorStandEntity.class, searchBox, stand -> true);
            if (armorStands.isEmpty()) return;

            MatrixStack matrices = context.matrixStack();
            if (matrices == null) return;
            VertexConsumerProvider.Immediate consumers =
                    (VertexConsumerProvider.Immediate) context.consumers();
            if (consumers == null) return;

            BufferBuilderStorage bufferBuilders =
                    ((WorldRendererBufferBuildersAccessor) context.worldRenderer())
                            .faketils$getBufferBuilders();
            OutlineVertexConsumerProvider outlineProvider =
                    bufferBuilders.getOutlineVertexConsumers();

            Vec3d cameraPos = context.camera().getPos();
            boolean drewNormalBox = false;

            for (ArmorStandEntity stand : armorStands) {
                ItemStack head = stand.getEquippedStack(EquipmentSlot.HEAD);
                if (head.isEmpty()) continue;

                NbtCompound extraAttributes = head.getSubNbt("ExtraAttributes");
                if (extraAttributes == null) continue;

                String targetId = extraAttributes.getString("id");
                float[] color = JerryGiftTargets.getColor(targetId);
                if (color == null) continue;

                BlockPos icePos = JerryGiftTargets.findIceBlock(client, stand);
                if (icePos == null) continue;

                Box box = new Box(icePos).offset(
                        -cameraPos.x, -cameraPos.y, -cameraPos.z);

                if (JerryGiftTargets.showsWaypoint(targetId)) {
                    int r = Math.round(color[0] * 255f);
                    int g = Math.round(color[1] * 255f);
                    int b = Math.round(color[2] * 255f);
                    outlineProvider.setColor(r, g, b, 255);

                    matrices.push();
                    WorldRenderer.drawBox(
                            matrices,
                            outlineProvider.getBuffer(RenderLayer.getLines()),
                            box,
                            color[0], color[1], color[2], 1f);
                    matrices.pop();
                    outlineProvider.draw();
                } else {
                    matrices.push();
                    WorldRenderer.drawBox(
                            matrices,
                            consumers.getBuffer(RenderLayer.getLines()),
                            box,
                            color[0], color[1], color[2], 1f);
                    matrices.pop();
                    drewNormalBox = true;
                }
            }

            if (drewNormalBox) {
                consumers.draw();
            }
        });
    }

    private JerryGiftEsp() {}
}
