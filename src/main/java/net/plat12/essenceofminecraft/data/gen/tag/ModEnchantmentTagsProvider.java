package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.enchantment.ModEnchantments;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModEnchantmentTagsProvider extends EnchantmentTagsProvider {

    public ModEnchantmentTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addToTag(ModEnchantments.TREASURE_ENCHANTMENTS, EnchantmentTags.TREASURE);
        addToTag(ModEnchantments.NON_TREASURE_ENCHANTMENTS, EnchantmentTags.NON_TREASURE);
        addToTag(ModEnchantments.CURSE_ENCHANTMENTS, EnchantmentTags.CURSE);
        addToTag(ModEnchantments.TRADABLE_ENCHANTMENTS, EnchantmentTags.TRADEABLE);
        addToTag(ModEnchantments.LOOTABLE_ENCHANTMENTS, EnchantmentTags.ON_RANDOM_LOOT);
        addToTag(ModEnchantments.UNPERFECTABLE_ENCHANTMENTS, ModTags.Enchantments.UNPERFECTABLE);
        addToTag(ModEnchantments.UNOBTAINABLE_ENCHANTMENTS, ModTags.Enchantments.UNOBTAINABLE);
        this.tag(EnchantmentTags.ARMOR_EXCLUSIVE).addOptional(ModEnchantments.MAGIC_PROTECTION);
        this.tag(ModTags.Enchantments.UNPERFECTABLE).addTags(EnchantmentTags.CURSE);
        addToTag(Tags.Enchantments.ENTITY_DEFENSE_ENHANCEMENTS, ModEnchantments.MAGIC_PROTECTION, ModEnchantments.EVASION, ModEnchantments.TEMPER, ModEnchantments.RAMPART);
        addToTag(Tags.Enchantments.ENTITY_AUXILIARY_MOVEMENT_ENHANCEMENTS, ModEnchantments.ASCENT, ModEnchantments.BALLAST, ModEnchantments.VAULT);
        addToTag(Tags.Enchantments.WEAPON_DAMAGE_ENHANCEMENTS, ModEnchantments.BALLISTA, ModEnchantments.OVERKILL);

        tag(ModTags.Enchantments.TRADABLE_NON_TREASURE)
                .addTag(EnchantmentTags.TRADEABLE)
                .remove(EnchantmentTags.TREASURE)
                .remove(EnchantmentTags.CURSE);

        tag(ModTags.Enchantments.TRADABLE_TREASURE)
                .addTag(EnchantmentTags.TRADEABLE)
                .remove(EnchantmentTags.NON_TREASURE)
                .remove(EnchantmentTags.CURSE);


    }


    private void addToTag(Set<ResourceKey<Enchantment>> keys, TagKey<Enchantment> tag) {
        this.addToTag(tag, keys.toArray(ResourceKey[]::new));
    }

    @SafeVarargs
    private void addToTag(TagKey<Enchantment> tag, ResourceKey<Enchantment>... keys) {
        Arrays.stream(keys).sorted().forEach(key -> this.tag(tag).addOptional(key));
    }
}
