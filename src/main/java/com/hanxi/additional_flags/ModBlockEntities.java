package com.hanxi.additional_flags;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, AdditionalFlagsMod.MODID);

    public static final RegistryObject<BlockEntityType<CustomBannerBlockEntity>> CUSTOM_BANNER = BLOCK_ENTITIES.register("custom_banner",
        () -> BlockEntityType.Builder.of(CustomBannerBlockEntity::new, AdditionalFlagsMod.BANNER_BLOCKS.stream().map(r -> r.get()).toArray(net.minecraft.world.level.block.Block[]::new)).build(null));
}
