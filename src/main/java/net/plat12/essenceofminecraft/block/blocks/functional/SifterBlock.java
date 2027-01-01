package net.plat12.essenceofminecraft.block.blocks.functional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.data.gen.datamap.ModDataMaps;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;

import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class SifterBlock extends Block {

    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 14);
    public static final VoxelShape BASE = Shapes.or(
            Shapes.box(0, 0, 0, 1, 0.125, 1),
            Shapes.box(0, 0.125, 0, 1, 1, 0.125),
            Shapes.box(0, 0.125, 0.875, 1, 1, 1),
            Shapes.box(0, 0.125, 0.125, 0.125, 1, 0.875),
            Shapes.box(0.875, 0.125, 0.125, 1, 1, 0.875));


    public SifterBlock(Properties p) {
        super(p);
        this.registerDefaultState(defaultBlockState().setValue(LEVEL, 0));
    }

    private static void fillParticles(Level level, BlockPos pos, ParticleOptions particle) {
        Vec3 origin = Vec3.atLowerCornerOf(pos).add(1 / 16D, 15 / 16D, 1 / 16D);
        RandomSource random = level.getRandom();
        for (int i = 0; i < random.nextIntBetweenInclusive(4, 10); i++) {
            double x = origin.x + doubleInRange(0D, 12 / 16D, random);
            double z = origin.z + doubleInRange(0D, 12 / 16D, random);
            addParticle(level, particle, x, origin.y, z, doubleInRange(-0.015D, 0.015, random),
                    doubleInRange(-0.03D, 0.03, random),
                    doubleInRange(-0.015D, 0.015, random));

        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(LEVEL));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {


        double fillChance = ModDataMaps.getSifterFillChance(stack);
        boolean siftable = fillChance > 0;

        if (level.isClientSide()) {
            return siftable || state.getValue(LEVEL) == 14 ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        if (siftable) {
            fillParticles(level, pos, new ItemParticleOption(ParticleTypes.ITEM, templateOf(stack)));
        }

        int currentLevel = state.getValue(LEVEL);

        if (currentLevel >= 14 || !siftable) {
            return this.useWithoutItem(state, level, pos, player, hitResult);
        }

        stack.consume(1, player);

        if (level.getRandom().nextDouble() < fillChance) {
            int newLevel = currentLevel + 1;
            level.setBlockAndUpdate(pos, state.setValue(LEVEL, newLevel));

            if (newLevel == 14) {
                SoundHelper.sound(ModSounds.SIFTER_COMPLETE).at(pos).withPitch(0.8f, 1.4f).play(level);
            } else {
                SoundHelper.sound(ModSounds.SIFTER_SUCCESS).at(pos).withPitch(0.8f, 1.4f).play(level);
                SoundHelper.sound(ModSounds.SIFTER_GRAVEL).at(pos).withPitch(1.0f, 1.6f).play(level);
                fillParticles(level, pos, ParticleTypes.HAPPY_VILLAGER);
            }
        } else {
            SoundHelper.sound(ModSounds.SIFTER_FAIL).at(pos).withPitch(0.7f, 1.5f).play(level);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(LEVEL) == 14) {
            popResourceFromFace(level, pos, Direction.UP, new ItemStack(ModItems.ORE_NODULE.get()));
            level.setBlockAndUpdate(pos, state.setValue(LEVEL, 0));
            SoundHelper.sound(SoundEvents.ITEM_PICKUP).at(pos).withPitch(0.6f, 0.85f).serverOnly().play(level);
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (!movedByPiston && state.getValue(LEVEL) == 14) {
            popResourceFromFace(level, pos, Direction.UP, new ItemStack(ModItems.ORE_NODULE.get()));
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int fillLevel = state.getValue(LEVEL);
        if (fillLevel == 14) return Shapes.block();
        if (fillLevel == 0) return BASE;
        VoxelShape contents = Block.box(2, 2, 2, 14, 2 + fillLevel, 14);
        return Shapes.or(BASE, contents);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.getShape(state, level, pos, context);
    }
}
