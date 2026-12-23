package com.rewindclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class WorldOverlayRenderer {
    private WorldOverlayRenderer() {
    }

    public static void render(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || context.matrixStack() == null || context.consumers() == null) {
            return;
        }

        RewindConfig config = RewindClient.CONFIG;
        if (!config.playerEsp && !config.mobEsp) {
            return;
        }

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        Vec3d camera = context.camera().getPos();

        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        if (config.playerEsp) {
            for (PlayerEntity target : client.world.getPlayers()) {
                if (target == client.player || target.isRemoved() || target.isSpectator()) {
                    continue;
                }
                if (target.squaredDistanceTo(client.player) > 64.0D * 64.0D) {
                    continue;
                }

                Box box = target.getBoundingBox().expand(0.035D);
                WorldRenderer.drawBox(matrices, lines, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, 0.20F, 0.72F, 1.0F, 0.95F);
            }
        }

        if (config.mobEsp) {
            Box searchArea = client.player.getBoundingBox().expand(40.0D);
            List<LivingEntity> entities = client.world.getEntitiesByClass(
                    LivingEntity.class,
                    searchArea,
                    entity -> entity != client.player && !(entity instanceof PlayerEntity) && !entity.isRemoved()
            );

            for (LivingEntity entity : entities) {
                Box box = entity.getBoundingBox().expand(0.025D);
                WorldRenderer.drawBox(matrices, lines, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, 1.0F, 0.58F, 0.16F, 0.95F);
            }
        }

        matrices.pop();
    }
}
