package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import static net.plat12.essenceofminecraft.util.ModUtils.getTotalLight;

public class CheeseCauldronBlock extends AbstractCauldronBlock {

    private static final CauldronInteraction.Dispatcher INTERACTIONS = buildInteractions();
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    public CheeseCauldronBlock(Properties properties) {
        super(properties, INTERACTIONS);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    private static CauldronInteraction.Dispatcher buildInteractions() {
        CauldronInteraction.Dispatcher result = new CauldronInteraction.Dispatcher();
        result.put(Tags.Items.BUCKETS_EMPTY, (state, level, pos, player, hand, stack) ->
                CauldronInteractions.fillBucket(state, level, pos, player, hand, stack, new ItemStack(Items.MILK_BUCKET),
                        s -> s.getValue(AGE) == 0, SoundEvents.BUCKET_FILL));
        return result;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }


    @Override
    public boolean isFull(BlockState blockState) {
        return true;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < MAX_AGE;
    }

    private static double getAgingChance(double daysToComplete) {
        return (ModUtils.RANDOM_TICK_INTERVAL_TICKS * MAX_AGE) / (daysToComplete * 24000);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age >= MAX_AGE || random.nextDouble() >
                Mth.lerp(getTotalLight(level, pos.above()) / 15D,
                        getAgingChance(ModConfig.Progression.Homesteading.MIN_CHEESE_DAYS.getAsDouble()),
                        getAgingChance(ModConfig.Progression.Homesteading.MAX_CHEESE_DAYS.getAsDouble()))) return;
        level.setBlockAndUpdate(pos, state.setValue(AGE, age + 1));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(AGE) == MAX_AGE) {
            if (level instanceof ServerLevel) {
                level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                popResourceFromFace(level, pos, Direction.UP, new ItemStack(ModBlocks.CHEESE));
                SoundHelper.sound(SoundEvents.ITEM_PICKUP).at(pos).play(level);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        return new ItemStack(Items.CAULDRON);
    }
}
