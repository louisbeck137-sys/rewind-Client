package com.rewindclient;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public final class WorldOverlayRenderer {
    private WorldOverlayRenderer() {
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null
                || context.matrixStack() == null || context.consumers() == null) {
            return;
        }

        RewindConfig config = RewindClient.CONFIG;
        if (!config.playerEsp && !config.mobEsp && !config.blockEsp && !config.xray) {
            return;
        }

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());

        matrices.push();
        matrices.translate(
                -context.camera().getPos().x,
                -context.camera().getPos().y,
                -context.camera().getPos().z
        );

        if (config.playerEsp) {
            for (PlayerEntity target : client.world.getPlayers()) {
                if (target == client.player || target.isRemoved() || target.isSpectator()) {
                    continue;
                }
                if (target.squaredDistanceTo(client.player) > 64.0D * 64.0D) {
                    continue;
                }

                VertexRendering.drawBox(
                        matrices,
                        lines,
                        target.getBoundingBox().expand(0.035D),
                        0.20F,
                        0.72F,
                        1.0F,
                        0.95F
                );
            }
        }

        if (config.mobEsp) {
            Box searchArea = client.player.getBoundingBox().expand(40.0D);
            List<LivingEntity> entities = client.world.getEntitiesByClass(
                    LivingEntity.class,
                    searchArea,
                    entity -> entity != client.player
                            && !(entity instanceof PlayerEntity)
                            && !entity.isRemoved()
            );

            for (LivingEntity entity : entities) {
                VertexRendering.drawBox(
                        matrices,
                        lines,
                        entity.getBoundingBox().expand(0.025D),
                        1.0F,
                        0.58F,
                        0.16F,
                        0.95F
                );
            }
        }

        if (config.blockEsp) {
            for (BlockPos pos : WorldBlockScanner.getEspBlocks()) {
                VertexRendering.drawBox(
                        matrices,
                        lines,
                        new Box(pos).expand(0.025D),
                        0.35F,
                        1.0F,
                        0.45F,
                        0.95F
                );
            }
        }

        if (config.xray) {
            for (BlockPos pos : WorldBlockScanner.getXrayBlocks()) {
                VertexRendering.drawBox(
                        matrices,
                        lines,
                        new Box(pos).expand(0.035D),
                        0.28F,
                        0.72F,
                        1.0F,
                        1.0F
                );
            }
        }

        matrices.pop();
    }
}
