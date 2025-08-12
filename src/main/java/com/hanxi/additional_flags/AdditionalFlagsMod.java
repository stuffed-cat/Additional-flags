package com.hanxi.additional_flags;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(AdditionalFlagsMod.MODID)
public class AdditionalFlagsMod {
    public static final String MODID = "additional_flags";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    // 旗帜家纹物品注册
    public static final java.util.List<RegistryObject<Item>> BANNER_ITEMS = new java.util.ArrayList<>();
    static {
        for (int i = 0; i < 90; i++) {
            String regName = String.format("banner_%02d", i + 1);
            BANNER_ITEMS.add(ITEMS.register(regName, () -> new Item(new Item.Properties())));
        }
    }

    // ...existing code...

    public AdditionalFlagsMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
    modEventBus.addListener(this::clientSetup);
    modEventBus.addListener(this::buildCreativeTab);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // common setup tasks
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        // client setup tasks
    }

    private void buildCreativeTab(final BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (RegistryObject<Item> item : BANNER_ITEMS) {
                event.accept(item.get());
            }
        }
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
