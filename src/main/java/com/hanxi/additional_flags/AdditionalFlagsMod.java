package com.hanxi.additional_flags;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(AdditionalFlagsMod.MODID)
public class AdditionalFlagsMod {
    public static final String MODID = "additional_flags";
    private static final Logger LOGGER = LoggerFactory.getLogger(AdditionalFlagsMod.class);

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    // 旗帜家纹物品注册
    public static final java.util.List<RegistryObject<Item>> BANNER_ITEMS = new java.util.ArrayList<>();
    static {
        for (int i = 0; i < 90; i++) {
            String regName = String.format("banner_%02d", i + 1);
            // 为每个物品创建对应的 Banner Pattern 标签：additional_flags:pattern_item/banner_XX
            String tagPath = "pattern_item/" + regName;
            TagKey<BannerPattern> patternTag = TagKey.create(Registries.BANNER_PATTERN, id(tagPath));
            BANNER_ITEMS.add(ITEMS.register(regName, () -> new BannerPatternItem(patternTag, new Item.Properties().stacksTo(1))));
        }
    }

    // ...existing code...

    public AdditionalFlagsMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
    modEventBus.addListener(this::clientSetup);
    modEventBus.addListener(this::buildCreativeTab);
    // server events
    MinecraftForge.EVENT_BUS.addListener(this::onServerStarted);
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

    private void onServerStarted(final ServerStartedEvent event) {
        try {
            RegistryAccess access = event.getServer().registryAccess();
            Registry<BannerPattern> reg = access.registryOrThrow(Registries.BANNER_PATTERN);
            TagKey<BannerPattern> tagKey = TagKey.create(Registries.BANNER_PATTERN, id("pattern_item/banner_01"));
            var optSet = reg.getTag(tagKey);
            if (optSet.isPresent()) {
                var set = optSet.get();
                long count = set.stream().count();
                boolean hasSelf = set.stream().anyMatch(h -> reg.getKey(h.value()).equals(id("banner_01")));
                LOGGER.info("[AdditionalFlags] Tag {} resolved: size={}, contains banner_01={}.", tagKey.location(), count, hasSelf);
            } else {
                LOGGER.warn("[AdditionalFlags] Tag {} NOT present.", tagKey.location());
            }

            // list all patterns from our namespace
            long ourCount = reg.keySet().stream().filter(rl -> rl.getNamespace().equals(MODID)).count();
            LOGGER.info("[AdditionalFlags] BannerPattern registry entries with namespace '{}': {}", MODID, ourCount);
            reg.keySet().stream()
                .filter(rl -> rl.getNamespace().equals(MODID))
                .sorted()
                .limit(20)
                .forEach(rl -> LOGGER.info("[AdditionalFlags] pattern present: {}", rl));
            if (ourCount > 20) {
                LOGGER.info("[AdditionalFlags] ... and {} more", (ourCount - 20));
            }

            // check item registry presence
            var itemReg = access.registryOrThrow(Registries.ITEM);
            var itemKey = id("banner_01");
            var item = itemReg.get(itemKey);
            LOGGER.info("[AdditionalFlags] Item registry contains {}: {}", itemKey, item != null);
            long ourItems = itemReg.keySet().stream().filter(rl -> rl.getNamespace().equals(MODID)).count();
            LOGGER.info("[AdditionalFlags] Item registry entries with namespace '{}': {}", MODID, ourItems);
            itemReg.keySet().stream()
                .filter(rl -> rl.getNamespace().equals(MODID))
                .sorted()
                .limit(20)
                .forEach(rl -> LOGGER.info("[AdditionalFlags] item present: {}", rl));
        } catch (Throwable t) {
            LOGGER.error("[AdditionalFlags] Error checking banner pattern tags", t);
        }
    }
}
