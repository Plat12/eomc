package net.plat12.essenceofminecraft.mixin.level;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Predicate;

@Mixin(PortalShape.class)
public class PortalShapeMixin {

    @Redirect(
            method = {
                    "getDistanceUntilEdgeAboveFrame",
                    "hasTopFrame",
                    "getDistanceUntilTop"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z"
            )
    )
    private static boolean eomc$requireCryingObsidianFrame(
            Predicate<BlockState> predicate,
            Object state
    ) {
        if (!ModConfig.World.CRYING_OBSIDIAN_PORTALS.getAsBoolean()) return predicate.test((BlockState) state);
        BlockState frame = (BlockState) state;
        return !frame.is(Blocks.OBSIDIAN) && (predicate.test(frame) || frame.is(Blocks.CRYING_OBSIDIAN));
    }
}
