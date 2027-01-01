package net.plat12.essenceofminecraft.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.worldgen.tree.MegaFungusFeature;

public class ModFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
            DeferredRegister.create(Registries.FEATURE_TYPE, EssenceOfMinecraft.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MegaFungusFeature>> MEGA_FUNGUS =
            FEATURES.register("mega_fungus", () -> MegaFungusFeature.CODEC);

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
