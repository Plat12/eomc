package net.plat12.essenceofminecraft.mixin.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.DifficultyInstance;
import net.plat12.essenceofminecraft.util.misc.CustomDifficultyInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionMixin {

    @Shadow
    public abstract boolean hasChunk(int chunkX, int chunkZ);

    @Shadow
    public abstract ServerLevel getLevel();

    @Inject(
            method = "getCurrentDifficultyAt",
            at = @At("HEAD"),
            cancellable = true
    )
    private void eomc$useCustomDifficulty(BlockPos pos, CallbackInfoReturnable<DifficultyInstance> cir) {
        if (!this.hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))) {
            throw new RuntimeException("We are asking a region for a chunk out of bound");
        } else {
            cir.setReturnValue(CustomDifficultyInstance.at(this.getLevel(), pos, true));
        }
    }
}
