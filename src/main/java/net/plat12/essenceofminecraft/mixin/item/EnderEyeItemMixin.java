package net.plat12.essenceofminecraft.mixin.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Mixin(EnderEyeItem.class)
public class EnderEyeItemMixin {


    @Redirect(
            method = "use",
            at = @At(
                    value = "INVOKE",
                    target =
                            "Lnet/minecraft/server/level/ServerLevel;findNearestMapStructure(Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)Lnet/minecraft/core/BlockPos;"
            )
    )
    private BlockPos eomc$targetEndCenter(ServerLevel instance, TagKey<Structure> structureTag, BlockPos pos, int radius, boolean skipKnown) {
        return instance.dimension()
                == Level.END ? new BlockPos(0, 100, 0)
                : instance.findNearestMapStructure(structureTag, pos, radius, skipKnown);
    }


}