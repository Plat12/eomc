package net.plat12.essenceofminecraft.event;

import net.minecraft.core.*;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.spider.CaveSpider;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.InstrumentComponent;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.*;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.NoteBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.ModPoiTypes;
import net.plat12.essenceofminecraft.block.blocks.VoidGlassOreBlock;
import net.plat12.essenceofminecraft.block.blocks.functional.EndRescuerBlock;
import net.plat12.essenceofminecraft.block.entity.entities.CustomEnchantingTableBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entities.RecordingJukeboxBlockEntity;
import net.plat12.essenceofminecraft.crafting.recipe.UniversalPotionRecipe;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.data.attachment.attachments.Owner;
import net.plat12.essenceofminecraft.data.attachment.attachments.PersistedItems;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.ArmorStandState;
import net.plat12.essenceofminecraft.data.component.components.InnateEnchantment;
import net.plat12.essenceofminecraft.data.component.components.MultiLodestoneTracker;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.effect.effects.*;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.enchantment.ModEnchantments;
import net.plat12.essenceofminecraft.enchantment.component.ModEnchantmentEffectComponents;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.entity.entities.projectile.FletchedArrowProjectile;
import net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.Death;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathChangeType;
import net.plat12.essenceofminecraft.entity.entities.raiser.util.DeathQueue;
import net.plat12.essenceofminecraft.entity.smart.SmartAi;
import net.plat12.essenceofminecraft.entity.smart.goal.ranged.LeadShots;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.ModRarities;
import net.plat12.essenceofminecraft.item.ModRarities.RarityContainer;
import net.plat12.essenceofminecraft.item.items.WineBottleItem;
import net.plat12.essenceofminecraft.item.items.tools.ClimbingPickItem;
import net.plat12.essenceofminecraft.item.items.tools.LichSkullItem;
import net.plat12.essenceofminecraft.mixin.entity.ArmorStandAccessor;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPartRegistry;
import net.plat12.essenceofminecraft.registry.arrow.ArrowParts;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.misc.ArmorStandPoses;
import net.plat12.essenceofminecraft.util.misc.CreativeMenuLayout;
import net.plat12.essenceofminecraft.util.misc.FireflySwarmManager;
import net.plat12.essenceofminecraft.util.misc.NaturalSize;
import net.plat12.essenceofminecraft.util.payload.SyncedStorage;
import net.plat12.essenceofminecraft.util.payload.servertoclient.EnchantmentDiscoveryPacket;
import net.plat12.essenceofminecraft.util.payload.servertoclient.SeedPacket;
import net.plat12.essenceofminecraft.util.payload.servertoclient.TimeSinceDeathPacket;
import net.plat12.essenceofminecraft.util.savedata.*;
import net.plat12.essenceofminecraft.worldgen.ModConfiguredFeatures;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static net.minecraft.world.level.block.Block.popResource;
import static net.plat12.essenceofminecraft.EssenceOfMinecraft.LOGGER;
import static net.plat12.essenceofminecraft.effect.effects.ZappedEffect.isZapped;
import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.*;
import static net.plat12.essenceofminecraft.entity.entities.raiser.RaiserEntity.isDeathCandidate;
import static net.plat12.essenceofminecraft.util.DynamicVegetationUtils.hasTreeOrSaplingNearby;
import static net.plat12.essenceofminecraft.util.HauntingUtils.*;
import static net.plat12.essenceofminecraft.util.ModUtils.*;


@EventBusSubscriber
public class ModEvents {

    private static final PriorityQueue<ScheduledAction> SCHEDULE = new PriorityQueue<>(
            Comparator.comparingLong(ScheduledAction::tick)
    );

    private static final List<Item> EXTRA_ENCHANTABLES = List.of(
            Items.SHIELD, Items.SHEARS
    );
    private static final List<Item> ADD_LOOTING = List.of(
            Items.GOLDEN_SWORD, Items.GOLDEN_SPEAR
    );
    private static final List<Item> ADD_FORTUNE = List.of(
            Items.GOLDEN_PICKAXE, Items.GOLDEN_SHOVEL,
            Items.GOLDEN_AXE, Items.GOLDEN_HOE
    );
    private static final List<Item> ADD_LUCK = List.of(
            Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE,
            Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS
    );

    private static final List<Item> ADD_FIRE_PROTECTION = List.of(
            Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE,
            Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS
    );

    private static final ResourceKey<PaintingVariant> HEROBRINE = ResourceKey.create(
            Registries.PAINTING_VARIANT, Identifier.withDefaultNamespace("dimma"));

