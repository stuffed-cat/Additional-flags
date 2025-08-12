package com.hanxi.additional_flags;

import net.minecraft.world.item.BannerItem;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.item.Item;

public class CustomBannerItem extends BannerItem {
    private final String translationKey;

    public CustomBannerItem(BannerBlock block, WallBannerBlock wallBlock, Item.Properties properties, String translationKey) {
        super(block, wallBlock, properties);
        this.translationKey = translationKey;
    }

    @Override
    public String getDescriptionId() {
        return this.translationKey;
    }
}
