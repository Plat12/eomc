package net.plat12.essenceofminecraft.data.gen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityTypeIds;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.entity.ModEntities;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(EntityTypeTags.UNDEAD).add(ModEntities.RAISER.get().builtInRegistryHolder().key());

        tag(EntityTypeTags.ARROWS).add(ModEntities.FLETCHED_ARROW.get().builtInRegistryHolder().key());

        tag(EntityTypeTags.IMPACT_PROJECTILES).add(ModEntities.ZAPPED_SPIKE.get().builtInRegistryHolder().key(), ModEntities.BOUNCING_BALL.get().builtInRegistryHolder().key(),
                ModEntities.SULFUR_BALL.get().builtInRegistryHolder().key());

        tag(ModTags.Entities.CANNOT_BE_REVIVED).add(EntityTypeIds.WARDEN, EntityTypeIds.CREEPER, ModEntities.RAISER.get().builtInRegistryHolder().key(), EntityTypeIds.PLAYER,
                EntityTypeIds.ARMOR_STAND, EntityTypeIds.MANNEQUIN, EntityTypeIds.WITHER, EntityTypeIds.ENDER_DRAGON, EntityTypeIds.CREAKING);

        tag(ModTags.Entities.IGNORES_CAMPFIRES).addTag(Tags.EntityTypes.BOSSES)
                .add(EntityTypeIds.WARDEN, EntityTypeIds.RAVAGER, EntityTypeIds.ELDER_GUARDIAN);

        tag(ModTags.Entities.NEEDS_GRASS_TO_GROW).add(EntityTypeIds.COW, EntityTypeIds.SHEEP, EntityTypeIds.PIG, EntityTypeIds.HORSE,
                EntityTypeIds.DONKEY, EntityTypeIds.MULE, EntityTypeIds.LLAMA, EntityTypeIds.TRADER_LLAMA,
                EntityTypeIds.RABBIT, EntityTypeIds.MOOSHROOM);

        tag(ModTags.Entities.CAN_FLANK).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER);

        tag(ModTags.Entities.CAN_AMBUSH).add(EntityTypeIds.CREEPER, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER);

        tag(ModTags.Entities.CAN_KEEP_DISTANCE).add(EntityTypeIds.WITCH);

        tag(ModTags.Entities.CAN_LEAD_SHOTS);

        tag(ModTags.Entities.CAN_DODGE).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER,
                EntityTypeIds.SKELETON, EntityTypeIds.STRAY, EntityTypeIds.BOGGED, EntityTypeIds.PARCHED, EntityTypeIds.PILLAGER,
                EntityTypeIds.WITCH, EntityTypeIds.CREEPER);

        tag(ModTags.Entities.CAN_TRACK).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER,
                EntityTypeIds.SKELETON, EntityTypeIds.STRAY, EntityTypeIds.BOGGED, EntityTypeIds.PARCHED, EntityTypeIds.PILLAGER,
                EntityTypeIds.WITCH, EntityTypeIds.CREEPER);

        tag(ModTags.Entities.CAN_RETREAT).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER,
                EntityTypeIds.SKELETON, EntityTypeIds.STRAY, EntityTypeIds.BOGGED, EntityTypeIds.PARCHED, EntityTypeIds.PILLAGER,
                EntityTypeIds.WITCH);

        tag(ModTags.Entities.CAN_TAKE_SHELTER).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.CREEPER);

        tag(ModTags.Entities.CAN_SHIELD_SENSE).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER);

        tag(ModTags.Entities.CAN_CUT_OFF).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER);

        tag(ModTags.Entities.CAN_HIT_AND_RUN).add(EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER);

        tag(ModTags.Entities.CAN_OPPORTUNIST).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER);

        tag(ModTags.Entities.CAN_CLEAR_SHOT);

        tag(ModTags.Entities.CAN_HAZARD_SENSE).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER);

        tag(ModTags.Entities.CAN_PATIENT_SHOT);

        tag(ModTags.Entities.CAN_SPREAD_OUT).add(EntityTypeIds.ZOMBIE, EntityTypeIds.HUSK, EntityTypeIds.DROWNED, EntityTypeIds.ZOMBIE_VILLAGER,
                EntityTypeIds.WITHER_SKELETON, EntityTypeIds.VINDICATOR, EntityTypeIds.PIGLIN, EntityTypeIds.SPIDER, EntityTypeIds.CAVE_SPIDER,
                EntityTypeIds.CREEPER);
    }
}
