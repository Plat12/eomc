package net.plat12.essenceofminecraft.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.entity.entities.EndLightningBoltEntity;
import net.plat12.essenceofminecraft.entity.entities.projectile.BouncingBallProjectile;
import net.plat12.essenceofminecraft.entity.entities.projectile.FletchedArrowProjectile;
import net.plat12.essenceofminecraft.entity.entities.projectile.GrapplingHookProjectile;
import net.plat12.essenceofminecraft.entity.entities.projectile.ZappedSpikeProjectile;
import net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity;


public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, EssenceOfMinecraft.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<BouncingBallProjectile>> BOUNCING_BALL =
            register("bouncing_ball",
                    EntityType.Builder.of(
                                    BouncingBallProjectile::new,
                                    MobCategory.MISC)
                            .sized(0.5f, 0.5f));

    public static final DeferredHolder<EntityType<?>, EntityType<BouncingBallProjectile>> SULFUR_BALL =
            register("sulfur_ball",
                    EntityType.Builder.of(
                                    BouncingBallProjectile::new,
                                    MobCategory.MISC)
                            .sized(0.5f, 0.5f));

    public static final DeferredHolder<EntityType<?>, EntityType<ZappedSpikeProjectile>> ZAPPED_SPIKE =
            register("zapped_spike",
                    EntityType.Builder.of(ZappedSpikeProjectile::new, MobCategory.MISC)
                            .noLootTable().sized(0.5F, 0.5F).eyeHeight(0.13F)
                            .clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<GrapplingHookProjectile>> GRAPPLING_HOOK =
            register("grappling_hook",
                    EntityType.Builder.of(GrapplingHookProjectile::new, MobCategory.MISC)
                            .noLootTable().sized(0.5F, 0.5F).eyeHeight(0.13F)
                            .clientTrackingRange(4).updateInterval(20));

    public static final DeferredHolder<EntityType<?>, EntityType<FletchedArrowProjectile>> FLETCHED_ARROW =
            register("fletched_arrow",
                    EntityType.Builder.<FletchedArrowProjectile>of(FletchedArrowProjectile::new, MobCategory.MISC)
                            .noLootTable().sized(0.5F, 0.5F).eyeHeight(0.13F)
                            .clientTrackingRange(4).updateInterval(20));
    public static final DeferredHolder<EntityType<?>, EntityType<RaiserEntity>> RAISER =
            register("raiser",
                    EntityType.Builder.of(RaiserEntity::new, MobCategory.MONSTER)
                            .sized(0.5f, 2.1f).eyeHeight(1.7f));


    public static final DeferredHolder<EntityType<?>, EntityType<EndLightningBoltEntity>> END_LIGHTNING_BOLT =
            register("end_lightning_bolt",
                    EntityType.Builder.of(EndLightningBoltEntity::new, MobCategory.MISC)
                            .noLootTable().noSave().sized(0.0F, 0.0F)
                            .clientTrackingRange(16).updateInterval(Integer.MAX_VALUE)
            );

    public static ResourceKey<EntityType<?>> resourceKey(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, EssenceOfMinecraft.modIdentifier(name));
    }

    public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.Builder<T> builder) {
        return ENTITY_TYPES.register(name, () -> builder.build(resourceKey(name)));
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
