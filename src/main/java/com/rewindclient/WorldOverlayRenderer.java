package com.rewindclient;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class WorldOverlayRenderer {
    private WorldOverlayRenderer() {
    }

    public static void render() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.gui.hud.isHidden()) {
            return;
        }

        RewindConfig config = RewindClient.CONFIG;
        if (!config.playerEsp && !config.mobEsp && !config.blockEsp && !config.xray) {
            return;
        }

        if (config.playerEsp) {
            for (Player target : client.level.players()) {
                if (target == client.player || target.isRemoved() || target.isSpectator()) {
                    continue;
                }
                if (target.distanceToSqr(client.player) > 64.0D * 64.0D) {
                    continue;
                }
                Gizmos.cuboid(target.getBoundingBox().inflate(0.035D), GizmoStyle.stroke(0xF033B8FF));
            }
        }

        if (config.mobEsp) {
            AABB searchArea = client.player.getBoundingBox().inflate(40.0D);
            List<LivingEntity> entities = client.level.getEntitiesOfClass(
                    LivingEntity.class,
                    searchArea,
                    entity -> entity != client.player
                            && !(entity instanceof Player)
                            && !entity.isRemoved()
            );

            for (LivingEntity entity : entities) {
                Gizmos.cuboid(entity.getBoundingBox().inflate(0.025D), GizmoStyle.stroke(0xF0FF9429));
            }
        }

        if (config.blockEsp) {
            for (BlockPos pos : WorldBlockScanner.getEspBlocks()) {
                Gizmos.cuboid(new AABB(pos).inflate(0.025D), GizmoStyle.stroke(0xF05AFF78));
            }
        }

        if (config.xray) {
            for (BlockPos pos : WorldBlockScanner.getXrayBlocks()) {
                Gizmos.cuboid(new AABB(pos).inflate(0.035D), GizmoStyle.stroke(0xF04AB6FF));
            }
        }
    }
}
