package com.rewindclient;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public final class WorldBlockScanner {
    private static final List<BlockPos> ESP_BLOCKS = new ArrayList<>();
    private static final List<BlockPos> XRAY_BLOCKS = new ArrayList<>();
    private static int ticksUntilScan;

    private WorldBlockScanner() {
    }

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null
                || (!RewindClient.CONFIG.blockEsp && !RewindClient.CONFIG.xray)) {
            clear();
            return;
        }

        if (ticksUntilScan > 0) {
            ticksUntilScan--;
            return;
        }

        ticksUntilScan = 10;
        scan(client);
    }

    public static List<BlockPos> getEspBlocks() {
        return List.copyOf(ESP_BLOCKS);
    }

    public static List<BlockPos> getXrayBlocks() {
        return List.copyOf(XRAY_BLOCKS);
    }

    public static void clear() {
        ESP_BLOCKS.clear();
        XRAY_BLOCKS.clear();
        ticksUntilScan = 0;
    }

    private static void scan(MinecraftClient client) {
        ESP_BLOCKS.clear();
        XRAY_BLOCKS.clear();

        BlockPos origin = client.player.getBlockPos();
        int horizontalRadius = 16;
        int verticalRadius = 8;

        for (int x = origin.getX() - horizontalRadius; x <= origin.getX() + horizontalRadius; x++) {
            for (int y = origin.getY() - verticalRadius; y <= origin.getY() + verticalRadius; y++) {
                for (int z = origin.getZ() - horizontalRadius; z <= origin.getZ() + horizontalRadius; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    Block block = client.world.getBlockState(pos).getBlock();

                    if (RewindClient.CONFIG.blockEsp && isContainerOrSpawner(block)) {
                        ESP_BLOCKS.add(pos);
                    }
                    if (RewindClient.CONFIG.xray && isOre(block)) {
                        XRAY_BLOCKS.add(pos);
                    }
                }
            }
        }
    }

    private static boolean isContainerOrSpawner(Block block) {
        return block == Blocks.CHEST
                || block == Blocks.TRAPPED_CHEST
                || block == Blocks.ENDER_CHEST
                || block == Blocks.BARREL
                || block == Blocks.SPAWNER;
    }

    private static boolean isOre(Block block) {
        return block == Blocks.DIAMOND_ORE
                || block == Blocks.DEEPSLATE_DIAMOND_ORE
                || block == Blocks.ANCIENT_DEBRIS
                || block == Blocks.EMERALD_ORE
                || block == Blocks.DEEPSLATE_EMERALD_ORE
                || block == Blocks.GOLD_ORE
                || block == Blocks.DEEPSLATE_GOLD_ORE
                || block == Blocks.NETHER_GOLD_ORE
                || block == Blocks.IRON_ORE
                || block == Blocks.DEEPSLATE_IRON_ORE
                || block == Blocks.REDSTONE_ORE
                || block == Blocks.DEEPSLATE_REDSTONE_ORE
                || block == Blocks.LAPIS_ORE
                || block == Blocks.DEEPSLATE_LAPIS_ORE
                || block == Blocks.COPPER_ORE
                || block == Blocks.DEEPSLATE_COPPER_ORE
                || block == Blocks.NETHER_QUARTZ_ORE
                || block == Blocks.COAL_ORE
                || block == Blocks.DEEPSLATE_COAL_ORE;
    }
}
