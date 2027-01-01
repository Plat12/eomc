package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.gui.menu.FletchingMenu;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

import static net.plat12.essenceofminecraft.util.DynamicVegetationUtils.*;
import static net.plat12.essenceofminecraft.util.ModUtils.tryCreateSalt;

@Mixin(BlockBehaviour.class)
public class BlockBehaviourMixin {

    @Unique
    private static Set<Block> eomc$copperGrates = null;

    private static Set<Block> eomc$getCopperGrates() {
        if (eomc$copperGrates == null) {
            eomc$copperGrates = Set.of(
                    Blocks.COPPER_GRATE.weathering().unaffected(),
                    Blocks.COPPER_GRATE.weathering().exposed(),
                    Blocks.COPPER_GRATE.weathering().weathered(),
                    Blocks.COPPER_GRATE.weathering().oxidized(),
                    Blocks.COPPER_GRATE.waxed().unaffected(),
                    Blocks.COPPER_GRATE.waxed().exposed(),
                    Blocks.COPPER_GRATE.waxed().weathered(),
                    Blocks.COPPER_GRATE.waxed().oxidized()
            );
        }
        return eomc$copperGrates;
    }


    @Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
    protected void eomc$enableRandomTicks(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        Block block = state.getBlock();
        if (block instanceof GrassBlock
                || block == Blocks.PODZOL
                || block.equals(Blocks.CRIMSON_STEM)
                || block.equals(Blocks.WARPED_STEM)
                || block.equals(Blocks.WATER_CAULDRON)
                || block == Blocks.PALE_MOSS_BLOCK
                || MOSSY_BLOCK_MAP.containsKey(block)
                || MOSSY_BLOCK_MAP.containsValue(block)) {
            cir.setReturnValue(true);
        }
    }


    @Inject(method = "randomTick", at = @At("HEAD"))
    protected void eomc$growOnRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        Block block = state.getBlock();
        if ((block == Blocks.PODZOL)) {
            tryGrowVegetation(level, pos);
        } else if (block == Blocks.CRIMSON_STEM || block == Blocks.WARPED_STEM) {
            tryGrowNetherShelfFungus(level, pos, block == Blocks.CRIMSON_STEM);
        } else if (block == Blocks.WATER_CAULDRON) {
            tryCreateSalt(state, level, pos, random);
        } else if (block == Blocks.PALE_MOSS_BLOCK) {
            trySpreadPaleMoss(level, pos);
        } else if (MOSSY_BLOCK_MAP.containsKey(block) || MOSSY_BLOCK_MAP.containsValue(block)) {
            tryOvergrowStone(level, pos, state);
        }

    }

    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    public void eomc$passThroughCopperGrates(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if (eomc$getCopperGrates().contains(state.getBlock())
                && context instanceof EntityCollisionContext eContext) {
            Entity entity = eContext.getEntity();
            if (entity != null
                    && ModConfig.SPEC.isLoaded() && ModConfig.World.COPPER_GRATE_PASS_THROUGH.getAsBoolean() &&
                    (entity instanceof ItemEntity
                            || entity instanceof Breeze
                            || entity instanceof WindCharge
                            || entity.getBoundingBox().getSize() <= 0.25)) {
                cir.setReturnValue(Shapes.empty());
            }

        }

    }

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    public void eomc$openCampfireOrFletchingTable(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (state.getBlock() instanceof CampfireBlock) {
            if (!ModConfig.World.Campfires.RESPAWN.getAsBoolean()) return;
            cir.setReturnValue(ModUtils.campfireRightClickEmpty(state, level, pos, player));
        } else if (state.is(Blocks.FLETCHING_TABLE)) {
            FletchingMenu.openMenu(player, level, pos);
            cir.setReturnValue(InteractionResult.SUCCESS);
        }

    }


}


