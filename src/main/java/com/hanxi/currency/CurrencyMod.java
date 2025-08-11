package com.hanxi.currency;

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

@Mod(CurrencyMod.MODID)
public class CurrencyMod {
    public static final String MODID = "currency";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> PAN_JIN = ITEMS.register("pan_jin", () -> new Item(new Item.Properties())) ;
    public static final RegistryObject<Item> YI_FEN_YIN = ITEMS.register("yi_fen_yin", () -> new Item(new Item.Properties())) ;
    public static final RegistryObject<Item> YONG_LE_TONG_BAO = ITEMS.register("yong_le_tong_bao", () -> new Item(new Item.Properties())) ;

    public CurrencyMod() {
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
            event.accept(PAN_JIN.get());
            event.accept(YI_FEN_YIN.get());
            event.accept(YONG_LE_TONG_BAO.get());
        }
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
