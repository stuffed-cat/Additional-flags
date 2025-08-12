package com.hanxi.additional_flags;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class CustomBannerBlockEntity extends BlockEntity {
    public CustomBannerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CUSTOM_BANNER.get(), pos, state);
    }
}
