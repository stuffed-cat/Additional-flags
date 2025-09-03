package com.hanxi.additional_flags.mixin;

import com.hanxi.additional_flags.AdditionalFlagsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuiltInRegistries.class)
public class BannerPatternRegistryMixin {

    // Inject at the end of class static init to ensure registries exist but before freeze completes.
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void additional_flags$injectBannerPatterns(CallbackInfo ci) {
        Registry<BannerPattern> reg = BuiltInRegistries.BANNER_PATTERN;
        if (reg == null) return;
        for (int i = 1; i <= 90; i++) {
            String name = String.format("banner_%02d", i);
            ResourceLocation id = new ResourceLocation(AdditionalFlagsMod.MODID, name);
            if (reg.containsKey(id)) continue;
            // In 1.20.1 constructor expects translation key
            String translationKey = "banner." + AdditionalFlagsMod.MODID + "." + name;
            BannerPattern pattern = new BannerPattern(translationKey);
            Registry.register(reg, id, pattern);
        }
    }
}
