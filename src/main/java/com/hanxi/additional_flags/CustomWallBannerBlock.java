package com.hanxi.additional_flags;

import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class CustomWallBannerBlock extends WallBannerBlock {
    public CustomWallBannerBlock(DyeColor color, BlockBehaviour.Properties properties) {
        super(color, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CustomBannerBlockEntity(pos, state);
    }
}
