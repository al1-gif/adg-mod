package com.shuuphe.adgmod;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.shuuphe.adgmod.config.ADGModConfig;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ADGMiner {

    private ADGMiner() {
    }

    private static final Set<Block> BASE_VEIN_BLOCKS = Set.of(
            Blocks.ANDESITE,
            Blocks.DIORITE,
            Blocks.GRANITE
    );

    private static Set<Block> veinBlocks(ADGModConfig config) {
        Set<Block> result = new HashSet<>(BASE_VEIN_BLOCKS);
        for (String idStr : config.extraVeinBlocks) {
            Identifier id = Identifier.tryParse(idStr);
            if (id == null) {
                continue;
            }
            Block block = BuiltInRegistries.BLOCK.getValue(id);
            result.add(block);
        }
        return result;
    }

    private static Set<Block> adjacentAllowedBlocks(ADGModConfig config) {
        return config.adjacentBlocksAllowed.stream()
                .map(Identifier::tryParse)
                .filter(id -> id != null)
                .map(BuiltInRegistries.BLOCK::getValue)
                .collect(java.util.stream.Collectors.toSet());
    }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register(ADGMiner::onBlockBreak);
    }

    private static void onBlockBreak(Level level, Player player, BlockPos origin,
                                     BlockState state, net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        ADGModConfig config = ADGModConfig.get();

        switch (config.sneakMode) {
            case SNEAK_ENABLE -> {
                if (!player.isShiftKeyDown()) {
                    return;
                }
            }
            case SNEAK_DISABLE -> {
                if (player.isShiftKeyDown()) {
                    return;
                }
            }
            case IGNORE -> {
            }
        }

        boolean isCreative = player.isCreative();
        if (isCreative && !config.breakInCreative) {
            return;
        }

        if (!veinBlocks(config).contains(state.getBlock())) {
            return;
        }

        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty() || !tool.isCorrectToolForDrops(state)) {
            return;
        }

        Block targetBlock = state.getBlock();

        VeinScanResult scanResult = scanVein(level, origin, targetBlock, config);
        if (scanResult.aborted) {
            return;
        }

        LinkedHashSet<BlockPos> vein = scanResult.vein;
        int veinSize = vein.size() + 1;

        if (veinSize < config.minSize) {
            return;
        }

        if (veinSize > config.maxSize) {
            if (config.maxSizeAction == ADGModConfig.MaxSizeAction.ABORT) {
                return;
            }
            vein = capVein(vein, config.maxSize - 1);
        }

        boolean shouldDrop = !isCreative || config.lootInCreative;

        if (config.breakMode == ADGModConfig.BreakMode.CASCADE) {
            if (!payForBlock(tool, player, config)) {
                return;
            }
            cascadeMine(level, origin, targetBlock, vein);
            return;
        }

        List<BlockPos> blocksToBreak = new ArrayList<>();
        for (BlockPos pos : vein) {
            if (!payForBlock(tool, player, config)) {
                break;
            }
            blocksToBreak.add(pos);
        }

        for (BlockPos pos : blocksToBreak) {
            if (!level.getBlockState(pos).is(targetBlock)) {
                continue;
            }
            level.destroyBlock(pos, shouldDrop, player);
        }
    }

    private static boolean payForBlock(ItemStack tool, Player player, ADGModConfig config) {
        // fixes the issue of blocks being broken more than the durability of tool when preserve tool breaking is off.
        if (tool.isEmpty()) {
            return false;
        }
        if (!tool.isDamageableItem() || config.durabilityPerBlock <= 0) {
            return true;
        }
        int amount = rollPerBlockAmount(config.durabilityPerBlock);
        if (amount <= 0) {
            return true;
        }
        int remaining = tool.getMaxDamage() - tool.getDamageValue();
        if (config.preserveToolFromBreaking) {
            // 2 cause vanilla takes 1 more for the block you mined after dis event runs
            if (remaining - amount < 2) {
                return false;
            }
        } else if (remaining <= 1) {
            // 1 for block we mined
            return false;
        }
        tool.hurtAndBreak(amount, player, EquipmentSlot.MAINHAND);
        return true;
    }

    private static int rollPerBlockAmount(double durabilityPerBlock) {
        int base = (int) durabilityPerBlock;
        double frac = durabilityPerBlock - base;
        if (frac > 0 && Math.random() < frac) {
            base++;
        }
        return base;
    }

    private static BlockPos[] sixNeighbors(BlockPos pos) {
        return new BlockPos[]{
                pos.above(), pos.below(),
                pos.north(), pos.south(),
                pos.east(), pos.west()
        };
    }

    private record VeinScanResult(LinkedHashSet<BlockPos> vein, boolean aborted) {
    }

    private static VeinScanResult scanVein(Level level, BlockPos origin, Block targetBlock, ADGModConfig config) {
        LinkedHashSet<BlockPos> vein = new LinkedHashSet<>();
        Set<BlockPos> visited = new HashSet<>();
        visited.add(origin);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);

        Set<Block> allowedAdjacent = adjacentAllowedBlocks(config);

        while (!queue.isEmpty() && vein.size() < config.maxScanSize) {
            BlockPos pos = queue.poll();

            boolean touchesDisallowed = false;
            if (!allowedAdjacent.isEmpty()) {
                for (BlockPos neighbor : sixNeighbors(pos)) {
                    BlockState neighborState = level.getBlockState(neighbor);
                    if (neighborState.is(targetBlock) || neighborState.isAir()) {
                        continue;
                    }
                    if (!allowedAdjacent.contains(neighborState.getBlock())) {
                        touchesDisallowed = true;
                        break;
                    }
                }
            }

            if (touchesDisallowed) {
                if (config.adjacentStopMode == ADGModConfig.AdjacentStopMode.STOP_ALL) {
                    return new VeinScanResult(new LinkedHashSet<>(), true);
                }
                continue;
            }

            for (BlockPos neighbor : sixNeighbors(pos)) {
                if (visited.contains(neighbor)) {
                    continue;
                }
                BlockState neighborState = level.getBlockState(neighbor);
                if (neighborState.is(targetBlock)) {
                    visited.add(neighbor);
                    vein.add(neighbor);
                    if (vein.size() >= config.maxScanSize) {
                        break;
                    }
                    queue.add(neighbor);
                }
            }
        }

        return new VeinScanResult(vein, false);
    }

    private static LinkedHashSet<BlockPos> capVein(LinkedHashSet<BlockPos> vein, int limit) {
        if (limit >= vein.size()) {
            return vein;
        }
        LinkedHashSet<BlockPos> capped = new LinkedHashSet<>();
        int count = 0;
        for (BlockPos pos : vein) {
            if (count >= limit) {
                break;
            }
            capped.add(pos);
            count++;
        }
        return capped;
    }

    private static void cascadeMine(Level level, BlockPos origin, Block targetBlock, LinkedHashSet<BlockPos> vein) {
        BlockPos source = null;
        for (BlockPos pos : vein) {
            if (level.getBlockState(pos).is(targetBlock)) {
                source = pos;
            }
        }
        if (source == null) {
            return;
        }
        BlockState sourceState = level.getBlockState(source);
        level.setBlock(origin, sourceState, Block.UPDATE_ALL);
        level.removeBlock(source, false);
    }
}