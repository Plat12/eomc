package net.plat12.essenceofminecraft.data.gen.vanilla;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.triggers.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;


public class VanillaAdvancementOverrides extends AdvancementSubProvider {
    public VanillaAdvancementOverrides(BootstrapContext<Advancement> output) {
        super(output);
    }

    private Criterion<?> insideStructure(ResourceKey<Structure> structure) {
        return PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(
                this.output.lookup(Registries.STRUCTURE).getOrThrow(structure)));
    }

    private void override(String id, String parent, ItemLike icon, String criterionName, Criterion<?> criterion) {
        String key = "advancements." + id.replace('/', '.');
        Advancement.Builder.advancement()
                .parent(new AdvancementHolder(Identifier.parse(parent), null))
                .display(icon.asItem(), Component.translatable(key + ".title"), Component.translatable(
                                key + ".description"),
                        AdvancementType.TASK, true, true, false)
                .addCriterion(criterionName, criterion)
                .save(this.output, "minecraft:" + id);
    }

    @Override
    public void generate() {
        override("adventure/sleep_in_bed", "essenceofminecraft:campfire_set_spawn", Items.BED.pick(DyeColor.RED),
                "slept_in_bed", PlayerTrigger.TriggerInstance.sleptInBed());
        override("end/find_end_city", "minecraft:end/root", Items.PURPUR_BLOCK,
                "in_city", insideStructure(BuiltinStructures.END_CITY));
        override("nether/obtain_crying_obsidian", "essenceofminecraft:activate_blast_furnace", Items.CRYING_OBSIDIAN,
                "crying_obsidian", InventoryChangeTrigger.TriggerInstance.hasItems(Items.CRYING_OBSIDIAN));
        override("story/enchant_item", "essenceofminecraft:get_mystic_essence", Items.ENCHANTED_BOOK,
                "enchanted_item", EnchantedItemTrigger.TriggerInstance.enchantedItem());
        override("story/enter_the_nether", "minecraft:nether/obtain_crying_obsidian", Items.FLINT_AND_STEEL,
                "entered_nether", ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(Level.NETHER));
        override("story/follow_ender_eye", "essenceofminecraft:superheat_blast_furnace", Items.ENDER_EYE,
                "in_stronghold", insideStructure(BuiltinStructures.STRONGHOLD));
    }
}
