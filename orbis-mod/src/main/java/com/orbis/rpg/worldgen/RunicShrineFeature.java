package com.orbis.rpg.worldgen;

import com.mojang.serialization.Codec;
import com.orbis.rpg.mob.entity.RunicGolemEntity;
import com.orbis.rpg.ritual.OrbisBlocks;
import com.orbis.rpg.summon.OrbisEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class RunicShrineFeature extends Feature<NoneFeatureConfiguration> {
    public RunicShrineFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        BlockState below = level.getBlockState(origin.below());
        if (!below.isSolid() || !level.getFluidState(origin).isEmpty() || !level.getFluidState(origin.below()).isEmpty()) {
            return false;
        }
        if (below.is(BlockTags.LEAVES) || below.is(BlockTags.LOGS)) {
            return false;
        }

        // Clear air space above platform
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 11) {
                    continue;
                }
                for (int dy = 0; dy <= 4; dy++) {
                    BlockPos clearPos = origin.offset(dx, dy, dz);
                    if (!level.getBlockState(clearPos).is(Blocks.BEDROCK)) {
                        level.setBlock(clearPos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                // Floor & foundation
                BlockPos floorPos = origin.offset(dx, -1, dz);
                boolean isCenter = dx == 0 && dz == 0;
                boolean isRing = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                BlockState floorState = isCenter
                        ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
                        : (isRing ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                level.setBlock(floorPos, floorState, 2);

                BlockPos supportPos = origin.offset(dx, -2, dz);
                if (!level.getBlockState(supportPos).isSolid()) {
                    level.setBlock(supportPos, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 2);
                }
            }
        }

        // Corner pillars with soul lanterns
        int[][] corners = {{-2, -2}, {2, -2}, {-2, 2}, {2, 2}};
        for (int[] c : corners) {
            level.setBlock(origin.offset(c[0], 0, c[1]), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
            level.setBlock(origin.offset(c[0], 1, c[1]), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(), 2);
            level.setBlock(origin.offset(c[0], 2, c[1]), Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 2);
            level.setBlock(origin.offset(c[0], 3, c[1]), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
        }

        // Two ritual pedestals flanking the center
        level.setBlock(origin.offset(-2, 0, 0), OrbisBlocks.RITUAL_PEDESTAL.get().defaultBlockState(), 2);
        level.setBlock(origin.offset(2, 0, 0), OrbisBlocks.RITUAL_PEDESTAL.get().defaultBlockState(), 2);

        // Treasure chest at the back edge
        BlockPos chestPos = origin.offset(0, 0, -2);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 2);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainer container) {
            container.setLootTable(OrbisLootTables.RUNIC_SHRINE_CHEST, random.nextLong());
        }

        // Guardian Runic Golem
        RunicGolemEntity guardian = OrbisEntities.RUNIC_GOLEM.get().create(level.getLevel());
        if (guardian != null) {
            guardian.moveTo(origin.getX() + 0.5D, origin.getY() + 0.1D, origin.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            guardian.setPersistenceRequired();
            guardian.finalizeSpawn(level, level.getCurrentDifficultyAt(origin), MobSpawnType.STRUCTURE, null);
            level.addFreshEntity(guardian);
        }

        return true;
    }
}
