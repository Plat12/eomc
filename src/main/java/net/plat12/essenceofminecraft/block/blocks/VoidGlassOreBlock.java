package net.plat12.essenceofminecraft.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;

import static net.plat12.essenceofminecraft.util.ModUtils.angerEndermenInRadius;

public class VoidGlassOreBlock extends Block {

    public static final BooleanProperty UNSTABLE = BooleanProperty.create("unstable");
    public static final int UNSTABLE_LIFETIME_MINUTES = 7;
    public static final double DECAY_CHANCE = ModUtils.RANDOM_TICK_INTERVAL_SECONDS / (UNSTABLE_LIFETIME_MINUTES * 60);
    public static final double ANGER_CHANCE = 0.25;
    public static final double CURSE_CHANCE = 0.05;
    public static final int CURSE_DURATION = 1200;

    public VoidGlassOreBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(UNSTABLE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(UNSTABLE));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(UNSTABLE);
    }

    public static void angerEndermen(Player player) {
        int radius = ModConfig.Progression.End.Endermen.ANGER_RADIUS.getAsInt();
        if (radius <= 0) return;
        angerEndermenInRadius(player, radius, 20 * ModConfig.Progression.End.Endermen.ANGER_SECONDS.getAsInt());
    }

    public static boolean isAirborneOre(Entity entity) {
        return entity instanceof FallingBlockEntity block && !block.isRemoved()
                && block.getBlockState().is(ModBlocks.VOID_GLASS_ORE)
                && block.getBlockState().getValue(UNSTABLE);
    }

    public static void shatterAirborneOre(ServerLevel level, Entity ore) {
        RandomSource random = level.getRandom();
        Vec3 center = ore.getBoundingBox().getCenter();
        SoundHelper.sound(ModSounds.VOID_GLASS_BREAK).at(center).withVolume(2.0f).withPitch(1.0f, 1.5f).play(level, random);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.VOID_GLASS_ORE.get().defaultBlockState()),
                center.x, center.y, center.z, 40, 0.3, 0.3, 0.3, 0.1);
        popResource(level, ore.blockPosition(), new ItemStack(ModItems.VOID_GLASS_SHARD.get(),
                random.nextIntBetweenInclusive(3, 5)));
        ore.discard();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.isClientSide() || random.nextDouble() > DECAY_CHANCE) return;
        SoundHelper.sound(ModSounds.VOID_GLASS_DECAY).at(pos).withVolume(2.0f).withPitch(0.7f, 1.5f)
                .play(level, random);
        level.setBlockAndUpdate(pos, Blocks.END_STONE.defaultBlockState());
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid) {
        if (level.isClientSide() || !state.getValue(UNSTABLE))
            return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
        RandomSource random = level.getRandom();
        if (random.nextDouble() < ANGER_CHANCE) {
            angerEndermen(player);
        }
        if (random.nextDouble() < CURSE_CHANCE) {
            player.setData(ModDataAttachments.ENDERMAN_CURSE,
                    Math.max(player.getData(ModDataAttachments.ENDERMAN_CURSE), level.getGameTime()) + CURSE_DURATION);
        }
        return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
    }
}
