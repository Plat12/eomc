package net.plat12.essenceofminecraft.registry.arrow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.entity.entities.projectile.FletchedArrowProjectile;
import net.plat12.essenceofminecraft.entity.entities.projectile.ZappedSpikeProjectile;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR;
import static net.minecraft.world.level.block.Block.popResource;
import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getHomingTarget;
import static net.plat12.essenceofminecraft.util.ModUtils.getNamespaceLessItemName;

public class ArrowPartRegistry {

    public static final ResourceKey<Registry<ArrowPart>> ARROW_PART_REGISTRY_KEY = ResourceKey.createRegistryKey(EssenceOfMinecraft.modIdentifier("arrow_parts"));
    public static final Registry<ArrowPart> ARROW_PART_REGISTRY = new RegistryBuilder<>(ARROW_PART_REGISTRY_KEY)
            .defaultKey(EssenceOfMinecraft.modIdentifier("flint")).sync(true)
            .create();
    public static final DeferredRegister<ArrowPart> ARROW_PARTS = DeferredRegister.create(ARROW_PART_REGISTRY_KEY, EssenceOfMinecraft.MOD_ID);

    static {
        register(Items.FLINT, Part.HEAD);
        register(Items.STICK, Part.SHAFT);
        register(Items.FEATHER, Part.FIN);

        register(Items.GLOWSTONE_DUST, Part.HEAD,
                Effect.potionEffectOnHit(MobEffects.GLOWING, 0, 200)
                        .withDamage(0.65));

        register(Items.SHULKER_SHELL, Part.HEAD,
                Effect.potionEffectOnHit(MobEffects.LEVITATION, 0, 120));

        register(Items.PHANTOM_MEMBRANE, Part.FIN, Effect.onInit(ctx -> ctx.arrow().setNoGravity(true))
                .andThen(Effect.always(ctx -> {
                    FletchedArrowProjectile arrow = ctx.arrow();
                    arrow.setNoGravity(arrow.tickCount < 200);
                })), ParticleTypes.MYCELIUM);

        register(Items.BREEZE_ROD, Part.SHAFT, Effect.onHitAny(ctx -> {
            Vec3 position = ctx.location();
            ctx.level()
                    .explode(
                            ctx.owner(),
                            null,
                            EXPLOSION_DAMAGE_CALCULATOR,
                            position.x,
                            position.y,
                            position.z,
                            1.2F,
                            false,
                            Level.ExplosionInteraction.TRIGGER,
                            ParticleTypes.GUST_EMITTER_SMALL,
                            ParticleTypes.GUST_EMITTER_LARGE,
                            WeightedList.of(),
                            SoundEvents.WIND_CHARGE_BURST
                    );
        }), ParticleTypes.SMALL_GUST);

        register(Items.PRISMARINE_SHARD, Part.HEAD,
                Effect.onInit(ctx -> ctx.arrow().setWaterInertia(0.99f)));

        register(Items.ENDER_PEARL, Part.HEAD, Effect.onHitEntity(ctx -> {
            if (ctx.owner() instanceof Entity owner && owner.isAlive()
                    && ctx.result.getEntity() instanceof LivingEntity hit && hit.level() == owner.level()) {
                hit.stopRiding();
                owner.stopRiding();
                Vec3 hitEntityPos = hit.position();
                Vec3 ownerPos = owner.position();
                hit.teleportTo(ownerPos.x, ownerPos.y, ownerPos.z);
                owner.teleportTo(hitEntityPos.x, hitEntityPos.y, hitEntityPos.z);
            }
        }), ParticleTypes.PORTAL);

        register(Items.IRON_INGOT, Tags.Items.INGOTS_IRON, Part.HEAD,
                Effect.onInit(ctx -> ctx.arrow.setCritArrow(true)));

        register(Items.LIGHTNING_ROD.weathering().unaffected(),
                List.of(Items.LIGHTNING_ROD.weathering().exposed(), Items.LIGHTNING_ROD.weathering().weathered(),
                        Items.LIGHTNING_ROD.weathering().oxidized(), Items.LIGHTNING_ROD.waxed().unaffected(), Items.LIGHTNING_ROD.waxed().exposed(),
                        Items.LIGHTNING_ROD.waxed().weathered(), Items.LIGHTNING_ROD.waxed().oxidized()),
                Part.SHAFT,
                Effect.onHitAny(ctx -> {
                    Level level = ctx.level();
                    if (level.getRandom().nextDouble() > 0.25) return;
                    Vec3 hitLocation = ctx.location();
                    if (level.isThundering()
                            && (level.isRainingAt(BlockPos.containing(hitLocation))
                            || level.isRainingAt(ctx.arrow().blockPosition()))) {
                        LightningBolt lightningbolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
                        if (lightningbolt != null) {
                            lightningbolt.snapTo(hitLocation);
                            level.addFreshEntity(lightningbolt);
                        }
                    }
                }));

        register(Items.BLAZE_ROD, Part.SHAFT,
                Effect.whileMoving(ctx -> {
                    FletchedArrowProjectile arrow = ctx.arrow();
                    if (arrow.tickCount % 5 == 0 && arrow.tickCount < 100) {
                        Level level = arrow.level();
                        LivingEntity target = getHomingTarget(level.getEntitiesOfClass(LivingEntity.class,
                                arrow.getBoundingBox().inflate(16)), arrow);

                        if (target != null) {
                            double deltaX = target.getX() - arrow.getX();
                            double deltaY = target.getY(0.5) - arrow.getY();
                            double deltaZ = target.getZ() - arrow.getZ();

                            Vec3 direction = new Vec3(deltaX, deltaY, deltaZ).normalize();

                            SmallFireball fireball = new SmallFireball(level,
                                    arrow.getOwner() instanceof LivingEntity owner ? owner : null,
                                    direction.scale(0.8 + arrow.getRandom().nextDouble() * 0.4));
                            Vec3 spawnOffset = direction.scale(0.5);
                            fireball.setPos(arrow.getX() + spawnOffset.x,
                                    arrow.getY() + spawnOffset.y,
                                    arrow.getZ() + spawnOffset.z);

                            level.addFreshEntity(fireball);
                        }
                    }
                }), ParticleTypes.SMALL_FLAME);

        register(Items.IRON_BARS, Part.SHAFT, Effect.NOOP.withGravity(1.25f).withDamage(1.65f));

        register(Items.FISHING_ROD, Part.SHAFT,
                Effect.whileMoving(ctx -> {
                            FletchedArrowProjectile arrow = ctx.arrow;
                            if (!arrow.isInWater() || arrow.tickCount > 200 || arrow.tickCount % 10 != 0
                                    || arrow.getRandom().nextDouble() > 0.25) return;
                            Entity owner = arrow.getOwner();
                            float luck = owner instanceof LivingEntity entity ? (float) entity.getAttributeValue(Attributes.LUCK) : 0.0f;
                            Level level = arrow.level();
                            Vec3 pos = arrow.position();
                            ItemStack fished = getRandomFishingLoot(level, pos, owner, new ItemStack(Items.FISHING_ROD), luck);
                            if (fished.isEmpty()) return;
                            popResource(level, BlockPos.containing(pos), fished);
                            SoundHelper.sound(ModSounds.ARROW_FISH).boundTo(arrow)
                                    .withSource(SoundSource.PLAYERS).withVolume(3.0f).withPitch(1.2f).play(level);
                        })
                        .andThen(Effect.always(ctx -> {
                            FletchedArrowProjectile arrow = ctx.arrow();
                            if (arrow.tickCount > 200) {
                                arrow.setPart(Part.SHAFT, Items.STICK);
                            }
                        }))
                        .andThen(Effect.onHitAny(ctx -> ctx.arrow().setPart(Part.SHAFT, Items.STICK))));


        register(Items.LEATHER, Part.FIN, Effect.onInit(ctx -> {
            FletchedArrowProjectile arrow = ctx.arrow;
            Vec3 movement = arrow.getDeltaMovement();
            Vec3 direction = arrow.getOwner() instanceof Entity owner ? owner.getLookAngle() : movement;
            arrow.setDeltaMovement(direction.normalize().scale(movement.length() / 1.5));
            arrow.needsSync = true;
        }).withDamage(1.5f));

        register(Items.PAPER, Part.FIN, Effect.onInit(ctx -> {
            FletchedArrowProjectile arrow = ctx.arrow;
            arrow.setDeltaMovement(arrow.getDeltaMovement().scale(1.5));
            RandomSource random = arrow.getRandom();
            Vec3 currentVelocity = arrow.getDeltaMovement();
            double deviationAmount = 0.15 + random.nextDouble() * 0.15;

            double offsetX = (random.nextDouble() - 0.5) * deviationAmount;
            double offsetY = (random.nextDouble() - 0.5) * deviationAmount;
            double offsetZ = (random.nextDouble() - 0.5) * deviationAmount;

            Vec3 deviation = new Vec3(offsetX, offsetY, offsetZ);
            arrow.setDeltaMovement(currentVelocity.add(deviation));
            arrow.needsSync = true;
        }).withDamage(0.7));

        register(Items.SLIME_BALL, Part.HEAD,
                Effect.onInit(ctx -> ctx.arrow().setBounces(3))
                        .withDamage(0.8), ParticleTypes.ITEM_SLIME);

        register(Items.QUARTZ, Tags.Items.GEMS_QUARTZ, Part.HEAD,
                Effect.onDamage(ctx -> ctx.event().addReductionModifier(DamageContainer.Reduction.ARMOR,
                                (_, reduction) -> (float) (reduction * 0.5)))
                        .withDamage(0.85));

        register(Items.END_ROD, Part.SHAFT,
                Effect.onInit(ctx -> ctx.arrow().setPassesThroughBlocks(true))
                        .andThen(Effect.always(ctx -> {
                            FletchedArrowProjectile arrow = ctx.arrow();
                            if (!arrow.level().isClientSide()
                                    && arrow.tickCount >= 200) {
                                arrow.discard();
                            }
                        }))
                        .withDamage(0.6), ParticleTypes.END_ROD);

        register(Items.CACTUS, Part.SHAFT, Effect.whileInGround(ctx -> {
            if (!(ctx.level() instanceof ServerLevel level)) return;
            Entity owner = ctx.owner();
            level.getEntitiesOfClass(LivingEntity.class, ctx.arrow().getBoundingBox(), entity -> entity != owner)
                    .forEach(entity -> entity.hurtServer(level, level.damageSources().cactus(), 1.0F));
        }).withDamage(0.9));

        register(Items.WOOL.pick(DyeColor.WHITE), ItemTags.WOOL, Part.FIN,
                Effect.onInit(ctx -> ctx.arrow().setSilent(true))
                        .withSpeed(0.9));

        register(Items.ARMADILLO_SCUTE, Part.FIN, Effect.onBreak(ctx -> {
            FletchedArrowProjectile arrow = ctx.arrow();
            if (ctx.level() instanceof ServerLevel level && arrow.pickup == AbstractArrow.Pickup.ALLOWED) {
                ItemStack dropped = arrow.getPickupItemStackOrigin().copy();
                dropped.remove(DataComponents.POTION_CONTENTS);
                dropped.remove(DataComponents.POTION_DURATION_SCALE);
                arrow.spawnAtLocation(level, dropped);
            }
        }).withDamage(0.9));

        register(Items.TURTLE_SCUTE, Part.FIN, Effect.onDamage(ctx -> {
            double progress = ctx.arrow().getDistanceTravelled() / 48;
            double multiplier = Mth.clampedLerp(progress, 0.6, 1.75);
            ctx.event().setAmount((float) (ctx.event().getAmount() * multiplier));
        }));

        register(Items.LILY_PAD, Part.FIN,
                Effect.onInit(ctx -> ctx.arrow().setWaterSkips(5))
                        .withSpeed(0.9));
    }


