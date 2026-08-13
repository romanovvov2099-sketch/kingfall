package com.example.kingdomfall;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class WorldGenHandler {

    @SubscribeEvent
    public void onWorldLoad(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (level.dimension() != ServerLevel.OVERWORLD) return;

        // ✅ Используем SavedData вместо сырого CompoundTag
        WorldGenData data = level.getDataStorage()
                .computeIfAbsent(WorldGenData::load, WorldGenData::create, "kingdomfall_worldgen");

        if (data.isChestGenerated()) return;

        // Находим безопасную позицию на поверхности в 3 блоках от спавна
        BlockPos spawnPos = level.getSharedSpawnPos();
        BlockPos chestPos = findSafeSurfacePos(level, spawnPos.offset(3, 0, 0));

        // Ставим сундук
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);

        // Заполняем сундук
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            ItemStack pants = new ItemStack(Items.LEATHER_LEGGINGS);
            pants.setHoverName(Component.literal(KingEventHandler.KING_PANTS_NAME));
            chest.setItem(0, pants);
            chest.setChanged();
        }

        data.setChestGenerated(true);
        KingdomFall.LOGGER.info("King's chest generated at {}", chestPos);
    }

    private BlockPos findSafeSurfacePos(ServerLevel level, BlockPos start) {
        for (int y = 100; y > level.getMinBuildHeight(); y--) {
            BlockPos pos = new BlockPos(start.getX(), y, start.getZ());
            if (level.getBlockState(pos).isAir()
                    && !level.getBlockState(pos.below()).isAir()) {
                return pos;
            }
        }
        return start.above();
    }
}