    private static final Map<RarityContainer, List<Item>> SET_RARITY = Map.of(
            RarityContainer.of(Rarity.UNCOMMON), List.of(Items.ANCIENT_DEBRIS, Items.NETHERITE_INGOT, Items.NETHERITE_SWORD,
                    Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE, Items.NETHERITE_HOE, Items.NETHERITE_SHOVEL, Items.NETHERITE_SPEAR,
                    Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.NETHERITE_HORSE_ARMOR,
                    Items.NETHERITE_NAUTILUS_ARMOR),
            RarityContainer.of(Rarity.RARE), List.of(Items.NETHERITE_BLOCK),
            RarityContainer.of(Rarity.EPIC), List.of(),
            RarityContainer.of(ModRarities.LEGENDARY), List.of(),
            RarityContainer.of(ModRarities.MYTHIC), List.of(Items.DRAGON_EGG),
            RarityContainer.of(ModRarities.UNOBTAINABLE), List.of(Items.COMMAND_BLOCK, Items.CHAIN_COMMAND_BLOCK,
                    Items.REPEATING_COMMAND_BLOCK, Items.COMMAND_BLOCK_MINECART, Items.STRUCTURE_BLOCK, Items.JIGSAW,
                    Items.STRUCTURE_VOID, Items.BARRIER, Items.DEBUG_STICK, Items.TEST_INSTANCE_BLOCK, Items.TEST_BLOCK,
                    Items.LIGHT, Items.SPAWNER, Items.TRIAL_SPAWNER, Items.VAULT)

    );


    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        final int currentTick = event.getServer().getTickCount();
        ScheduledAction next;
        while ((next = SCHEDULE.peek()) != null && next.tick() <= currentTick) {
            SCHEDULE.poll();
            try {
                next.action().run();
            } catch (Exception e) {
                LOGGER.error("Failed to execute scheduled task", e);
            }
        }
    }

    @SubscribeEvent
    public static void clearStatics(ServerStoppedEvent event) {
        SCHEDULE.clear();
        ZappedEffect.LINES.clear();
        FireflySwarmManager.clear();
    }

    @SubscribeEvent
    public static void updateZappedLines(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % 5 == 0) {
            ZappedEffect.LINES.removeIf(l -> !l.isValid());
        }
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        ((ModUtils.IOldPositionHandler) event.getEntity()).eomc$updateOldPos();
    }



    @SubscribeEvent
    public static void tickFireflySwarms(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            FireflySwarmManager.tick(level);
        }
    }


    @SubscribeEvent
    public static void herobrinePaintingHaunting(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Painting painting)
                || !(painting.level() instanceof ServerLevel level)
                || (level.getGameTime() + painting.getId()) % 100 != 0
                || painting.getRandom().nextFloat() >= 0.001f
                || !painting.getVariant().is(HEROBRINE)
                || !ModConfig.World.Hauntings.ENABLED.getAsBoolean()) {
            return;
        }

        BlockPos pos = painting.blockPosition();
        if (!shouldHaunt(level, pos)) {
            return;
        }

        RandomSource random = painting.getRandom();
        int radius = 15 + random.nextInt(15);
        int count = 1 + random.nextInt(8);
        boolean flag = random.nextBoolean();

        boolean canChangeBlocks = ModConfig.World.Hauntings.CHANGE_BLOCKS.getAsBoolean()
                && level.getGameRules().get(GameRules.MOB_GRIEFING);

        switch (random.nextInt(canChangeBlocks ? 13 : 6)) {
            case 0 -> playCaveNoise(level, pos, radius, random);
            case 1 -> playStepSounds(level, pos, radius, count + 3, flag, random);
            case 2 -> playMiningSounds(level, pos, radius, count + 3, random);
            case 3 -> playBuildingSounds(level, pos, radius, count + 6, random);
            case 4 -> knockOnDoor(level, pos, radius, count, flag, random);
            case 5 -> knockOnWindow(level, pos, radius, count, random);

            case 6 -> removeLeaves(level, pos, radius, count + 15);
            case 7 -> convertTorches(level, pos, radius, count);
            case 8 -> convertOrToggleCandles(level, pos, radius, count, flag);
            case 9 -> toggleToggleables(level, pos, radius, count);
            case 10 -> mossifyBlocks(level, pos, radius, count + 5);
            case 11 -> dislodgeBlocks(level, pos, radius, count);
            case 12 -> poltergeist(level, pos, radius, count + 8, random);
        }
        ModAdvancements.grantCriteriaInSight(painting.getBoundingBox().getCenter(), level, 32, "witness_haunting");
    }


    @SubscribeEvent
    public static void sendSeedToClients(PlayerEvent.PlayerLoggedInEvent event) {
        ServerLevel overworld = event.getEntity().level().getServer().getLevel(Level.OVERWORLD);
        if (overworld == null) return;
        PacketDistributor.sendToAllPlayers(new SeedPacket(BiomeManager.obfuscateSeed(overworld.getSeed())));
    }

    @SubscribeEvent
    public static void sendDiscoveredEnchantmentsToClient(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.level() instanceof ServerLevel level) {
            PacketDistributor.sendToPlayer(player,
                    new EnchantmentDiscoveryPacket(
                            DiscoveredEnchantmentsSaveData.getOrCreate(level)
                                    .getDiscoveredEnchantments(player)));
        }

    }


    @SubscribeEvent
    public static void sendTimeSinceDeathToClient(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.level().getGameTime() % 20 == 0) {
            int timeSinceDeath = player.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
            TimeSinceDeathPacket packet = new TimeSinceDeathPacket(timeSinceDeath);
            PacketDistributor.sendToPlayer(player, packet);
        }

    }

    @SubscribeEvent
    public static void igniteFlamingCreepers(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Creeper creeper && creeper.isOnFire()
                && creeper.getRandom().nextFloat() < 1 / 10f
                && !creeper.isIgnited()
                && !creeper.fireImmune()
                && !creeper.isPowered()) {

            creeper.ignite();
        }
    }

    @SubscribeEvent
    public static void creeperChainExplosion(LivingIncomingDamageEvent event) {
        if (ModConfig.Mobs.CREEPER_CHAIN_EXPLOSIONS.getAsBoolean() && event.getEntity() instanceof Creeper creeper) {
            boolean isExplosionDamage = event.getSource().is(DamageTypes.PLAYER_EXPLOSION) ||
                    event.getSource().is(DamageTypes.EXPLOSION);
            boolean isIgnited = creeper.isIgnited();

            if (isExplosionDamage || isIgnited) {
                event.setCanceled(true);
                if (!isIgnited) {
                    creeper.ignite();
                    if (creeper.level() instanceof ServerLevel level) {
                        int explosionId = System.identityHashCode(event.getSource());
                        creeper.getPersistentData().putInt("IgnitingExplosion", explosionId);
                        int ignitedCreepers = level.getEntitiesOfClass(Creeper.class, creeper.getBoundingBox().inflate(32),
                                c -> c.getPersistentData().getIntOr("IgnitingExplosion", 0) == explosionId).size();
                        if (ignitedCreepers >= 5) {
                            ModAdvancements.grantCriteriaInSight(creeper.getEyePosition(), level, 32, "chain_reaction");
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void noSpawnPhantoms(PlayerSpawnPhantomsEvent event) {
        if (ModConfig.Mobs.BLOCK_VANILLA_PHANTOMS.getAsBoolean()) {
            event.setResult(PlayerSpawnPhantomsEvent.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onInitialSpawn(FinalizeSpawnEvent event) {
        if (!INITIAL_SPAWN_REASONS.contains(event.getSpawnType())) return;
        if (suppressedByTranquilGlass(event)) {
            event.setCanceled(true);
            event.setSpawnCancelled(true);
            return;
        }

        trySpawnPhantoms(event);
        tryReplaceCreeperWithRaiser(event);
        tryReplaceSpiderWithCaveSpider(event);
        tryReplaceAnyWithBreeze(event);
        tryReplaceZombifiedPiglinWithBlaze(event);
        tryImbueWithMurderousIntent(event);
        trySpawnEndermite(event);
        if (!event.isSpawnCancelled()) {
            SmartAi.grantOnJoin(event.getEntity(), event.getDifficulty());
        }
        if (!event.isSpawnCancelled() && event.getLevel() instanceof ServerLevel) {
            makePoofParticles(event.getEntity());
        }

    }


    private static void trySpawnEndermite(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != EntitySpawnReason.NATURAL || !ModConfig.Mobs.Spawning.ENDERMITES.getAsBoolean())
            return;
        Mob mob = event.getEntity();
        if (mob instanceof Enderman || mob instanceof Phantom || mob instanceof Endermite
                || mob.getRandom().nextDouble() >= 0.02) return;
        Level level = event.getLevel().getLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        Endermite mite = EntityTypes.ENDERMITE.create(level, EntitySpawnReason.NATURAL);
        if (mite == null) return;
        RandomSource random = mite.getRandom();
        mite.snapTo(mob.position().add(random.nextDouble(), random.nextDouble(), random.nextDouble()));
        if (!event.getLevel().noCollision(mite)) {
            mite.snapTo(mob.position());
        }
        if (event.getLevel().containsAnyLiquid(mite.getBoundingBox())) return;
        event.getLevel().addFreshEntity(mite);
    }

    private static void tryReplaceZombifiedPiglinWithBlaze(FinalizeSpawnEvent event) {
        replaceMob(event, ZombifiedPiglin.class, piglin ->
                        ModConfig.Mobs.Spawning.BLAZES.getAsBoolean() && piglin.getRandom().nextDouble() < 0.05,
                (_, level) -> {
                    Blaze blaze = EntityTypes.BLAZE.create(level, EntitySpawnReason.NATURAL);
                    blaze.setData(ModDataAttachments.NO_DROP_LOOT, true);
                    return blaze;
                });
    }


    private static void tryReplaceCreeperWithRaiser(FinalizeSpawnEvent event) {
        replaceMob(event, Creeper.class, creeper ->
                        ModConfig.Mobs.Spawning.RAISERS.getAsBoolean() && creeper.getRandom().nextDouble() < 0.15,
                (_, level) -> ModEntities.RAISER.get().create(level, EntitySpawnReason.NATURAL));
    }

    private static void tryReplaceSpiderWithCaveSpider(FinalizeSpawnEvent event) {
        replaceMob(event, Spider.class, spider ->
                        !(spider instanceof CaveSpider) && ModUtils.doSpawnCaveSpider(spider.level(), spider.blockPosition()),
                (_, level) -> EntityTypes.CAVE_SPIDER.create(level, EntitySpawnReason.NATURAL));
    }


    private static void tryReplaceAnyWithBreeze(FinalizeSpawnEvent event) {
        replaceMob(event, Mob.class, mob ->
                        !(mob instanceof Breeze) && ModUtils.doSpawnBreeze(mob.level(), mob.blockPosition()),
                (_, level) -> EntityTypes.BREEZE.create(level, EntitySpawnReason.NATURAL));
    }

    private static void tryImbueWithMurderousIntent(FinalizeSpawnEvent event) {
        replaceMob(event, Rabbit.class, mob -> ModConfig.Mobs.Spawning.KILLER_RABBITS.getAsBoolean()
                        && mob.getVariant() != Rabbit.Variant.EVIL
                        && mob.getRandom().nextInt(975) == 0,
                (_, level) -> EntityTypes.RABBIT.create(level, EntitySpawnReason.NATURAL));
    }

    private static <T extends Mob> void replaceMob(
            FinalizeSpawnEvent event,
            Class<T> mobClass,
            Predicate<T> condition,
            BiFunction<T, ServerLevel, Mob> replacement) {

        if (event.isSpawnCancelled()) return;
        EntitySpawnReason reason = event.getSpawnType();
        if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION) return;

        Entity entity = event.getEntity();
        if (!mobClass.isInstance(entity)) return;
        T mob = mobClass.cast(entity);
        if (!(mob.level() instanceof ServerLevel level)) return;
        if (!condition.test(mob)) return;

        Mob newMob = replacement.apply(mob, level);
        if (newMob == null) return;
        Vec3 spawnPos = mob.position();
        newMob.snapTo(spawnPos, mob.getYRot(), mob.getXRot());
        ServerLevelAccessor spawnLevel = event.getLevel();
        DifficultyInstance difficulty = spawnLevel.getCurrentDifficultyAt(BlockPos.containing(spawnPos));
        newMob.finalizeSpawn(spawnLevel, difficulty, EntitySpawnReason.NATURAL, null);
        if (newMob instanceof Rabbit rabbit) {
            rabbit.setComponent(DataComponents.RABBIT_VARIANT, Rabbit.Variant.EVIL);
        }
        SmartAi.grantOnJoin(newMob, difficulty);
        spawnLevel.addFreshEntityWithPassengers(newMob);
        event.setCanceled(true);
        event.setSpawnCancelled(true);
    }


    private static void trySpawnPhantoms(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != EntitySpawnReason.NATURAL || !ModConfig.Mobs.Spawning.PHANTOMS.getAsBoolean())
            return;
        LivingEntity entity = event.getEntity();
        RandomSource random = entity.getRandom();
        if (random.nextDouble() >= 0.08) return;
        if (!(entity.level() instanceof ServerLevel level)) return;
        BlockPos pos = entity.blockPosition();
        EntityType<?> type = entity.getType();
        if (pos.getY() >= level.getSeaLevel()
                && level.canSeeSky(pos)
                && level.dimension() == Level.OVERWORLD
                && level.isDarkOutside()
                && type != EntityTypes.PHANTOM
                && type.builtInRegistryHolder().is(EntityTypeTags.UNDEAD)
                && level.getCurrentDifficultyAt(pos).isHarderThan(1.5f)) {
            int spawnCount = random.nextIntBetweenInclusive(1, 4);

            BlockPos spawnPos = pos.above(20 + random.nextInt(15))
                    .east(-10 + random.nextInt(21))
                    .south(-10 + random.nextInt(21));

            BlockState blockState = level.getBlockState(spawnPos);
            FluidState fluidState = level.getFluidState(spawnPos);

            if (NaturalSpawner.isValidEmptySpawnBlock(level, spawnPos, blockState, fluidState, EntityTypes.PHANTOM)) {
                SpawnGroupData spawnGroupData = null;

                for (int i = 0; i < spawnCount; i++) {
                    Phantom phantom = EntityTypes.PHANTOM.create(level, EntitySpawnReason.NATURAL);
                    if (phantom != null) {
                        phantom.snapTo(spawnPos, 0.0F, 0.0F);
                        spawnGroupData = phantom.finalizeSpawn(
                                level,
                                level.getCurrentDifficultyAt(spawnPos),
                                EntitySpawnReason.NATURAL,
                                spawnGroupData
                        );
                        level.addFreshEntityWithPassengers(phantom);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void restoreSmartAi(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getEntity() instanceof Mob mob) {
            SmartAi.applyOnJoin(mob);
        } else if (!event.loadedFromDisk() && event.getEntity() instanceof Projectile projectile) {
            LeadShots.adjustShotForMovement(projectile);
        }
    }

    @SubscribeEvent
    public static void keepSmartAiWhenConverting(LivingConversionEvent.Post event) {
        if (event.getEntity() instanceof Mob original && event.getOutcome() instanceof Mob outcome) {
            SmartAi.copyToConvertedMob(original, outcome);
        }
    }

    @SubscribeEvent
    public static void keepHealthWhenCloned(PlayerEvent.Clone event) {
        ((SizedHealthHolder) event.getEntity()).eomc$markHealthScaled();
    }

    @SubscribeEvent
    public static void decideMobSize(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && !event.loadedFromDisk() && event.getEntity() instanceof Mob mob) {
            NaturalSize.decideNaturalSize(mob);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void capTamedAnimalDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof TamableAnimal tamed
                && event.getSource().getEntity() instanceof LivingEntity owner
                && owner.equals(tamed.getOwner())) {
            event.setAmount((float) Math.min(event.getAmount(), ModConfig.Mobs.MAX_PET_DAMAGE.getAsDouble()));
        }
    }

    @SubscribeEvent
    public static void preserveSizeWhenConverting(LivingConversionEvent.Post event) {
        NaturalSize.copyNaturalSize(event.getEntity(), event.getOutcome());
    }

    @SubscribeEvent
    public static void babyGetSizeFromParents(BabyEntitySpawnEvent event) {
        LivingEntity offspring = event.getChild();
        if (offspring == null) return;
        NaturalSize.inheritNaturalSize(offspring, event.getParentA(), event.getParentB());
    }

    @SubscribeEvent
    public static void suppressFireworkBoosting(PlayerInteractEvent.RightClickItem event) {
        if (ModConfig.World.BAN_FIREWORK_BOOSTING.getAsBoolean()
                && event.getItemStack().is(Items.FIREWORK_ROCKET) && event.getEntity().isFallFlying()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    @SubscribeEvent
    public static void removeXpOrbs(EntityJoinLevelEvent event) {
        if (ModConfig.World.REMOVE_EXPERIENCE.getAsBoolean()
                && event.getEntity().getType() == EntityTypes.EXPERIENCE_ORB) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void suppressXpPointIncrease(PlayerXpEvent.XpChange event) {
        if (ModConfig.World.REMOVE_EXPERIENCE.getAsBoolean()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void suppressXpLevelIncrease(PlayerXpEvent.LevelChange event) {
        if (ModConfig.World.REMOVE_EXPERIENCE.getAsBoolean()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void suppressEnderManAngerInEnd(EndermanAngerEvent event) {
        if (ModConfig.Progression.End.Endermen.CALM_IN_END.getAsBoolean()
                && event.getEntity().level().dimension() == Level.END) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void banNetherRoof(EntityTickEvent.Post event) {
        if (event.getEntity().level() instanceof Level level
                && level.getGameTime() % 10 == 0
                && event.getEntity() instanceof LivingEntity entity
                && level.dimension() == Level.NETHER
                && entity.getY() > 127
                && ModConfig.World.NETHER_ROOF_DAMAGE.getAsBoolean()) {
            entity.hurt(extremeHeat(level), 4f);
        }
    }

    @SubscribeEvent
    public static void extremeHeatIgnite(LivingDamageEvent.Post event) {
        if (event.getSource().type().equals(extremeHeat(event.getEntity().level()).type())
                && !event.getEntity().isOnFire()) {
            event.getEntity().igniteForTicks(300);
        }
    }

    @SubscribeEvent
    public static void zoglinShankEffect(LivingDamageEvent.Post event) {
        if (event.getSource().getEntity() instanceof LivingEntity attacker
                && attacker.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.ZOGLIN_SHANK.get()) {
            LivingEntity victim = event.getEntity();
            boolean isPoisoned = victim.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0, false, true, true));
            victim.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0, false, true, true));
            if (isPoisoned && victim instanceof Mob && attacker instanceof ServerPlayer player) {
                ModAdvancements.grantCriterion(player, "zoglin_shank_poison");
            }

        }

    }

    @SubscribeEvent
    public static void pacifyJebShulkers(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ShulkerBullet bullet
                && isJeb((LivingEntity) bullet.getOwner())) {
            event.setCanceled(true);

        }
    }

    @SubscribeEvent
    public static void flagstoneConversion(UseItemOnBlockEvent event) {
        if (event.getHand() == InteractionHand.MAIN_HAND
                && event.getItemStack().is(ItemTags.PICKAXES)
                && event.getFace() == Direction.UP
                && event.getPlayer() != null
                && event.getUsePhase() == UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            Block block = level.getBlockState(pos).getBlock();
            Map<Block, Block> flagstoneMap = ModUtils.getFlagstonesWithSources();
            if (flagstoneMap.containsKey(block)) {
                Block flagstone = flagstoneMap.get(block);
                level.setBlockAndUpdate(pos, flagstone.defaultBlockState());
                SoundHelper.sound(ModSounds.FLAGSTONE_CARVE).at(pos).withVolume(0.6f)
                        .withPitch(0.6f, 1.0f).serverOnly().play(level);
                ItemStack stack = event.getItemStack();
                Player player = event.getPlayer();
                stack.hurtAndBreak(1, player, event.getHand());
                event.cancelWithResult(InteractionResult.SUCCESS);

            }
        }

    }

    @SubscribeEvent
    public static void growSwampOakInSwamps(BlockGrowFeatureEvent event) {
        if (event.getLevel().getBlockState(event.getPos()).is(Blocks.OAK_SAPLING)
                && event.getLevel().getBiome(event.getPos()).is(Biomes.SWAMP)) {
            boolean isMega = event.getFeature() != null && event.getFeature().is(ModConfiguredFeatures.MEGA_OAK_KEY);
            event.setFeature(isMega ? ModConfiguredFeatures.MEGA_SWAMP_OAK_KEY : TreeFeatures.SWAMP_OAK);
        }
    }

    @SubscribeEvent
    public static void saplingSelfPlant(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ItemEntity sapling
                && sapling.getAge() % 250 == 0
                && sapling.getItem().is(ItemTags.SAPLINGS)
                && sapling.level() instanceof ServerLevel level
                && ModConfig.World.Vegetation.DROPPED_SAPLINGS.getAsBoolean()
                && ((BlockItem) sapling.getItem().getItem()).getBlock().defaultBlockState().canSurvive(level, sapling.blockPosition())
                && level.getBlockState(sapling.blockPosition()).canBeReplaced()
                && !level.getBlockState(sapling.blockPosition()).is(BlockTags.SNOW)
                && (level.getBlockState(sapling.blockPosition()).getFluidState().isEmpty()
                || sapling.getItem().is(Items.MANGROVE_PROPAGULE))) {

            BlockPos pos = sapling.getOnPos().above();
            if (hasTreeOrSaplingNearby(level, pos, ((BlockItem) sapling.getItem().getItem()).getBlock())) return;
            level.setBlockAndUpdate(pos, ((BlockItem) sapling.getItem().getItem()).getBlock().defaultBlockState());
            SoundHelper.sound(SoundEvents.GRASS.placeSound().orElseThrow().value()).at(pos).withPitch(0.6f, 1.0f).play(level);
            if (sapling.getItem().getCount() > 1) {
                sapling.getItem().shrink(1);
            } else {
                sapling.discard();
            }

        }

    }


    @SubscribeEvent
    public static void resetMaximumPossibleEnchants(TagsUpdatedEvent event) {
        CustomEnchantingTableBlockEntity.resetMaximumPossibleEnchants();
    }

    @SubscribeEvent
    public static void allowPouringMilkIntoCauldrons(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> CauldronInteractions.EMPTY.put(Items.MILK_BUCKET, (state, level, pos, player, hand, stack) ->
                CauldronInteractions.emptyBucket(level, pos, player, hand, stack,
                        ModBlocks.CHEESE_CAULDRON.get().defaultBlockState(), SoundEvents.BUCKET_EMPTY)));
    }

    @SubscribeEvent
    public static void makeBlocksFlammable(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FireBlock fire = (FireBlock) Blocks.FIRE;
            Stream.of(
                    ModBlocks.OAK_FLOORBOARDS, ModBlocks.SPRUCE_FLOORBOARDS, ModBlocks.BIRCH_FLOORBOARDS,
                    ModBlocks.JUNGLE_FLOORBOARDS, ModBlocks.ACACIA_FLOORBOARDS, ModBlocks.DARK_OAK_FLOORBOARDS,
                    ModBlocks.BAMBOO_FLOORBOARDS, ModBlocks.MANGROVE_FLOORBOARDS, ModBlocks.PALE_OAK_FLOORBOARDS,
                    ModBlocks.CHERRY_FLOORBOARDS, ModBlocks.POPLAR_FLOORBOARDS, ModBlocks.CASK, ModBlocks.POWDER_KEG, ModBlocks.RECORDING_JUKEBOX
            ).forEach(b -> fire.setFlammable(b.get(), 5, 20));
            fire.setFlammable(ModBlocks.COMPACTED_LEAF_LITTER.get(), 30, 60);
        });
    }

    @SubscribeEvent
    public static void preventMultipleScaleEffects(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().value() instanceof ScaleEffect
                && event.getEntity().getActiveEffects().stream()
                .anyMatch(effect -> effect.getEffect().value() instanceof ScaleEffect
                        && !effect.getEffect().equals(event.getEffectInstance().getEffect()))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void bucketRecursiveFill(UseItemOnBlockEvent event) {
        if (event.getItemStack().getItem() instanceof BucketItem bucket
                && event.getUsePhase().equals(UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK)
                && event.getLevel() instanceof ServerLevel level
                && isFluidGeneric(level.getFluidState(event.getPos().relative(event.getFace())), bucket.getContent())
                && level.getFluidState(event.getPos().relative(event.getFace())).isSource()) {

            int maxSearchDistance = 20;

            Set<BlockPos> visited = new HashSet<>();
            Set<BlockPos> currentLayer = new HashSet<>();
            Set<BlockPos> nextLayer = new HashSet<>();

            BlockPos startPos = event.getPos().relative(event.getFace());
            currentLayer.add(startPos);
            visited.add(startPos);
            Fluid fluid = bucket.getContent();

            boolean foundSuitablePos = false;
            BlockPos suitablePos = null;

            for (int distance = 0; distance <= maxSearchDistance && !foundSuitablePos; distance++) {
                List<BlockPos> shuffledCurrentLayer = new ArrayList<>(currentLayer);
                Collections.shuffle(shuffledCurrentLayer);

                for (BlockPos currentPos : shuffledCurrentLayer) {
                    List<Direction> directions = Arrays.asList(Direction.values());
                    Collections.shuffle(directions);

                    for (Direction dir : directions) {
                        if (dir == Direction.UP) continue;
                        BlockPos adjacentPos = currentPos.relative(dir);

                        if (visited.contains(adjacentPos)) {
                            continue;
                        }

                        BlockState blockState = level.getBlockState(adjacentPos);
                        FluidState fluidState = level.getFluidState(adjacentPos);

                        if (blockState.isAir() || blockState.canBeReplaced() || isFluidGeneric(fluidState, fluid)) {
                            visited.add(adjacentPos);

                            if (distance < maxSearchDistance) {
                                nextLayer.add(adjacentPos);
                            }
                        } else {
                            visited.add(adjacentPos);
                            continue;
                        }

                        if ((blockState.isAir() || blockState.canBeReplaced()) && fluidState.isEmpty()) {
                            boolean hasAdjacentFluid = false;
                            for (Direction checkDir : Direction.values()) {
                                BlockPos checkPos = adjacentPos.relative(checkDir);
                                FluidState checkFluid = level.getFluidState(checkPos);
                                if (isFluidGeneric(checkFluid, fluid)) {
                                    hasAdjacentFluid = true;
                                    break;
                                }
                            }

                            if (hasAdjacentFluid) {
                                foundSuitablePos = true;
                                suitablePos = adjacentPos;
                                break;
                            }
                        } else if (isFluidGeneric(fluidState, fluid) && !fluidState.isSource()) {
                            foundSuitablePos = true;
                            suitablePos = adjacentPos;
                            break;
                        }
                    }

                    if (foundSuitablePos) {
                        break;
                    }
                }

                currentLayer = nextLayer;
                nextLayer = new HashSet<>();
            }

            if (foundSuitablePos) {
                level.setBlock(suitablePos, fluid.defaultFluidState().createLegacyBlock(), 11);
            }
        }
    }

    @SubscribeEvent
    public static void consumeWine(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player
                && event.getItem().getItem() instanceof WineBottleItem bottle
                && player.level() instanceof ServerLevel level) {
            bottle.consume(level, event.getItem(), GlobalPos.of(level.dimension(),
                    player.blockPosition().above()), player);

        }
    }

    @SubscribeEvent
    public static void preventZombificationCryingObsidian(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof AbstractPiglin || entity instanceof Hoglin) ||
                !(entity.level() instanceof ServerLevel level) ||
                (level.getGameTime() + entity.getId()) % 100 != 0 ||
                level.dimension() != Level.OVERWORLD) {
            return;
        }
        BlockPos obsidianPos = getBlockInRange(level, entity.blockPosition(), Blocks.CRYING_OBSIDIAN, 8);
        boolean immuneToZombification = obsidianPos != null;

        if (immuneToZombification) {
            spawnAntiZombificationParticles(level, obsidianPos, entity);
        }

        if (entity instanceof AbstractPiglin piglin) {
            piglin.setImmuneToZombification(immuneToZombification);
        } else if (entity instanceof Hoglin hoglin) {
            hoglin.setImmuneToZombification(immuneToZombification);
        }

    }

    @SubscribeEvent
    public static void rainFillBottle(EntityTickEvent.Post event) {
        if (event.getEntity().level() instanceof ServerLevel level
                && level.getGameTime() % 300 == 0
                && level.isRaining()
                && event.getEntity() instanceof LivingEntity entity
                && level.canSeeSky(entity.blockPosition())) {

            processHand(entity, InteractionHand.MAIN_HAND, level);

            processHand(entity, InteractionHand.OFF_HAND, level);
        }
    }

    private static void processHand(LivingEntity entity, InteractionHand hand, Level level) {
        ItemStack item = entity.getItemInHand(hand);
        double chance = 0;
        ItemStack filledItem = null;

        if (item.is(Items.GLASS_BOTTLE)) {
            chance = ModConfig.World.RAIN_FILL_BOTTLE_CHANCE.getAsDouble();
            filledItem = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        } else if (item.is(Tags.Items.BUCKETS_EMPTY)) {
            chance = ModConfig.World.RAIN_FILL_BUCKET_CHANCE.getAsDouble();
            filledItem = new ItemStack(Items.WATER_BUCKET);
        }

        if (level.getRandom().nextDouble() < chance) {
            if (item.getCount() == 1) {
                entity.setItemInHand(hand, filledItem);
            } else if (entity instanceof Player player && level instanceof ServerLevel l) {
                item.shrink(1);

                if (!player.addItem(filledItem)) {
                    player.spawnAtLocation(l, filledItem);
                }
            }
        }
    }

    @SubscribeEvent
    public static void runArrowDamageEffects(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof FletchedArrowProjectile arrow) {
            arrow.runEffects(new ArrowPartRegistry.DamageContext(arrow, event));
        }
    }

    @SubscribeEvent
    public static void chargedItemApplyZap(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        // the attacker has a charged weapon
        ItemStack weapon = attacker.getWeaponItem();
        if (isCharged(weapon) && !victim.hasEffect(ModEffects.ZAPPED)) {
            dischargeItem(weapon);
            victim.addEffect(new MobEffectInstance(ModEffects.ZAPPED, ZappedEffect.getZapDuration(0), 0, false, true));
        }
        // the victim has charged armor
        if (!attacker.hasEffect(ModEffects.ZAPPED)) {
            int victimCharge = 0;
            for (ItemStack armor : getArmorHumanoid(victim)) {
                if (isCharged(armor)) {
                    victimCharge++;
                    dischargeItem(armor);
                }
            }
            if (victimCharge > 0) {
                attacker.addEffect(new MobEffectInstance(ModEffects.ZAPPED,
                        ZappedEffect.getZapDuration(victimCharge),
                        victimCharge - 1, false, true));
            }
        }

    }

    @SubscribeEvent
    public static void zappedImmunityFromChainMail(MobEffectEvent.Applicable event) {
        if (!(event.getEffectInstance().getEffect().value() instanceof ZappedEffect)) {
            return;
        }
        final Set<Item> CHAINMAIL = Set.of(Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_BOOTS,
                Items.CHAINMAIL_HELMET, Items.CHAINMAIL_LEGGINGS);
        if (getArmorHumanoid(event.getEntity()).stream()
                .filter(i -> CHAINMAIL.contains(i.getItem())).count() >= 2) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void zappedWaterSpread(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Entity entity
                && entity.level() instanceof ServerLevel level
                && level.getGameTime() % 20 == 0
                && (isZapped(entity) || isCharged(entity))
                && entity.isInWater()) {
            level.getEntitiesOfClass(LivingEntity.class,
                            entity.getBoundingBox().inflate(8),
                            Entity::isInWater)
                    .forEach(e ->
                            e.addEffect(new MobEffectInstance(ModEffects.ZAPPED,
                                    ZappedEffect.getZapDuration(0), 0, false, true)));

        }
    }

    @SubscribeEvent
    public static void reboundBounce(LivingFallEvent event) {
        if (event.getEntity() instanceof LivingEntity entity
                && entity.getItemBlockingWith() instanceof ItemStack blockingStack
                && entity.getLookAngle().y < -0.60D
                && EnchantmentHelper.has(blockingStack, ModEnchantmentEffectComponents.FALL_DAMAGE_BOUNCE.get())) {
            double distance = event.getDistance();
            if (distance <= entity.getAttributeValue(Attributes.SAFE_FALL_DISTANCE)) return;
            double targetYSpeed = Math.sqrt(64 * distance * 1.2) / 20;
            entity.push(0, targetYSpeed, 0);
            entity.syncVelocity = true;
            blockingStack.hurtAndBreak((int) Math.floor(distance / 10), entity, toSlot(entity.getUsedItemHand()));
            SoundHelper.sound(ModSounds.SHIELD_REBOUND).playVoice(entity);
            if (entity instanceof ServerPlayer player) {
                ModAdvancements.grantCriterion(player, "rebound_bounce");
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void climbingPickTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity entity) {
            ClimbingPickItem.tickClimbingEffects(entity);
        }
    }

    @SubscribeEvent
    public static void groundBallastWearers(EntityTickEvent.Post event) {
        sinkInWater(event.getEntity(), true);
    }

    @SubscribeEvent
    public static void particlesOnDroplessExplosions(ExplosionEvent.Detonate event) {
        if (!((ModUtils.DroplessExplosion) event.getExplosion()).eomc$hasNoDrops()
                || !(event.getLevel() instanceof ServerLevel level)) return;
        RandomSource random = level.getRandom();
        for (BlockPos pos : event.getAffectedBlocks()) {
            if (random.nextFloat() < 1 / 3f) {
                ParticleOptions particle = random.nextBoolean() ? ParticleTypes.CAMPFIRE_COSY_SMOKE
                        : ParticleTypes.CAMPFIRE_SIGNAL_SMOKE;
                int count = random.nextIntBetweenInclusive(1, 5);
                double speed = doubleInRange(0.015, 0.02, random);
                Vec3 corner = Vec3.atLowerCornerOf(pos);
                double spawnX = corner.x + random.nextDouble();
                double spawnY = corner.y + random.nextDouble();
                double spawnZ = corner.z + random.nextDouble();
                level.sendParticles(particle, spawnX, spawnY, spawnZ, count, 0, 0, 0, speed);
            }
        }
    }

    @SubscribeEvent
    public static void onItemExpiry(ItemExpireEvent event) {
        ItemEntity entity = event.getEntity();
        ItemStack stack = entity.getItem();
        Level level = entity.level();
        if (EnchantmentHelper.has(stack, ModEnchantmentEffectComponents.BECOME_SCRAP_ON_BREAK.get())) {
            level.addFreshEntity(new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), toScrap(stack)));
            SoundHelper.sound(ModSounds.REVENANT_FORM).at(entity.position()).withSource(SoundSource.NEUTRAL)
                    .withPitch(0.8f, 1.4f).play(level);

        } else if (level instanceof ServerLevel serverLevel) {
            LostItemsSaveData.getOrCreate(serverLevel).addItem(stack);
        }
    }


    @SubscribeEvent
    public static void dodgeAttacks(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || event.getSource().getDirectEntity() == null) return;
        LivingEntity entity = event.getEntity();
        Float dodgeChance = getEnchantmentComponentValue(entity, ModEnchantmentEffectComponents.DODGE_CHANCE.get());
        if (dodgeChance == null) return;
        if (entity.getRandom().nextDouble() < dodgeChance) {
            if (entity.level() instanceof ServerLevel level) {
                SoundHelper.sound(ModSounds.DODGE).at(entity.blockPosition()).withSource(SoundSource.NEUTRAL)
                        .withVolume(0.7f).withPitch(0.6f, 1.5f).play(level, entity.getRandom());

                for (int i = 0; i < 20; ++i) {
                    double d0 = entity.getRandom().nextGaussian() * 0.02;
                    double d1 = entity.getRandom().nextGaussian() * 0.02;
                    double d2 = entity.getRandom().nextGaussian() * 0.02;
                    double d3 = 10.0;
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            entity.getRandomX(1.0) - d0 * d3,
                            entity.getRandomY() - d1 * d3,
                            entity.getRandomZ(1.0) - d2 * d3,
                            3,
                            d0, d1, d2,
                            0.0);
                }
            }
            if (entity instanceof ServerPlayer player) {
                ModAdvancements.grantCriterion(player, "dodge_attack");
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void enderManSpawnWithBlock(EntityEvent.EntityConstructing event) {
        if (!(event.getEntity() instanceof Enderman enderMan)
                || enderMan.getRandom().nextFloat() > 0.01f) return;
        List<Block> validBlocks = getBlockTagContents(BlockTags.ENDERMAN_HOLDABLE);
        BlockState chosenState = validBlocks.get(enderMan.getRandom().nextInt(validBlocks.size())).defaultBlockState();
        enderMan.setCarriedBlock(chosenState);
    }

    @SubscribeEvent
    public static void editVanillaComponents(ModifyDefaultComponentsEvent event) {

        EXTRA_ENCHANTABLES.forEach(item ->
                event.modify(item, (components, context, i) -> components.set(DataComponents.ENCHANTABLE, new Enchantable(9)))
        );

        Stream.of(Items.BEETROOT_SOUP, Items.RABBIT_STEW, Items.MUSHROOM_STEW).forEach(i ->
                event.modify(i, (components, context, item) -> components.set(DataComponents.MAX_STACK_SIZE, 16))
        );

        addInnateEnchant(event, ADD_LOOTING, Enchantments.LOOTING, 1);
        addInnateEnchant(event, ADD_FORTUNE, Enchantments.FORTUNE, 1);
        addInnateEnchant(event, ADD_LUCK, ModEnchantments.LUCK, 2);
        addInnateEnchant(event, ADD_FIRE_PROTECTION, Enchantments.FIRE_PROTECTION, 2);

        event.modify(Items.ARROW, (components, context, item) -> components.set(ModDataComponents.ARROW_PARTS.get(), ArrowParts.getDefault()));
        event.modify(Items.SPECTRAL_ARROW, (components, context, item) -> components.set(ModDataComponents.ARROW_PARTS.get(), ArrowParts.getSpectral()));
        event.modify(Items.TIPPED_ARROW, (components, context, item) -> components.set(ModDataComponents.ARROW_PARTS.get(), ArrowParts.getDefault()));
        event.modify(Items.ARMOR_STAND, (components, context, item) -> components.set(ModDataComponents.ARMOR_STAND_STATE.get(), ArmorStandState.DEFAULT));

        BuiltInRegistries.ITEM.stream().filter(i -> i instanceof BundleItem).forEach(i ->
                event.modify(i, (components, context, item) -> components.set(DataComponents.ENCHANTABLE, new Enchantable(BASELINE_ENCHANTABILITY)))
        );

        List.of(
                Items.BANNER.pick(DyeColor.WHITE), Items.BANNER.pick(DyeColor.ORANGE), Items.BANNER.pick(DyeColor.MAGENTA),
                Items.BANNER.pick(DyeColor.LIGHT_BLUE), Items.BANNER.pick(DyeColor.YELLOW), Items.BANNER.pick(DyeColor.LIME),
                Items.BANNER.pick(DyeColor.PINK), Items.BANNER.pick(DyeColor.GRAY), Items.BANNER.pick(DyeColor.LIGHT_GRAY),
                Items.BANNER.pick(DyeColor.CYAN), Items.BANNER.pick(DyeColor.PURPLE), Items.BANNER.pick(DyeColor.BLUE),
                Items.BANNER.pick(DyeColor.BROWN), Items.BANNER.pick(DyeColor.GREEN), Items.BANNER.pick(DyeColor.RED),
                Items.BANNER.pick(DyeColor.BLACK)
        ).forEach(i -> event.modify(i, (components, context, item) ->
                components.set(DataComponents.EQUIPPABLE,
                        Equippable.builder(EquipmentSlot.HEAD)
                                .setEquipOnInteract(true)
                                .setEquipSound(ModSounds.BANNER_EQUIP)
                                .setSwappable(true)
                                .setDispensable(true).build()))
        );

        event.modify(Items.POTION, (components, context, item) -> components.set(DataComponents.MAX_STACK_SIZE, 16));
        event.modify(Items.SPLASH_POTION, (components, context, item) -> components.set(DataComponents.MAX_STACK_SIZE, 4));
        event.modify(Items.LINGERING_POTION, (components, context, item) -> components.set(DataComponents.MAX_STACK_SIZE, 4));

        SET_RARITY.forEach((key, value) -> {
            Rarity rarity = key.get();
            value.forEach(i -> event.modify(i,
                    (components, _, _) -> components.set(DataComponents.RARITY, rarity)));
        });
        Rarity unobtainable = ModRarities.UNOBTAINABLE.getValue();
        BuiltInRegistries.ITEM.stream().filter(i -> i instanceof SpawnEggItem).forEach(i ->
                event.modify(i, (components, _, _) -> components.set(DataComponents.RARITY, unobtainable)));

        event.modify(Items.COOKIE, (components, context, item) ->
                components.set(DataComponents.FOOD, new FoodProperties(Foods.COOKIE.nutrition(), Foods.COOKIE.saturation(), true))
                        .set(DataComponents.CONSUMABLE, Consumable.builder().consumeSeconds(Consumable.DEFAULT_CONSUME_SECONDS / 2)
                        .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ModEffects.RUSH, 600))).build()));

    }

    @SubscribeEvent
    public static void addInnateEnchantment(GetEnchantmentLevelEvent event) {
        InnateEnchantment innateEnchantment = event.getStack().get(ModDataComponents.INNATE_ENCHANTMENT);
        if (innateEnchantment == null || innateEnchantment.level() <= 0) return;
        Holder<Enchantment> targetEnchant = event.getTargetEnchant();
        if (targetEnchant == null ||
                !targetEnchant.value().equals(event.getHolder(innateEnchantment.enchantment()).map(Holder::value).orElse(null)))
            return;
        ItemEnchantments.Mutable enchants = event.getEnchantments();
        enchants.upgrade(targetEnchant, enchants.getLevel(targetEnchant) + innateEnchantment.level());
    }

    @SubscribeEvent
    public static void syncRecipes(OnDatapackSyncEvent event) {
        event.sendRecipes(SMELTING_RECIPES.toArray(RecipeType[]::new));
    }


    @SubscribeEvent
    public static void serverListeners(AddServerReloadListenersEvent event) {
        event.addListener(EssenceOfMinecraft.modIdentifier("server_storage_reload"), (ResourceManagerReloadListener)
                _ -> SyncedStorage.getServer().onResourceReload());
    }

    @SubscribeEvent
    public static void armorStandInteractions(PlayerInteractEvent.EntityInteract event) {
        if (!event.getEntity().isShiftKeyDown() || !(event.getTarget() instanceof ArmorStand stand)) {
            return;
        }

        Player player = event.getEntity();
        ItemStack stack = player.getMainHandItem();

        if (!stack.isEmpty() && handleItemInteractions(player, stand, stack)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        if (!player.level().isClientSide()) {
            swapEquipment(player, stand);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);


    }

    @SubscribeEvent
    public static void customSleepChecks(CanPlayerSleepEvent event) {
        if (event.getVanillaProblem() == null) {
            ModUtils.modSleepChecks(event).ifPresent(message -> {
                event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
                event.getEntity().sendOverlayMessage(Component.translatable(
                        "tooltip.essenceofminecraft.bed." + message));
            });

        }
    }


    private static boolean handleItemInteractions(Player player, ArmorStand stand, ItemStack stack) {
        Item item = stack.getItem();
        boolean hasArms = stand.showArms();
        boolean hasBasePlate = stand.showBasePlate();

        if (!hasBasePlate && item == Items.SMOOTH_STONE_SLAB) {
            stack.shrink(1);
            stand.setNoBasePlate(false);
            SoundHelper.sound(ModSounds.ARMOR_STAND_BASE).playVoice(stand);
            return true;
        }

        if (item == Items.STICK) {
            if (hasArms || stack.getCount() == 1) {
                ArmorStandPoses.cyclePose(stand);
                SoundHelper.sound(ModSounds.ARMOR_STAND_SHIFT).playVoice(stand);
                return true;
            }
            if (stack.getCount() >= 2) {
                stack.shrink(2);
                stand.setShowArms(true);
                SoundHelper.sound(ModSounds.ARMOR_STAND_SHIFT).playVoice(stand);
                return true;
            }
        }

        if (item == Items.SHEARS) {
            if (hasBasePlate) {
                stand.setNoBasePlate(true);
                popResource(stand.level(), stand.blockPosition(), new ItemStack(Items.SMOOTH_STONE_SLAB));
                stack.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
                SoundHelper.sound(SoundEvents.SHEARS_SNIP).playVoice(stand);
                return true;
            }
            if (hasArms) {
                stand.setShowArms(false);
                Level level = stand.level();
                BlockPos pos = stand.blockPosition();
                popResource(level, pos, new ItemStack(Items.STICK, 2));
                popResource(level, pos, stand.getMainHandItem());
                popResource(level, pos, stand.getOffhandItem());
                stand.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                stand.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                SoundHelper.sound(SoundEvents.SHEARS_SNIP).playVoice(stand);
                stack.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
                return true;
            }
        }

        return false;
    }

    private static void swapEquipment(Player player, ArmorStand stand) {

        Map<EquipmentSlot, ItemStack> playerEquipment = getAllEquipment(player);
        Map<EquipmentSlot, ItemStack> standEquipment = getAllEquipment(stand);

        if (playerEquipment.values().stream().allMatch(ItemStack::isEmpty)
                && standEquipment.values().stream().allMatch(ItemStack::isEmpty)) {
            ArmorStandPoses.cyclePose(stand);
            SoundHelper.sound(ModSounds.ARMOR_STAND_SHIFT).playVoice(stand);
            return;
        }

        int disabledSlots = ((ArmorStandAccessor) stand).essenceofminecraft$getDisabledSlots();
        playerEquipment.entrySet().removeIf(e -> {
            EquipmentSlot slot = e.getKey();
            return !stand.canUseSlot(slot)
                    || !standEquipment.get(slot).isEmpty() && (disabledSlots & 1 << slot.getFilterBit(8)) != 0
                    || !e.getValue().isEmpty() && (disabledSlots & 1 << slot.getFilterBit(16)) != 0
                    || slot.isArmor() && !player.isCreative()
                    && EnchantmentHelper.has(e.getValue(), EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
        });
        standEquipment.keySet().retainAll(playerEquipment.keySet());

        setAllEquipment(player, standEquipment);
        setAllEquipment(stand, playerEquipment);

        playEquipSound(player, standEquipment);
        playEquipSound(stand, playerEquipment);
    }

    private static void playEquipSound(LivingEntity entity, Map<EquipmentSlot, ItemStack> equipment) {
        equipment.values().stream()
                .map(stack -> stack.get(DataComponents.EQUIPPABLE))
                .filter(Objects::nonNull)
                .flatMap(equippable -> equippable.equipSound().stream())
                .findFirst()
                .ifPresent(sound -> SoundHelper.sound(sound).playVoice(entity));
    }

    @SubscribeEvent
    public static void zombieTryInfectWeakCreepers(EntityTickEvent.Post event) {
        if (event.getEntity().tickCount % 40 == 0 && event.getEntity() instanceof Zombie zombie) {
            AttributeInstance damageInstance = zombie.getAttribute(Attributes.ATTACK_DAMAGE);
            if (damageInstance == null) return;
            double damage = damageInstance.getValue();
            double range = zombie.getAttribute(Attributes.FOLLOW_RANGE) instanceof AttributeInstance instance ? instance.getValue() : 32;
            Creeper closestWeakCreeper = zombie.level().getEntitiesOfClass(Creeper.class,
                            zombie.getBoundingBox().inflate(Math.min(range / 2, 48)), c -> c.getHealth() <= damage
                                    && zombie.hasLineOfSight(c))
                    .stream().min(Comparator.comparingDouble(c -> c.distanceToSqr(zombie))).orElse(null);
            if (closestWeakCreeper == null) return;
            zombie.setTarget(closestWeakCreeper);
        }
    }

    @SubscribeEvent
    public static void creeperConvertToRaiser(LivingDeathEvent event) {
        if (event.getEntity() instanceof Creeper creeper
                && event.getSource().getDirectEntity() instanceof Zombie zombie) {
            creeper.convertTo(ModEntities.RAISER.get(), ConversionParams.single(zombie, true, true),
                    mob -> {
                        SoundHelper.sound(ModSounds.RAISER_CONVERT).playVoice(mob);
                        makePoofParticles(mob);
                    });
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void raiserDeathListener(LivingDeathEvent event) {
        LivingEntity corpse = event.getEntity();
        if (!isDeathCandidate(corpse)) return;
        corpse.level()
                .getEntitiesOfClass(RaiserEntity.class,
                        corpse.getBoundingBox().inflate(32)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(corpse)))
                .ifPresent(r -> {
                    r.addDeath(corpse);
                });
    }

    @SubscribeEvent
    public static void lichSkullDeathListener(LivingDeathEvent event) {
        LivingEntity corpse = event.getEntity();
        if (!(corpse.level() instanceof ServerLevel level) || corpse.getType()
                .builtInRegistryHolder().is(ModTags.Entities.CANNOT_BE_REVIVED)
                || corpse.getData(ModDataAttachments.NO_DROP_LOOT)) return;

        level.getEntitiesOfClass(LivingEntity.class,
                        corpse.getBoundingBox().inflate(32)).stream()
                .filter(e -> e.getMainHandItem().has(ModDataComponents.STORED_DEATHS) ||
                        e.getOffhandItem().has(ModDataComponents.STORED_DEATHS))
                .min(Comparator.comparingDouble(e -> e.distanceTo(corpse)))
                .ifPresent(skullWielder -> {
                    DeathQueue mainDeaths = skullWielder.getMainHandItem().get(ModDataComponents.STORED_DEATHS);

                    DeathQueue offDeaths = skullWielder.getOffhandItem().get(ModDataComponents.STORED_DEATHS);

                    InteractionHand hand;
                    DeathQueue targetDeaths;
                    if (mainDeaths != null) {
                        hand = InteractionHand.MAIN_HAND;
                        targetDeaths = mainDeaths;
                    } else if (offDeaths != null) {
                        hand = InteractionHand.OFF_HAND;
                        targetDeaths = offDeaths;
                    } else {
                        return;
                    }

                    ItemStack skull = skullWielder.getItemInHand(hand);
                    if (skullWielder == corpse) {
                        corpse.setItemInHand(hand, ItemStack.EMPTY);
                    }
                    Death death = Death.of(corpse);
                    targetDeaths = targetDeaths.copy();
                    DeathChangeType type = targetDeaths.add(death);
                    skull.set(ModDataComponents.STORED_DEATHS, targetDeaths);
                    if (skullWielder == corpse) {
                        corpse.spawnAtLocation(level, skull);
                    }
                    LichSkullItem.vfx(skullWielder.level(), skullWielder, corpse.position(), type);
                });
    }


    @SubscribeEvent
    public static void restoreThrall(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob) {
            Owner.restoreThrall(mob);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void keepThrallWhenConverting(LivingConversionEvent.Post event) {
        if (event.getOutcome() instanceof Mob mob) {
            Owner.restoreThrall(mob);
        }
    }


    @SubscribeEvent
    public static void noDropLoot(LivingDropsEvent event) {
        if (event.getEntity().getData(ModDataAttachments.NO_DROP_LOOT)) {
            event.setCanceled(true);
        }
    }


    @SubscribeEvent
    public static void useCompassOnEmpty(PlayerInteractEvent.RightClickItem event) {
        if (event.getItemStack().getItem() instanceof CompassItem
                && MultiLodestoneTracker.cycle(event.getItemStack(), event.getEntity().isShiftKeyDown())) {
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);

        }
    }

    @SubscribeEvent
    public static void tickLuminaryManager(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            LuminaryDeliveryManager.getOrCreate(level).tick();
        }
    }

    @SubscribeEvent
    public static void luminaryStoreAllays(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof Allay allay) {
            Player player = event.getEntity();
            ItemStack stack = player.getMainHandItem();
            List<Component> allays = new ArrayList<>(stack.getOrDefault(ModDataComponents.STORED_ALLAYS, List.of()));
            if (stack.isEmpty() || !stack.is(ModBlocks.LUMINARY.asItem())
                    || allays.size() >= ModConfig.Machines.Luminary.MAX_ALLAYS.getAsInt()) {
                return;
            }
            if (!allay.canDuplicate()) {
                event.setCancellationResult(InteractionResult.CONSUME);
                event.setCanceled(true);
                return;
            }
            allays.add(Objects.requireNonNullElse(allay.getCustomName(), Component.empty()));
            ItemStack remainder = stack.copyWithCount(stack.getCount() - 1);
            ItemStack filled = stack.copyWithCount(1);
            filled.set(ModDataComponents.STORED_ALLAYS, allays);
            player.setItemInHand(InteractionHand.MAIN_HAND, filled);
            if (!remainder.isEmpty()) {
                giveOrDrop(player, remainder);
            }
            Level level = allay.level();
            if (level instanceof ServerLevel) {
                makePoofParticles(allay);
            }
            SoundHelper.sound(SoundEvents.ALLAY_THROW).playVoice(allay);
            BlockPos pos = allay.blockPosition();
            Containers.dropContents(level, pos, allay.getInventory());
            popResource(level, pos, allay.getItemInHand(InteractionHand.MAIN_HAND));
            allay.discard();
            if (player instanceof ServerPlayer p) {
                ModAdvancements.grantCriterion(p, "allay_in_luminary");
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }


    @SubscribeEvent
    public static void tickAdvancementChecks(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0) {
            ModAdvancements.STATS_TRIGGER.get().trigger(player);
        }
    }


    @SubscribeEvent
    public static void editDrinksTab(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().equals(CreativeModeTabs.FOOD_AND_DRINKS)) {
            return;
        }
        new HashSet<>(event.getParentEntries()).forEach(s -> {
            Item item = s.getItem();
            if (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION) {
                event.remove(s, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            }
        });

        new HashSet<>(event.getSearchEntries()).forEach(s -> {
            Item item = s.getItem();
            if (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION) {
                event.remove(s, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            }
        });

        List<ItemStack> potions = UniversalPotionRecipe.allPotions(event.getParameters().holders());
        potions.addAll(0, UniversalPotionRecipe.POTION_ITEMS.stream()
                .map(i -> PotionContents.createItemStack(i, Potions.WATER)).toList());
        ItemStack current = new ItemStack(Items.OMINOUS_BOTTLE);
        current.set(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, new OminousBottleAmplifier(4));
        for (ItemStack potion : potions) {
            event.insertAfter(current, potion, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            current = potion;
        }

    }

    @SubscribeEvent
    public static void editCombatTab(BuildCreativeModeTabContentsEvent event) {
        if (!event.getTabKey().equals(CreativeModeTabs.COMBAT)) {
            return;
        }
        new HashSet<>(event.getParentEntries()).forEach(s -> {
            if (s.is(Items.TIPPED_ARROW)) {
                event.remove(s, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            }
        });

        new HashSet<>(event.getSearchEntries()).forEach(s -> {
            if (s.is(Items.TIPPED_ARROW)) {
                event.remove(s, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            }
        });

        List<ItemStack> arrows = UniversalPotionRecipe.allArrows(event.getParameters().holders());
        ItemStack current = new ItemStack(Items.SPECTRAL_ARROW);
        for (ItemStack arrow : arrows) {
            event.insertAfter(current, arrow, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            current = arrow;
        }

    }

    @SubscribeEvent
    public static void addModItemsToCreativeMenu(BuildCreativeModeTabContentsEvent event) {
        CreativeMenuLayout.apply(event);
    }


    @SubscribeEvent
    public static void convertJukeboxToRecordingJukebox(PlayerInteractEvent.RightClickBlock event) {
        if (RecordingJukeboxBlockEntity.create(event.getLevel(), event.getPos(), event.getItemStack(), event.getEntity(), event.getHand())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void recordNoteBlocksInJukeBox(NoteBlockEvent.Play event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        getPoiInRange(level, ModPoiTypes.RECORDING_JUKEBOX.get(), event.getPos(),
                ModConfig.Machines.RECORDING_JUKEBOX_RANGE.getAsInt())
                .forEach(poi -> {
                    if (level.getBlockEntity(poi) instanceof RecordingJukeboxBlockEntity be) {
                        be.record(event);
                    }
                });
    }


    @SubscribeEvent
    public static void tryHitFracture(PlayerInteractEvent.LeftClickBlock event) {
        EnchantmentUtils.leftClickFracture(event);
    }


    @SubscribeEvent
    public static void tryRescue(LivingDeathEvent event) {
        EndRescuerBlock.tryRescue(event);
    }

    @SubscribeEvent
    public static void fishLiveFish(ItemFishedEvent event) {
        if (event.getEntity().level().isClientSide() || !ModConfig.Progression.Homesteading.LIVE_FISH.getAsBoolean())
            return;
        NonNullList<ItemStack> drops = event.getDrops();
        int[] fishCounts = new int[4];
        Item[] fishTypes = {Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH};

        for (ItemStack drop : drops) {
            if (drop.isEmpty()) continue;
            Item item = drop.getItem();
            boolean matched = false;
            for (int i = 0; i < fishTypes.length; i++) {
                if (item == fishTypes[i]) {
                    fishCounts[i] += drop.getCount();
                    matched = true;
                    break;
                }
            }
            if (!matched) return;
        }
        Player player = event.getEntity();
        Level level = player.level();
        Vec3 spawnPos = event.getHookEntity().position();
        for (int i = 0; i < 4; i++) {
            int count = fishCounts[i];
            if (count < 1) continue;
            EntityType<? extends AbstractFish> type = switch (i) {
                case 0 -> EntityTypes.COD;
                case 1 -> EntityTypes.SALMON;
                case 2 -> EntityTypes.TROPICAL_FISH;
                default -> EntityTypes.PUFFERFISH;
            };
            player.awardStat(Stats.FISH_CAUGHT, count);
            for (int j = 0; j < count; j++) {
                AbstractFish fish = type.create(level, EntitySpawnReason.NATURAL);
                if (fish == null) return;
                fish.snapTo(spawnPos);
                double xa = player.getX() - spawnPos.x;
                double ya = player.getY() - spawnPos.y;
                double za = player.getZ() - spawnPos.z;
                double speed = 0.15;
                fish.setDeltaMovement(
                        xa * speed,
                        ya * speed + Math.sqrt(Math.sqrt(xa * xa + ya * ya + za * za)) * 0.16,
                        za * speed
                );
                level.addFreshEntity(fish);
            }
        }
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void endermiteSplit(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Endermite mite)
                || !(mite.level() instanceof ServerLevel level)
                || !ModConfig.Mobs.Spawning.ENDERMITE_SPLITTING.getAsBoolean()) return;
        CompoundTag data = mite.getPersistentData();
        UUID lineage = data.read("SplitLineage", UUIDUtil.CODEC).orElse(mite.getUUID());
        double maxHealth = mite.getAttributeBaseValue(Attributes.MAX_HEALTH);
        if (maxHealth <= 0.5) {
            double share = data.getDoubleOr("SplitShare", 0);
            level.getEntitiesOfClass(Endermite.class, mite.getBoundingBox().inflate(64),
                            m -> m != mite && m.isAlive()
                                    && m.getPersistentData().read("SplitLineage", UUIDUtil.CODEC).filter(lineage::equals).isPresent())
                    .stream()
                    .findFirst()
                    .ifPresentOrElse(m -> {
                        CompoundTag relativeData = m.getPersistentData();
                        relativeData.putDouble("SplitShare", relativeData.getDoubleOr("SplitShare", 0) + share);
                    }, () -> {
                        if (share >= 1 && mite.getKillCredit() instanceof ServerPlayer player) {
                            ModAdvancements.grantCriterion(player, "kill_all_split_endermites");
                        }
                    });
            return;
        }

        double copyShare = data.getDoubleOr("SplitShare", 1) / 2;
        double copyHealth = maxHealth / 2;
        ConversionParams params = new ConversionParams(ConversionType.SPLIT_ON_DEATH, false, false, mite.getTeam());
        for (int i = 0; i < 2; i++) {
            float yaw = mite.getYRot() + 180F * i;
            Vec3 pos = mite.position().add(Vec3.directionFromRotation(0, yaw).scale(mite.getBbWidth() / 2));
            mite.convertTo(EntityTypes.ENDERMITE, params, EntitySpawnReason.TRIGGERED, copy -> {
                copy.getAttribute(Attributes.MAX_HEALTH).setBaseValue(copyHealth);
                copy.setHealth((float) copyHealth);
                copy.getPersistentData().store("SplitLineage", UUIDUtil.CODEC, lineage);
                copy.getPersistentData().putDouble("SplitShare", copyShare);
                copy.snapTo(pos, yaw, 0);
                if (!level.noCollision(copy)) {
                    copy.snapTo(mite.position(), yaw, 0);
                }
            });
        }
        SoundHelper.sound(ModSounds.ENDERMITE_DUPLICATE).playVoice(mite);
    }


    @SubscribeEvent
    public static void restoreFallingBlockGravity(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof FallingBlockEntity block && block.isNoGravity())) {
            return;
        }
        long timestamp = block.getData(ModDataAttachments.EVENT_TIMESTAMP);
        if (timestamp < 0 || timestamp > block.level().getGameTime()) return;
        block.setDeltaMovement(Vec3.ZERO);
        block.setNoGravity(false);
        block.removeData(ModDataAttachments.EVENT_TIMESTAMP);
    }

    @SubscribeEvent
    public static void hitAirborneVoidGlassOre(AttackEntityEvent event) {
        if (!VoidGlassOreBlock.isAirborneOre(event.getTarget())) return;
        event.setCanceled(true);
        if (event.getEntity().level() instanceof ServerLevel level) {
            VoidGlassOreBlock.shatterAirborneOre(level, event.getTarget());
        }
    }

    @SubscribeEvent
    public static void shootAirborneVoidGlassOre(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !VoidGlassOreBlock.isAirborneOre(hit.getEntity())) return;
        event.setCanceled(true);
        if (hit.getEntity().level() instanceof ServerLevel level) {
            VoidGlassOreBlock.shatterAirborneOre(level, hit.getEntity());
        }
    }


    @SubscribeEvent
    public static void endWeatherTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            EndPhenomenaManager.tick(level);
        }
    }


    @SubscribeEvent
    public static void endermanCurseTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player) || player.level().getGameTime() % 20 != 0
                || !player.hasData(ModDataAttachments.ENDERMAN_CURSE)) {
            return;
        }
        if (player.getData(ModDataAttachments.ENDERMAN_CURSE) < player.level().getGameTime()) {
            player.removeData(ModDataAttachments.ENDERMAN_CURSE);
            return;
        }
        VoidGlassOreBlock.angerEndermen(player);
    }


    @SubscribeEvent
    public static void storeHealthBeforeDeath(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        float health = victim.getHealth();
        if (event.getNewDamage() > health
                && event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && EnchantmentHelper.has(attacker.getMainHandItem(), ModEnchantmentEffectComponents.STORE_OVERKILL_DAMAGE.get())) {
            victim.setData(ModDataAttachments.HEALTH_BEFORE_DEATH.get(), health);
        }
    }


    @SubscribeEvent
    public static void storeOverkillDamage(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        Float healthBeforeDamage = victim.removeData(ModDataAttachments.HEALTH_BEFORE_DEATH);
        if (healthBeforeDamage == null || victim.getHealth() > 0) return;
        float overkillDamage = event.getHealthDamage() - healthBeforeDamage;
        if (overkillDamage > 0 && event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && EnchantmentHelper.has(attacker.getMainHandItem(), ModEnchantmentEffectComponents.STORE_OVERKILL_DAMAGE.get())) {
            attacker.getMainHandItem().set(ModDataComponents.STORED_DAMAGE, Math.min(overkillDamage, OVERKILL_DAMAGE_CAP));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void dealStoredDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && attacker.getMainHandItem().get(ModDataComponents.STORED_DAMAGE) instanceof Float storedDamage) {
            event.setAmount(event.getAmount() + storedDamage);
            event.getEntity().getPersistentData().putLong("StoredDamageHitTime", attacker.level().getGameTime());
            ItemStack weapon = attacker.getMainHandItem();
            weapon.remove(ModDataComponents.STORED_DAMAGE);
            weapon.hurtAndBreak(ModUtils.intRound(storedDamage * OVERKILL_DURABILITY_PER_DAMAGE),
                    attacker, InteractionHand.MAIN_HAND);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void grantKillAdvancements(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob victim) || !(victim.level() instanceof ServerLevel level)) return;
        Entity directEntity = event.getSource().getDirectEntity();
        if (directEntity instanceof ServerPlayer player
                && victim.getPersistentData().getLongOr("StoredDamageHitTime", -1L) == level.getGameTime()) {
            ModAdvancements.grantCriterion(player, "stored_damage_kill");
        }
        if (directEntity instanceof Projectile projectile) {
            projectile.getPersistentData().read("RicochetDeflector", UUIDUtil.CODEC)
                    .map(level::getPlayerByUUID)
                    .ifPresent(p -> ModAdvancements.grantCriterion((ServerPlayer) p, "ricochet_kill"));
        }
    }

    @SubscribeEvent
    public static void rememberBlazeFreezer(MobEffectEvent.Added event) {
        if (event.getEntity() instanceof Blaze blaze
                && event.getEffectInstance().is(MobEffects.FREEZING)
                && event.getEffectSource() instanceof ServerPlayer player) {
            blaze.getPersistentData().store("LastPlayerAttacker", UUIDUtil.CODEC, player.getUUID());
        }
    }

    @SubscribeEvent
    public static void grantBlazeFreezeAdvancement(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Blaze blaze) || !(blaze.level() instanceof ServerLevel level)) return;
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            blaze.getPersistentData().store("LastPlayerAttacker", UUIDUtil.CODEC, player.getUUID());
        }
        if (event.getSource().is(DamageTypeTags.IS_FREEZING) && blaze.getHealth() <= 0) {
            blaze.getPersistentData().read("LastPlayerAttacker", UUIDUtil.CODEC)
                    .map(level::getPlayerByUUID)
                    .ifPresent(p -> ModAdvancements.grantCriterion((ServerPlayer) p, "freeze_blaze"));
        }
    }

    @SubscribeEvent
    public static void grantInstrumentAdvancements(LivingEntityUseItemEvent.Start event) {
        ItemStack stack = event.getItem();
        if (event.getEntity() instanceof ServerPlayer player
                && (stack.is(Items.GOAT_HORN) || stack.is(ModItems.COPPER_HORN) || stack.is(ModItems.COPPER_TRUMPET))) {
            ModAdvancements.grantCriterion(player, stack.getItem());
            InstrumentComponent instrument = stack.get(DataComponents.INSTRUMENT);
            if (instrument != null) {
                instrument.instrument().unwrapKey()
                        .ifPresent(k -> ModAdvancements.grantCriterion(player, k.identifier().toString()));
            }
        }
    }

    @SubscribeEvent
    public static void goatHornTeleportTamedHorseToPlayer(LivingEntityUseItemEvent.Start event) {
        if (event.getItem().is(Items.GOAT_HORN) && event.getEntity() instanceof ServerPlayer player) {
            UUID playerId = player.getUUID();
            Vec3 playerPos = player.position();
            player.level().getEntitiesOfClass(
                            AbstractHorse.class,
                            player.getBoundingBox().inflate(64),
                            h -> {
                                Entity owner = h.getOwner();
                                return owner != null
                                        && owner.getUUID().equals(playerId)
                                        && h.distanceToSqr(playerPos) > 16;
                            })
                    .stream()
                    .min(Comparator.comparingDouble(h -> h.distanceToSqr(playerPos)))
                    .ifPresent(h -> {
                        if (teleportToAroundBlockPos(h, player.blockPosition())) {
                            ModAdvancements.grantCriterion(player, "call_horse");
                        }
                    });
        }
    }


    @SubscribeEvent
    public static void naturalifyAncientDebris(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        BlockPos pos = event.getPos();
        Level level = event.getLevel();
        if (stack.is(Items.BASALT) && level.getBlockState(pos).is(Blocks.ANCIENT_DEBRIS)) {
            stack.shrink(1);
            level.setBlockAndUpdate(pos, ModBlocks.NATURAL_ANCIENT_DEBRIS.get().defaultBlockState());
            if (level instanceof ServerLevel) {
                SoundHelper.sound(SoundEvents.BASALT.placeSound().orElseThrow().value()).at(pos).play(level);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }


    @SubscribeEvent
    public static void travelBetweenBeacons(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        if (player.isSpectator() || player.isSecondaryUseActive()
                || !ModConfig.Progression.End.BeaconTravel.ENABLED.getAsBoolean()
                || !event.getItemStack().is(ModBlocks.VOID_GLASS_BLOCK.asItem())
                || !(event.getLevel().getBlockEntity(pos) instanceof BeaconBlockEntity beacon)) return;

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        if (!((ModUtils.BeaconAccessor) beacon).eomc$isMaxLevel()) {
            player.sendOverlayMessage(Component.translatable("tooltip.essenceofminecraft.beacon.low_level"));
            return;
        }

        BeaconCodesSaveData.getTravelPos(level, pos, beacon)
                .ifLeft(problem -> player.sendOverlayMessage(Component.translatable(
                        "tooltip.essenceofminecraft.beacon." + problem)))
                .ifRight(destination -> {
                    ServerLevel serverLevel = level.getServer().getLevel(destination.dimension());
                    BlockPos beaconPos = destination.pos();
                    Vec3 target = RespawnAnchorBlock.findStandUpPosition(EntityTypes.PLAYER, serverLevel, beaconPos)
                            .orElseGet(() -> Vec3.atBottomCenterOf(serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, beaconPos)));
                    fancyTeleport(player, target, serverLevel, ModSounds.BEACON_TRAVEL.get());
                    if (ModConfig.Progression.End.BeaconTravel.CONSUME_GLASS.getAsBoolean()) {
                        event.getItemStack().shrink(1);
                    }
                    if (player instanceof ServerPlayer p) {
                        ModAdvancements.grantCriterion(p, "beacon_travel");
                    }
                });
    }


    @SubscribeEvent
    public static void scaleFallDamageWithGravity(LivingFallEvent event) {
        event.setDamageMultiplier((float) (event.getDamageMultiplier()
                * getGravityMultiplier(event.getEntity().level())));
    }


    @SubscribeEvent
    public static void applyExtraWandeberriesFood(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player && event.getItem().is(ModItems.WANDERBERRIES))) return;
        long distance = getDistanceFromSpawnPoint(player);
        if (distance <= 0) return;
        double scale = (double) distance / ModConfig.Progression.Homesteading.WANDERBERRIES_DISTANCE.getAsInt();
        int hunger = intRound(scale * (ModConfig.Progression.Homesteading.WANDERBERRIES_HUNGER.getAsInt()
                - WANDERBERRIES_BASE_HUNGER));
        double saturation = scale * (ModConfig.Progression.Homesteading.WANDERBERRIES_SATURATION.getAsDouble()
                - WANDERBERRIES_BASE_SATURATION);
        player.getFoodData().eat(new FoodProperties(hunger, (float) saturation, false));
    }


    @SubscribeEvent
    public static void applyCheeseEffect(LivingEntityUseItemEvent.Finish event) {
        if (event.getItem().is(ModItems.CHEESE_SLICE)) {
            ModUtils.eatCheese(event.getEntity());
        }
    }



    @SubscribeEvent
    public static void happyGhastFollowForcedTarget(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof HappyGhast ghast) || ghast.getPassengers().isEmpty()) return;

        Optional<Vec3> forcedTarget = ghast.getData(ModDataAttachments.FORCED_TARGET);

        if (ghast.tickCount % 100 == 0 || forcedTarget.map(vec3 -> ghast.distanceToSqr(vec3) < 64).orElse(false)) {
            forcedTarget = ModUtils.extractTargetPosFromItem(ghast)
                    .flatMap(b -> Optional.of(Vec3.atCenterOf(b)));
            ghast.setData(ModDataAttachments.FORCED_TARGET, forcedTarget);
        }

        forcedTarget.ifPresent(target -> ghast.getMoveControl().setWantedPosition(target.x, target.y, target.z, 1.0));
    }


    @SubscribeEvent
    public static void grantPlaytimeAdvancements(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        long gameTime = level.getGameTime();
        if (gameTime % 24000 != 0) return;
        String criterion;
        if (gameTime >= 24000_000) {
            criterion = "survive_1000_days";
        } else if (gameTime >= 24000_00) {
            criterion = "survive_100_days";
        } else {
            return;
        }
        level.players().forEach(p -> ModAdvancements.grantCriterion(p, criterion));
    }

    @SubscribeEvent
    public static void removeChestWithShears(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!(event.getTarget() instanceof AbstractChestedHorse carrier && carrier.hasChest()
                && stack.is(Items.SHEARS))) return;
        carrier.setChest(false);
        if (carrier.level() instanceof ServerLevel level) {
            Containers.dropContents(level, carrier, carrier.getInventory());
            carrier.drop(new ItemStack(Items.CHEST), true, Prediction.SERVER_ONLY);
            SoundHelper.sound(SoundEvents.SHEARS_SNIP).sourceEntity(carrier).play(level);
            stack.hurtAndBreak(1, event.getEntity(), event.getHand());
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void addCrashOnRushEnd(MobEffectEvent.Expired event) {
        MobEffectInstance instance = event.getEffectInstance();
        if (instance.getEffect().value() instanceof RushOrCrashEffect rush && rush.isX()) {
            LivingEntity entity = event.getEntity();
            entity.addEffect(new MobEffectInstance(ModEffects.CRASH, 600, instance.getAmplifier()), entity);
        }
    }


    @SubscribeEvent
    public static void xEffectAndYEffectIncompatible(MobEffectEvent.Applicable event) {
        if (!(event.getEffectInstance().getEffect().value() instanceof XorYEffect newEffect)) return;
        if (event.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY) return;
        Class<? extends XorYEffect> clazz = newEffect.getClass();
        boolean isX = newEffect.isX();
        for (MobEffectInstance instance : event.getEntity().getActiveEffects()) {
            if (instance.getEffect().value() instanceof XorYEffect existing
                    && existing.getClass() == clazz
                    && existing.isX() != isX) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void purityAndCorruptionImmunities(MobEffectEvent.Applicable event) {
        MobEffect effect = event.getEffectInstance().getEffect().value();
        if (effect instanceof PurityOrCorruptionEffect) return;

        boolean blocked = switch (effect.getCategory()) {
            case HARMFUL -> event.getEntity().hasEffect(ModEffects.PURITY);
            case BENEFICIAL -> event.getEntity().hasEffect(ModEffects.CORRUPTION);
            case NEUTRAL -> false;
        };

        if (blocked) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void frailtyDamageIncrease(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypeTags.BYPASSES_RESISTANCE)
                || !(event.getEntity().getEffect(ModEffects.FRAILTY) instanceof MobEffectInstance frailty)) return;
        double multiplier = 1.0 + (frailty.getAmplifier() + 1) * 0.2;
        event.setAmount((float) (event.getAmount() * multiplier));

    }


    @SubscribeEvent
    public static void noDoubleUndead(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect().value() instanceof UndeadEffect
                && event.getEntity().is(EntityTypeTags.UNDEAD)
                && !event.getEntity().hasEffect(ModEffects.UNDEAD)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void framingGoBackInInventory(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player player && event.getState().is(ModBlocks.FRAMING))) return;
        Inventory inventory = player.getInventory();
        event.getDrops().removeIf(drop -> {
            ItemStack stack = drop.getItem();
            inventory.add(stack);
            return stack.isEmpty();
        });
    }

    @SubscribeEvent
    public static void noDropPersistentItems(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        event.getDrops().removeIf(e -> EnchantmentUtils.persistsOnDeath(e.getItem()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void storePersistedItems(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof Player player)) return;
        PersistedItems.createAndStore(player);
    }

    @SubscribeEvent
    public static void applyPersistedItems(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered()) return;
        PersistedItems.applyAndRemove(event.getEntity());
    }



    public static void scheduleAction(Level level, int delay, Runnable action) {
        if (!(level.getServer() instanceof MinecraftServer server)) {
            return;
        }
        if (delay > 0) {
            SCHEDULE.offer(new ScheduledAction(server.getTickCount() + delay, action));
        } else {
            action.run();
        }
    }

    private static void addInnateEnchant(ModifyDefaultComponentsEvent event, List<Item> targets, ResourceKey<Enchantment> enchantment, int level) {
        targets.forEach(item ->
                event.modify(item, (components, context, i) -> components.set(ModDataComponents.INNATE_ENCHANTMENT.get(),
                        new InnateEnchantment(enchantment, level)))
        );
    }

    private record ScheduledAction(long tick, Runnable action) {
    }


}