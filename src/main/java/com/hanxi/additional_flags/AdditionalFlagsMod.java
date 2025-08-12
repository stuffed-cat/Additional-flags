package com.hanxi.additional_flags;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.client.event.EntityRenderersEvent;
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
    private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);

    // 旗帜家纹物品注册
    public static final java.util.List<RegistryObject<net.minecraft.world.level.block.Block>> BANNER_BLOCKS = new java.util.ArrayList<>();
    public static final java.util.List<RegistryObject<Item>> BANNER_ITEMS = new java.util.ArrayList<>();
    static {
        for (int i = 0; i < 90; i++) {
            String regName = String.format("banner_%02d", i + 1);
            String translationKey = "item.additional_flags." + regName;
            // 注册自定义旗帜方块，确保 BlockEntity 正确
            RegistryObject<net.minecraft.world.level.block.Block> bannerBlock = BLOCKS.register(regName, () -> new com.hanxi.additional_flags.CustomBannerBlock(net.minecraft.world.item.DyeColor.WHITE, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(0.8F).sound(net.minecraft.world.level.block.SoundType.WOOL).noOcclusion()));
            RegistryObject<net.minecraft.world.level.block.Block> wallBannerBlock = BLOCKS.register(regName + "_wall", () -> new com.hanxi.additional_flags.CustomWallBannerBlock(net.minecraft.world.item.DyeColor.WHITE, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(0.8F).sound(net.minecraft.world.level.block.SoundType.WOOL).noOcclusion()));
            BANNER_BLOCKS.add(bannerBlock);
            // 注册物品，绑定自定义方块，使用自定义 BannerItem
            BANNER_ITEMS.add(ITEMS.register(regName, () -> new com.hanxi.additional_flags.CustomBannerItem(
                (net.minecraft.world.level.block.BannerBlock) bannerBlock.get(),
                (net.minecraft.world.level.block.WallBannerBlock) wallBannerBlock.get(),
                new Item.Properties(),
                translationKey
            )));
        }
    }

    public AdditionalFlagsMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);
        BLOCKS.register(modEventBus);
        com.hanxi.additional_flags.ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::buildCreativeTab);
        modEventBus.addListener(this::registerRenderers);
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

    private void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
            com.hanxi.additional_flags.ModBlockEntities.CUSTOM_BANNER.get(),
            com.hanxi.additional_flags.client.CustomBannerRenderer::new
        );
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
