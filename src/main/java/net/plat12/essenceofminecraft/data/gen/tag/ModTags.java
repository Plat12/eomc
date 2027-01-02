package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

public class ModTags {

    public static class Blocks {


        public static final TagKey<Block> FLAGSTONES = create("flagstones");
        public static final TagKey<Block> SALTY_BLOCKS = create("salty_blocks");
        public static final TagKey<Block> SALT_MELTABLES = create("salt_meltables");
        public static final TagKey<Block> GRATES = create("grates");
        public static final TagKey<Block> PARTIALLY_ALLOWED_BLAST_FURNACE_WALL_BLOCKS = create("partially_allowed_blast_furnace_wall_blocks");
        public static final TagKey<Block> AFFECTED_BY_CROP_GROWTH_MULTIPLIER = create("affected_by_crop_growth_multiplier");
        public static final TagKey<Block> SOUL_SAND_VALLEY_ORE_REPLACEABLES = create("soul_sand_valley_ore_replaceables");


        private static TagKey<Block> create(String name) {
            return BlockTags.create(EssenceOfMinecraft.modIdentifier(name));
        }
    }

    public static class Items {


        public static final TagKey<Item> ANCIENT_FRAGMENTS = create("ancient_fragments");
        public static final TagKey<Item> ENCHANTABLE_ARROW = create("enchantable_arrow");
        public static final TagKey<Item> ENCHANTABLE_TOOLS_AND_WEAPONS = create("enchantable_tools_and_weapons");
        public static final TagKey<Item> ENCHANTABLE_GRAPPLING = create("enchantable_grappling");
        public static final TagKey<Item> SALTABLE_FOODS = create("saltable_foods");
        public static final TagKey<Item> HAY_GOLEM_PLANTABLE = create("hay_golem_plantable");
        public static final TagKey<Item> HAY_GOLEM_COLLECTABLE = create("hay_golem_collectable");


        private static TagKey<Item> create(String name) {
            return ItemTags.create(EssenceOfMinecraft.modIdentifier(name));
        }

    }

    public static class DamageTypes {

        public static final TagKey<DamageType> IS_MAGIC = create("is_magic");


        private static TagKey<DamageType> create(String name) {
            return TagKey.create(Registries.DAMAGE_TYPE, EssenceOfMinecraft.modIdentifier(name));
        }

    }

    public static class Entities {
        public static final TagKey<EntityType<?>> SALT_REPELLED = create("salt_repelled");

        public static final TagKey<EntityType<?>> NEEDS_GRASS_TO_GROW = create("needs_grass_to_grow");

        public static final TagKey<EntityType<?>> CANNOT_BE_REVIVED = create("cannot_be_revived");

        public static final TagKey<EntityType<?>> IGNORES_CAMPFIRES = create("ignores_campfires");

        public static final TagKey<EntityType<?>> CAN_FLANK = create("can_flank");
        public static final TagKey<EntityType<?>> CAN_AMBUSH = create("can_ambush");
        public static final TagKey<EntityType<?>> CAN_DODGE = create("can_dodge");
        public static final TagKey<EntityType<?>> CAN_KEEP_DISTANCE = create("can_keep_distance");
        public static final TagKey<EntityType<?>> CAN_LEAD_SHOTS = create("can_lead_shots");
        public static final TagKey<EntityType<?>> CAN_TRACK = create("can_track");
        public static final TagKey<EntityType<?>> CAN_RETREAT = create("can_retreat");
        public static final TagKey<EntityType<?>> CAN_TAKE_SHELTER = create("can_take_shelter");
        public static final TagKey<EntityType<?>> CAN_SHIELD_SENSE = create("can_shield_sense");
        public static final TagKey<EntityType<?>> CAN_CUT_OFF = create("can_cut_off");
        public static final TagKey<EntityType<?>> CAN_HIT_AND_RUN = create("can_hit_and_run");
        public static final TagKey<EntityType<?>> CAN_OPPORTUNIST = create("can_opportunist");
        public static final TagKey<EntityType<?>> CAN_CLEAR_SHOT = create("can_clear_shot");
        public static final TagKey<EntityType<?>> CAN_HAZARD_SENSE = create("can_hazard_sense");
        public static final TagKey<EntityType<?>> CAN_PATIENT_SHOT = create("can_patient_shot");
        public static final TagKey<EntityType<?>> CAN_SPREAD_OUT = create("can_spread_out");


        private static TagKey<EntityType<?>> create(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, EssenceOfMinecraft.modIdentifier(name));
        }
    }

    public static class Enchantments {
        public static final TagKey<Enchantment> TRADABLE_NON_TREASURE = create("tradable_non_treasure");
        public static final TagKey<Enchantment> TRADABLE_TREASURE = create("tradable_treasure");
        public static final TagKey<Enchantment> UNPERFECTABLE = create("unperfectable");
        public static final TagKey<Enchantment> UNOBTAINABLE = create("unobtainable");



        private static TagKey<Enchantment> create(String name) {
            return TagKey.create(Registries.ENCHANTMENT, EssenceOfMinecraft.modIdentifier(name));
        }
    }


    public static class VillagerTypes {
        public static final TagKey<VillagerType> TRADES_POWERFUL_ENCHANTMENTS = create("trades_powerful_enchantments");


        private static TagKey<VillagerType> create(String name) {
            return TagKey.create(Registries.VILLAGER_TYPE, EssenceOfMinecraft.modIdentifier(name));
        }
    }

    public static class MobEffects {
        public static final TagKey<MobEffect> UNAFFECTED_BY_AMPLIFIER = create("unaffected_by_amplifier");


        private static TagKey<MobEffect> create(String name) {
            return TagKey.create(Registries.MOB_EFFECT, EssenceOfMinecraft.modIdentifier(name));
        }
    }
}
