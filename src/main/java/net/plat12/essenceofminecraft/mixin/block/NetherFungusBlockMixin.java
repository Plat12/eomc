package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.NetherFungusBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.plat12.essenceofminecraft.worldgen.ModConfiguredFeatures;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(NetherFungusBlock.class)
public class NetherFungusBlockMixin {

    @Final
    @Shadow
    private static VoxelShape SHAPE;

    @Final
    @Shadow
    private Block requiredBlock;

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void eomc$offsetShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        cir.setReturnValue(SHAPE.move(state.getOffset(pos)));
        cir.cancel();
    }

    @Inject(method = "performBonemeal", at = @At("HEAD"), cancellable = true)
    private void eomc$growMegaFungus(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source, CallbackInfo ci) {
        for (int corner = 0; corner < 4; corner++) {
            BlockPos origin = pos.offset(-(corner % 2), 0, -(corner / 2));
            List<BlockPos> fungi = List.of(origin, origin.east(), origin.south(), origin.south().east());
            if (!fungi.stream().allMatch(p -> level.getBlockState(p).is(state.getBlock()) && level.getBlockState(p.below()).is(this.requiredBlock))) {
                continue;
            }

            Holder<Feature> megaFungus = level.registryAccess().lookupOrThrow(Registries.FEATURE)
                    .getOrThrow(state.is(Blocks.CRIMSON_FUNGUS) ? ModConfiguredFeatures.MEGA_CRIMSON_FUNGUS_KEY : ModConfiguredFeatures.MEGA_WARPED_FUNGUS_KEY);
            BlockGrowFeatureEvent event = EventHooks.fireBlockGrowFeature(level, random, pos, megaFungus);
            ci.cancel();
            if (event.isCanceled() || event.getFeature() == null) return;

            fungi.forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), 260));
            if (!event.getFeature().value().place(level, level.getChunkSource().getGenerator(), random, origin)) {
                fungi.forEach(p -> level.setBlock(p, state, 260));
            }
            return;
        }
    }
}
