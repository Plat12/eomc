package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.entity.npc.villager.VillagerType;

import java.util.concurrent.CompletableFuture;

public class ModVillagerTypeTagProvider extends TagsProvider<VillagerType> {
    public ModVillagerTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.VILLAGER_TYPE, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.VillagerTypes.TRADES_POWERFUL_ENCHANTMENTS).add(VillagerType.SWAMP, VillagerType.JUNGLE);
    }
}
