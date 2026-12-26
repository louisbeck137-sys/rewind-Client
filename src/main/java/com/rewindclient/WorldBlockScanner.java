package com.rewindclient;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public final class WorldBlockScanner {
    private static final int HORIZONTAL_RADIUS = 16;
    private static final int VERTICAL_RADIUS = 8;
    private static final int WIDTH = HORIZONTAL_RADIUS * 2 + 1;
    private static final int DEPTH = WIDTH;
    private static final int HEIGHT = VERTICAL_RADIUS * 2 + 1;
    private static final int TOTAL_BLOCKS = WIDTH * DEPTH * HEIGHT;
    private static final int BLOCKS_PER_TICK = 1024;

    private static List<BlockPos> espBlocks = List.of();
    private static List<BlockPos> xrayBlocks = List.of();
    private static final List<BlockPos> nextEspBlocks = new ArrayList<>();
    private static final List<BlockPos> nextXrayBlocks = new ArrayList<>();

    private static BlockPos scanOrigin;
    private static Object scanLevel;
    private static int scanCursor;
    private static int ticksUntilNextScan;

    private WorldBlockScanner() {
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null
                || (!RewindClient.CONFIG.blockEsp && !RewindClient.CONFIG.xray)) {
            clear();
            return;
        }

        BlockPos playerPos = client.player.blockPosition();
        if (scanLevel != client.level) {
            resetScan();
            scanLevel = client.level;
        }

        if (scanOrigin != null && playerPos.distManhattan(scanOrigin) > 8) {
            resetScan();
        }

        if (scanOrigin == null) {
            if (ticksUntilNextScan > 0) {
                ticksUntilNextScan--;
                return;
            }
            scanOrigin = playerPos.immutable();
            scanCursor = 0;
            nextEspBlocks.clear();
            nextXrayBlocks.clear();
        }

        int scanEnd = Math.min(scanCursor + BLOCKS_PER_TICK, TOTAL_BLOCKS);
        for (int index = scanCursor; index < scanEnd; index++) {
            int x = (index % WIDTH) - HORIZONTAL_RADIUS;
            int z = ((index / WIDTH) % DEPTH) - HORIZONTAL_RADIUS;
            int y = (index / (WIDTH * DEPTH)) - VERTICAL_RADIUS;
            BlockPos pos = scanOrigin.offset(x, y, z);
            Block block = client.level.getBlockState(pos).getBlock();

            if (RewindClient.CONFIG.blockEsp && isContainerOrSpawner(block)) {
                nextEspBlocks.add(pos);
            }
            if (RewindClient.CONFIG.xray && isOre(block)) {
                nextXrayBlocks.add(pos);
            }
        }

        scanCursor = scanEnd;
        if (scanCursor >= TOTAL_BLOCKS) {
            espBlocks = List.copyOf(nextEspBlocks);
            xrayBlocks = List.copyOf(nextXrayBlocks);
            scanOrigin = null;
            scanCursor = 0;
            ticksUntilNextScan = 10;
        }
    }

    public static List<BlockPos> getEspBlocks() {
        return espBlocks;
    }

    public static List<BlockPos> getXrayBlocks() {
        return xrayBlocks;
    }

    public static void clear() {
        espBlocks = List.of();
        xrayBlocks = List.of();
        nextEspBlocks.clear();
        nextXrayBlocks.clear();
        resetScan();
        scanLevel = null;
    }

    private static void resetScan() {
        scanOrigin = null;
        scanCursor = 0;
        ticksUntilNextScan = 0;
        nextEspBlocks.clear();
        nextXrayBlocks.clear();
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
