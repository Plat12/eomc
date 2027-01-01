package net.plat12.essenceofminecraft.mixin.level;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.state.BlockState;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BiConsumer;

@Mixin(ServerExplosion.class)
public class ServerExplosionMixin implements ModUtils.DroplessExplosion {

    @Unique
    private boolean eomc$noDrops;

    @Override
    public void eomc$setNoDrops(boolean noDrops) {
        this.eomc$noDrops = noDrops;
    }

    @Override
    public boolean eomc$hasNoDrops() {
        return eomc$noDrops;
    }

    @WrapOperation(method = "interactWithBlocks", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;onExplosionHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Explosion;Ljava/util/function/BiConsumer;)V"))
    private void eomc$discardDrops(BlockState blockState, ServerLevel level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> originalConsumer, Operation<Void> original) {
        BiConsumer<ItemStack, BlockPos> consumer = this.eomc$noDrops ?
                (stack, blockPos) -> {
                } :
                originalConsumer;

        original.call(blockState, level, pos, explosion, consumer);
    }

}