    private static void register(Item item, Part part, Effect effect) {
        ARROW_PARTS.register(getNamespaceLessItemName(item), () -> ArrowPart.of(item, part, effect));
    }

    private static void register(Item item, Part part) {
        register(item, part, Effect.NOOP);
    }

    private static void register(Item item, Part part, Effect effect, ParticleOptions trailParticle) {
        register(item, part, effect.withParticle(trailParticle));
    }


    private static void register(Item visualItem, List<Item> items, Part part, Effect effect) {
        ARROW_PARTS.register(getNamespaceLessItemName(visualItem), () -> ArrowPart.of(visualItem, Stream.concat(Stream.of(visualItem), items.stream()).toList(), part, effect));
    }

    private static void register(Item visualItem, List<Item> items, Part part) {
        register(visualItem, items, part, Effect.NOOP);
    }

    private static void register(Item visualItem, List<Item> items, Part part, Effect effect, ParticleOptions trailParticle) {
        register(visualItem, items, part, effect.withParticle(trailParticle));
    }

    private static void register(Item visualItem, TagKey<Item> tag, Part part, Effect effect) {
        ARROW_PARTS.register(getNamespaceLessItemName(visualItem), () -> ArrowPart.of(visualItem, tag, part, effect));
    }

    private static void register(Item visualItem, TagKey<Item> tag, Part part) {
        register(visualItem, tag, part, Effect.NOOP);
    }

