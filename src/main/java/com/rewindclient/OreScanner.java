package com.rewindclient;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class OreScanner {
    private static final List<String> RESULTS = new ArrayList<>();
    private static int ticksUntilScan;

    private OreScanner() {
    }

    public static void tick(MinecraftClient client) {
        if (!RewindClient.CONFIG.oreLocator || client.player == null || client.world == null) {
            RESULTS.clear();
            return;
        }

        if (--ticksUntilScan > 0) {
            return;
        }

        ticksUntilScan = 20;
        scan(client);
    }

    public static List<String> getResults() {
        return List.copyOf(RESULTS);
    }

    private static void scan(MinecraftClient client) {
        RewindConfig config = RewindClient.CONFIG;
        BlockPos origin = client.player.getBlockPos();
        int radius = config.oreScanRadius;
        int verticalRadius = Math.min(8, radius);

        List<OreResult> found = new ArrayList<>();

        for (int x = origin.getX() - radius; x <= origin.getX() + radius; x++) {
            for (int y = origin.getY() - verticalRadius; y <= origin.getY() + verticalRadius; y++) {
                for (int z = origin.getZ() - radius; z <= origin.getZ() + radius; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    Block block = client.world.getBlockState(pos).getBlock();
                    String name = identify(block, config);
                    if (name != null) {
                        double distance = client.player.getPos().squaredDistanceTo(x + 0.5D, y + 0.5D, z + 0.5D);
                        found.add(new OreResult(name, pos, distance));
                    }
                }
            }
        }

        found.sort(Comparator.comparingDouble(OreResult::distanceSquared));
        RESULTS.clear();

        for (int i = 0; i < Math.min(6, found.size()); i++) {
            OreResult result = found.get(i);
            int distance = (int) Math.round(Math.sqrt(result.distanceSquared()));
            BlockPos pos = result.position();
            RESULTS.add(result.name() + "  " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + "  " + distance + "m");
        }

        if (found.isEmpty()) {
            RESULTS.add("No enabled ores nearby");
        }
    }

    private static String identify(Block block, RewindConfig config) {
        if (config.oreDiamonds && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE)) return "Diamond";
        if (config.oreAncientDebris && block == Blocks.ANCIENT_DEBRIS) return "Ancient Debris";
        if (config.oreEmeralds && (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE)) return "Emerald";
        if (config.oreGold && (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE)) return "Gold";
        if (config.oreIron && (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE)) return "Iron";
        if (config.oreRedstone && (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE)) return "Redstone";
        if (config.oreLapis && (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE)) return "Lapis";
        if (config.oreCopper && (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE)) return "Copper";
        if (config.oreQuartz && block == Blocks.NETHER_QUARTZ_ORE) return "Quartz";
        if (config.oreCoal && (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE)) return "Coal";
        return null;
    }

    private record OreResult(String name, BlockPos position, double distanceSquared) {
    }
}
