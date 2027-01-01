package net.plat12.essenceofminecraft.block.blocks.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.particle.ModParticles;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;
import net.plat12.essenceofminecraft.util.misc.FireflySwarmManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.block.blocks.functional.EmptyFireflyJarBlock.OPEN;


public class FireflyJarBlock extends Block {
    public static final EnumProperty<FireflyVariant> VARIANT = EnumProperty.create("variant", FireflyVariant.class);
    private static final VoxelShape CLOSED_AABB = Block.box(4, 0, 4, 12, 16, 12);
    private static final int MAX_ACTIVE_FIREFLIES = 50;
    private static final int SPAWN_RADIUS = 8;
    private static final int RELEASE_INTERVAL = 100;
    private static final int MIN_GROUP_SIZE = 2;
    private static final int MAX_GROUP_SIZE = 6;


    public FireflyJarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(VARIANT, FireflyVariant.NORMAL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CLOSED_AABB;
    }

    private static Optional<Vec3> findReleasePos(ServerLevel level, BlockPos jarPos, FireflyVariant variant, RandomSource random) {
        for (int attempt = 0; attempt < 5; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = Math.sqrt(random.nextDouble()) * SPAWN_RADIUS;
            Vec3 pos = Vec3.atCenterOf(jarPos).add(
                    Math.cos(angle) * distance, random.nextDouble() * 4, Math.sin(angle) * distance);
            if (canReleaseAt(level, BlockPos.containing(pos), variant)) return Optional.of(pos);
        }
        return Optional.empty();
    }

    private static boolean canReleaseAt(ServerLevel level, BlockPos pos, FireflyVariant variant) {
        boolean suitable = level.canSeeSky(pos)
                ? FireflySwarmManager.isNightAndDry(level)
                : FireflySwarmManager.livesInCaves(variant) || !level.dimensionType().hasSkyLight();
        return suitable && FireflySwarmManager.hasOpenSpace(level, pos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        level.setBlockAndUpdate(pos, ModBlocks.EMPTY_FIREFLY_JAR.get().defaultBlockState().setValue(OPEN, true));
        Vec3 spawnPos = Vec3.atCenterOf(pos).add(0, 1, 0);
        if (level instanceof ServerLevel serverLevel) {
            FireflySwarmManager.spawnSwarm(serverLevel, spawnPos, state.getValue(VARIANT), 20, 0.4f, false);
        }
        SoundHelper.sound(ModSounds.FIREFLY_JAR_RELEASE).at(pos).withPitch(1.1f).serverOnly().play(level);

        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(30) == 0) {
            SoundHelper.sound(SoundEvents.FIREFLY_BUSH_IDLE).at(pos).withSource(SoundSource.AMBIENT).withVolume(0.1f)
                    .withPitch(0.3f, 0.8f).play(level, random);
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, RELEASE_INTERVAL);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, RELEASE_INTERVAL);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, RELEASE_INTERVAL);
        Vec3 center = Vec3.atCenterOf(pos);
        if (!level.hasNearbyAlivePlayer(center.x, center.y, center.z, FireflySwarmManager.VIEW_RANGE)) return;

        double emptiness = 1 - (double) FireflySwarmManager.countNear(level, center, 25) / MAX_ACTIVE_FIREFLIES;
        if (random.nextDouble() >= emptiness) return;
        FireflyVariant variant = state.getValue(VARIANT);
        findReleasePos(level, pos, variant, random).ifPresent(releasePos -> FireflySwarmManager.spawnSwarm(level, releasePos, variant,
                random.nextIntBetweenInclusive(MIN_GROUP_SIZE, MAX_GROUP_SIZE), 2, true));
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean flag, Player player) {
        return switch (state.getValue(VARIANT)) {
            case NORMAL -> new ItemStack(ModItems.FIREFLY_JAR.get());
            case LUSH -> new ItemStack(ModItems.FIREFLY_JAR_LUSH.get());
            case SCULK -> new ItemStack(ModItems.FIREFLY_JAR_SCULK.get());
            case PALE -> new ItemStack(ModItems.FIREFLY_JAR_PALE.get());
            case CRIMSON -> new ItemStack(ModItems.FIREFLY_JAR_CRIMSON.get());
            case WARPED -> new ItemStack(ModItems.FIREFLY_JAR_WARPED.get());
            case SOUL -> new ItemStack(ModItems.FIREFLY_JAR_SOUL.get());
            case END -> new ItemStack(ModItems.FIREFLY_JAR_END.get());
            case MUSHROOM -> new ItemStack(ModItems.FIREFLY_JAR_MUSHROOM.get());
        };
    }

    public enum FireflyVariant implements AutoStringRepresentable {
        NORMAL(null, ModParticles.FIREFLY),
        LUSH(Biomes.LUSH_CAVES, ModParticles.LUSH_FIREFLY),
        SCULK(Biomes.DEEP_DARK, ModParticles.SCULK_FIREFLY),
        PALE(Biomes.PALE_GARDEN, ModParticles.PALE_FIREFLY),
        CRIMSON(Biomes.CRIMSON_FOREST, ModParticles.CRIMSON_FIREFLY),
        WARPED(Biomes.WARPED_FOREST, ModParticles.WARPED_FIREFLY),
        SOUL(Biomes.SOUL_SAND_VALLEY, ModParticles.SOUL_FIREFLY),
        END(Biomes.END_HIGHLANDS, ModParticles.END_FIREFLY),
        MUSHROOM(Biomes.MUSHROOM_FIELDS, ModParticles.MUSHROOM_FIREFLY);

        private static final Map<ResourceKey<Biome>, FireflyVariant> BIOME_TO_VARIANT = new HashMap<>();

        static {
            for (FireflyVariant variant : values()) {
                if (variant.biomeKey != null) {
                    BIOME_TO_VARIANT.put(variant.biomeKey, variant);
                }
            }
        }

        private final ResourceKey<Biome> biomeKey;
        private final Supplier<SimpleParticleType> particleSupplier;

        FireflyVariant(ResourceKey<Biome> biomeKey, Supplier<SimpleParticleType> particleSupplier) {
            this.biomeKey = biomeKey;
            this.particleSupplier = particleSupplier;
        }

        public static FireflyVariant byBiome(ResourceKey<Biome> biomeKey) {
            return BIOME_TO_VARIANT.getOrDefault(biomeKey, NORMAL);
        }

        public ResourceKey<Biome> getBiome() {
            return biomeKey;
        }

        public SimpleParticleType getFirefly() {
            return particleSupplier.get();
        }
    }


}