    public static Holder<ArrowPart> findArrowPartForItem(Item item, Part partType) {
        return holderStream()
                .filter(h -> {
                    ArrowPart part = h.value();
                    return part.matches(item) && part.partType() == partType;
                }).findFirst().orElse(getDefaultPartHolder(partType));
    }

    private static @NotNull Stream<Holder<ArrowPart>> holderStream() {
        return StreamSupport.stream(ARROW_PART_REGISTRY.asHolderIdMap().spliterator(), true);
    }


    private static Holder<ArrowPart> getDefaultPartHolder(Part partType) {
        Item defaultItem = switch (partType) {
            case FIN -> Items.FEATHER;
            case SHAFT -> Items.STICK;
            case HEAD -> Items.FLINT;
        };

        return holderStream()
                .filter(h -> {
                    ArrowPart part = h.value();
                    return part.matches(defaultItem) && part.partType() == partType;
                }).findFirst().orElseThrow();
    }


    public static Optional<ArrowPart> getArrowPart(Item item) {
        return ARROW_PART_REGISTRY.stream()
                .filter(part -> part.matches(item))
                .findFirst();
    }


    public static boolean is(Item item, Part part) {
        return getArrowPart(item).map(ap -> ap.partType() == part).orElse(false);
    }

    public static boolean isHead(ItemStack stack) {
        return is(stack.getItem(), Part.HEAD);
    }

