package com.shuuphe.adgmod;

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
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import com.shuuphe.adgmod.config.ADGModConfig;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = ADGMod.MOD_ID)
public final class ADGMiner {

    private ADGMiner() {
    }

    private static final Set<Block> BASE_VEIN_BLOCKS = Set.of(
            Blocks.ANDESITE,
            Blocks.DIORITE,
            Blocks.GRANITE
    );

    private record Settings(
            ADGModConfig.SneakMode sneakMode,
            boolean breakInCreative,
            boolean lootInCreative,
            double durabilityPerBlock,
            boolean preserveToolFromBreaking,
            ADGModConfig.BreakMode breakMode,
            int maxScanSize,
            int minSize,
            int maxSize,
            ADGModConfig.MaxSizeAction maxSizeAction,
            List<? extends String> adjacentBlocksAllowed,
            ADGModConfig.AdjacentStopMode adjacentStopMode,
            List<? extends String> extraVeinBlocks
    ) {
        static Settings read() {
            return new Settings(
                    ADGModConfig.SNEAK_MODE.get(),
                    ADGModConfig.BREAK_IN_CREATIVE.get(),
                    ADGModConfig.LOOT_IN_CREATIVE.get(),
                    ADGModConfig.DURABILITY_PER_BLOCK.get(),
                    ADGModConfig.PRESERVE_TOOL_FROM_BREAKING.get(),
                    ADGModConfig.BREAK_MODE.get(),
                    ADGModConfig.MAX_SCAN_SIZE.get(),
                    ADGModConfig.MIN_SIZE.get(),
                    ADGModConfig.MAX_SIZE.get(),
                    ADGModConfig.MAX_SIZE_ACTION.get(),
                    ADGModConfig.ADJACENT_BLOCKS_ALLOWED.get(),
                    ADGModConfig.ADJACENT_STOP_MODE.get(),
                    ADGModConfig.EXTRA_VEIN_BLOCKS.get()
            );
        }
    }

    private static Set<Block> veinBlocks(Settings config) {
        Set<Block> result = new HashSet<>(BASE_VEIN_BLOCKS);
        for (String idStr : config.extraVeinBlocks()) {
            Identifier id = Identifier.tryParse(idStr);
            if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
                continue;
            }
            result.add(BuiltInRegistries.BLOCK.getValue(id));
        }
        return result;
    }

    private static Set<Block> adjacentAllowedBlocks(Settings config) {
        Set<Block> result = new HashSet<>();
        for (String idStr : config.adjacentBlocksAllowed()) {
            Identifier id = Identifier.tryParse(idStr);
            if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) {
                continue;
            }
            result.add(BuiltInRegistries.BLOCK.getValue(id));
        }
        return result;
    }

    // LOWEST for now
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) {
            return;
        }

        Player player = event.getPlayer();
        BlockPos origin = event.getPos().immutable();
        BlockState state = event.getState();

        Settings config = Settings.read();

        switch (config.sneakMode()) {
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
        if (isCreative && !config.breakInCreative()) {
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

        if (veinSize < config.minSize()) {
            return;
        }

        if (veinSize > config.maxSize()) {
            if (config.maxSizeAction() == ADGModConfig.MaxSizeAction.ABORT) {
                return;
            }
            vein = capVein(vein, config.maxSize() - 1);
        }

        boolean shouldDrop = !isCreative || config.lootInCreative();

        if (config.breakMode() == ADGModConfig.BreakMode.CASCADE) {
            if (!payForBlock(tool, player, config)) {
                return;
            }
            queueCascade(level, origin, targetBlock, vein);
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

    private static boolean payForBlock(ItemStack tool, Player player, Settings config) {
        // fixes the issue of blocks being broken more than the durability of tool when preserve tool breaking is off.
        if (tool.isEmpty()) {
            return false;
        }
        if (!tool.isDamageableItem() || config.durabilityPerBlock() <= 0) {
            return true;
        }
        int amount = rollPerBlockAmount(config.durabilityPerBlock());
        if (amount <= 0) {
            return true;
        }
        int remaining = tool.getMaxDamage() - tool.getDamageValue();
        if (config.preserveToolFromBreaking()) {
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

    private static VeinScanResult scanVein(Level level, BlockPos origin, Block targetBlock, Settings config) {
        LinkedHashSet<BlockPos> vein = new LinkedHashSet<>();
        Set<BlockPos> visited = new HashSet<>();
        visited.add(origin);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);

        Set<Block> allowedAdjacent = adjacentAllowedBlocks(config);

        while (!queue.isEmpty() && vein.size() < config.maxScanSize()) {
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
                if (config.adjacentStopMode() == ADGModConfig.AdjacentStopMode.STOP_ALL) {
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
                    if (vein.size() >= config.maxScanSize()) {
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

    private record PendingCascade(Level level, BlockPos origin, BlockPos source, BlockState state) {
    }

    private static final List<PendingCascade> PENDING_CASCADES = new ArrayList<>();

    private static void queueCascade(Level level, BlockPos origin, Block targetBlock, LinkedHashSet<BlockPos> vein) {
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
        level.removeBlock(source, false);
        PENDING_CASCADES.add(new PendingCascade(level, origin, source, sourceState));
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (PENDING_CASCADES.isEmpty()) {
            return;
        }
        Level level = event.getLevel();
        PENDING_CASCADES.removeIf(pending -> {
            if (pending.level() != level) {
                return false;
            }
            if (level.getBlockState(pending.origin()).isAir()) {
                level.setBlock(pending.origin(), pending.state(), Block.UPDATE_ALL);
            } else if (level.getBlockState(pending.source()).isAir()) {
                level.setBlock(pending.source(), pending.state(), Block.UPDATE_ALL);
            }
            return true;
        });
    }
}