package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.concurrent.CompletableFuture;

public class ModWorldPresetTagProvider extends TagsProvider<WorldPreset> {
    public ModWorldPresetTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.WORLD_PRESET, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(WorldPresetTags.NORMAL).replace(true).add(WorldPresets.LARGE_BIOMES, WorldPresets.FLAT, WorldPresets.NORMAL,
                WorldPresets.AMPLIFIED, WorldPresets.SINGLE_BIOME_SURFACE);
    }
}