    public static boolean isShaft(ItemStack stack) {
        return is(stack.getItem(), Part.SHAFT);
    }

    public static boolean isFin(ItemStack stack) {
        return is(stack.getItem(), Part.FIN);
    }


    public static ItemStack randomArrow(int count, RandomSource random) {
        ArrowParts parts = randomArrowParts(random);
        ItemStack result = new ItemStack(ModItems.FLETCHED_ARROW.get(), count);
        result.set(ModDataComponents.ARROW_PARTS, parts);
        return result;
    }

    public static @NonNull ArrowParts randomArrowParts(RandomSource random) {
        List<ArrowPart> fins = new ArrayList<>();
        List<ArrowPart> shafts = new ArrayList<>();
        List<ArrowPart> heads = new ArrayList<>();

        for (var entry : ARROW_PARTS.getEntries()) {
            ArrowPart part = entry.get();
            switch (part.partType()) {
                case FIN -> fins.add(part);
                case SHAFT -> shafts.add(part);
                case HEAD -> heads.add(part);
            }
        }

        Item fin = fins.isEmpty() ? Items.FEATHER : fins.get(random.nextInt(fins.size())).getVisualItem();
        Item shaft = shafts.isEmpty() ? Items.STICK : shafts.get(random.nextInt(shafts.size())).getVisualItem();
        Item head = heads.isEmpty() ? Items.FLINT : heads.get(random.nextInt(heads.size())).getVisualItem();

        ArrowParts parts = ArrowParts.of(fin, shaft, head);
        return parts.equals(ArrowParts.getDefault()) ? randomArrowParts(random) : parts;
    }


