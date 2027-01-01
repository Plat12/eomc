package net.plat12.essenceofminecraft.block.blocks.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import static net.plat12.essenceofminecraft.util.ModUtils.isFireflyLiked;

public class EmptyFireflyJarBlock extends Block {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape CLOSED_AABB = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape OPEN_AABB = Block.box(4, 0, 4, 12, 13, 12);
    private static final float BASE_CAPTURE_CHANCE = 0.06f;

    public EmptyFireflyJarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(OPEN, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? OPEN_AABB : CLOSED_AABB;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        boolean isOpen = state.getValue(OPEN);
        level.setBlockAndUpdate(pos, state.setValue(OPEN, !isOpen));
        SoundHelper.sound(isOpen ? ModSounds.FIREFLY_JAR_CLOSE : ModSounds.FIREFLY_JAR_OPEN).at(pos).withVolume(0.3f).withPitch(isOpen ? 0.9f : 1.1f)
                .serverOnly().play(level);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ResourceKey<Biome> biomeKey = level.getBiome(pos).key();
        boolean overrideLightChecks = ModUtils.FIREFLY_LIGHT_OVERRIDE_BIOMES.contains(biomeKey);
        if (state.getValue(OPEN) && (
                (overrideLightChecks
                        || !(level.dimension() == Level.OVERWORLD && !level.isDarkOutside()) && !level.isRaining()))) {
            if (level.getBrightness(LightLayer.SKY, pos) > 5 || overrideLightChecks) {
                int emptyBlocks = 0;
                for (BlockPos nearbyPos : BlockPos.betweenClosed(
                        pos.offset(-1, -1, -1),
                        pos.offset(1, 1, 1))) {
                    if (level.getBlockState(nearbyPos).getCollisionShape(level, nearbyPos).isEmpty()) {
                        emptyBlocks++;
                    }
                }
                boolean inLikedBiome = overrideLightChecks || isFireflyLiked(level, biomeKey);
                float chance = inLikedBiome ? BASE_CAPTURE_CHANCE * 3f : BASE_CAPTURE_CHANCE;
                if (emptyBlocks >= 13 && random.nextFloat() < chance) {
                    level.setBlockAndUpdate(pos, ModBlocks.FIREFLY_JAR.get().defaultBlockState().setValue(FireflyJarBlock.VARIANT, FireflyJarBlock.FireflyVariant.byBiome(biomeKey)));

                    SoundHelper.sound(ModSounds.FIREFLY_JAR_CATCH).at(pos).withVolume(0.75f).withPitch(1.5f).play(level);

                }
            }
        }
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(OPEN);
    }
}
