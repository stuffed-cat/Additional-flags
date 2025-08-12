package com.hanxi.additional_flags;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.resources.ResourceLocation;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, AdditionalFlagsMod.MODID);

    public static final RegistryObject<BlockEntityType<CustomBannerBlockEntity>> CUSTOM_BANNER = BLOCK_ENTITIES.register("custom_banner",
        () -> {
            java.util.List<net.minecraft.world.level.block.Block> allBlocks = new java.util.ArrayList<>();
            for (RegistryObject<net.minecraft.world.level.block.Block> b : AdditionalFlagsMod.BANNER_BLOCKS) {
                allBlocks.add(b.get());
                // 追加 wall banner 方块
                String wallName = ForgeRegistries.BLOCKS.getKey(b.get()).getPath() + "_wall";
                net.minecraft.world.level.block.Block wallBlock = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(AdditionalFlagsMod.MODID, wallName));
                if (wallBlock != null) allBlocks.add(wallBlock);
            }
            return BlockEntityType.Builder.of(CustomBannerBlockEntity::new, allBlocks.toArray(new net.minecraft.world.level.block.Block[0])).build(null);
        });
}