    public static ItemStack getRandomFishingLoot(Level level, Vec3 position, @Nullable Entity fisher, ItemStack fishingRod, float luck) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return ItemStack.EMPTY;
        }

        LootParams lootparams = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, position)
                .withParameter(LootContextParams.TOOL, fishingRod)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, fisher)
                .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, fisher)
                .withLuck(luck)
                .create(LootContextParamSets.FISHING);

        LootTable loottable = serverLevel.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
        List<ItemStack> list = loottable.getRandomItems(lootparams);

        return list.isEmpty() ? ItemStack.EMPTY : list.getFirst();
    }

    public enum Part implements AutoStringRepresentable {
        FIN,
        SHAFT,
        HEAD
    }


    @FunctionalInterface
    public interface Effect extends Consumer<EffectContext> {
        Effect NOOP = ctx -> {
        };

        static Effect potionEffectOnHit(Holder<MobEffect> effect, int amplifier, int duration) {
            return onHitEntity(ctx -> {
                if (ctx.result.getEntity() instanceof LivingEntity entity) {
                    entity.addEffect(new MobEffectInstance(effect, duration, amplifier), ctx.owner());
                }
            });
        }

        static void trailParticles(FletchedArrowProjectile arrow, ParticleOptions particle) {
            ZappedSpikeProjectile.trailParticles(arrow, arrow.level(), particle);
        }

        static Effect always(Consumer<ContinuousContext> effect) {
            return ctx -> {
                if (ctx instanceof ContinuousContext context) {
                    effect.accept(context);
                }
            };
        }

        static Effect whileMoving(Consumer<MovingContext> effect) {
            return ctx -> {
                if (ctx instanceof MovingContext context) {
                    effect.accept(context);
                }
            };
        }

        static Effect whileInGround(Consumer<InGroundContext> effect) {
            return ctx -> {
                if (ctx instanceof InGroundContext context) {
                    effect.accept(context);
                }
            };
        }

        static Effect onHitAny(Consumer<HitContext<?>> effect) {
            return ctx -> {
                if (ctx instanceof HitContext<?> context) {
                    effect.accept(context);
                }
            };
        }

        static Effect onHitEntity(Consumer<HitEntityContext> effect) {
            return ctx -> {
                if (ctx instanceof HitEntityContext context) {
                    effect.accept(context);
                }
            };
        }

        static Effect onHitBlock(Consumer<HitBlockContext> effect) {
            return ctx -> {
                if (ctx instanceof HitBlockContext context) {
                    effect.accept(context);
                }
            };
        }

        static Effect onInit(Consumer<InitializationContext> effect) {
            return ctx -> {
                if (ctx instanceof InitializationContext context) {
                    effect.accept(context);
                }
            };
        }

        static Effect onDamage(Consumer<DamageContext> effect) {
            return ctx -> {
                if (ctx instanceof DamageContext context) {
                    effect.accept(context);
                }
            };
        }

        static Effect onBreak(Consumer<BreakContext> effect) {
            return ctx -> {
                if (ctx instanceof BreakContext context) {
                    effect.accept(context);
                }
            };
        }

        default Effect withDamage(double damage) {
            return this.andThen(onInit(ctx -> {
                FletchedArrowProjectile arrow = ctx.arrow;
                arrow.setBaseDamage(arrow.getBaseDamage() * damage);
            }));
        }

        default Effect withSpeed(double speed) {
            return this.andThen(onInit(ctx -> {
                FletchedArrowProjectile arrow = ctx.arrow;
                arrow.setDeltaMovement(arrow.getDeltaMovement().scale(speed));
                arrow.needsSync = true;
            }));
        }

        default Effect withGravity(float gravity) {
            return this.andThen(onInit(ctx -> {
                FletchedArrowProjectile arrow = ctx.arrow;
                arrow.setGravity((float) (arrow.getDefaultGravity() * gravity));
            }));
        }

        default Effect noDamage() {
            return withDamage(0.0D);
        }

        default Effect andThen(Effect after) {
            return ctx -> {
                this.accept(ctx);
                after.accept(ctx);
            };
        }

        default Effect withParticle(ParticleOptions particle) {
            return this.andThen(whileMoving(ctx -> trailParticles(ctx.arrow, particle)));
        }
    }

    public sealed interface EffectContext permits
            ContinuousContext, InitializationContext, HitContext, DamageContext, BreakContext {

        FletchedArrowProjectile arrow();

        default @Nullable Entity owner() {
            return arrow().getOwner();
        }

        default Level level() {
            return arrow().level();
        }

        default Vec3 movement() {
            return arrow().getDeltaMovement();
        }

        default Vec3 position() {
            return arrow().position();
        }

        default BlockPos blockPos() {
            return arrow().blockPosition();
        }
    }

    public sealed interface HitContext<T extends HitResult> extends EffectContext permits HitEntityContext, HitBlockContext {
        T result();

        default Vec3 location() {
            return result().getLocation();
        }
    }

    public sealed interface ContinuousContext extends EffectContext permits MovingContext, InGroundContext {

    }

    public record MovingContext(FletchedArrowProjectile arrow) implements ContinuousContext {

    }

    public record InGroundContext(FletchedArrowProjectile arrow) implements ContinuousContext {
    }


    public record InitializationContext(FletchedArrowProjectile arrow) implements EffectContext {
    }

    public record DamageContext(FletchedArrowProjectile arrow,
                                LivingIncomingDamageEvent event) implements EffectContext {
    }

    public record BreakContext(FletchedArrowProjectile arrow) implements EffectContext {
    }

    public record HitEntityContext(FletchedArrowProjectile arrow,
                                   EntityHitResult result) implements HitContext<EntityHitResult> {
    }

    public record HitBlockContext(FletchedArrowProjectile arrow,
                                  BlockHitResult result) implements HitContext<BlockHitResult> {
    }
}