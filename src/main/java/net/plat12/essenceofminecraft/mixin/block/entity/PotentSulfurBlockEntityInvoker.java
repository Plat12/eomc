package net.plat12.essenceofminecraft.mixin.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.PotentSulfurBlockEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PotentSulfurBlockEntity.class)
public interface PotentSulfurBlockEntityInvoker {

    @Invoker("findNoxiousGasSourceBlock")
    static @Nullable BlockPos eomc$findWaterSurface(Level level, BlockPos origin) {
        throw new AssertionError();
    }
}
