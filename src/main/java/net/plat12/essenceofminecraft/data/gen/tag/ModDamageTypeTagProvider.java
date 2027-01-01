package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.concurrent.CompletableFuture;

public class ModDamageTypeTagProvider extends TagsProvider<DamageType> {
    public ModDamageTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.DAMAGE_TYPE, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.DamageTypes.IS_MAGIC).add(DamageTypes.MAGIC, DamageTypes.INDIRECT_MAGIC);
        tag(DamageTypeTags.NO_KNOCKBACK).add(ModUtils.EXTREME_HEAT);
        tag(DamageTypeTags.BYPASSES_SHIELD).add(ModUtils.EXTREME_HEAT, ModUtils.ELECTRICITY);
        tag(DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES).add(ModUtils.EXTREME_HEAT, ModUtils.ELECTRICITY);
        tag(Tags.DamageTypes.IS_ENVIRONMENT).add(ModUtils.EXTREME_HEAT, ModUtils.ELECTRICITY);
    }
}
