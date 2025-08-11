package com.example.currency;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(CurrencyMod.MODID);

    public static final DeferredItem<Item> COPPER_COIN = REGISTER.registerSimpleItem("copper_coin", new Item.Properties());
    public static final DeferredItem<Item> SILVER_COIN = REGISTER.registerSimpleItem("silver_coin", new Item.Properties());
    public static final DeferredItem<Item> GOLD_COIN = REGISTER.registerSimpleItem("gold_coin", new Item.Properties());
}
