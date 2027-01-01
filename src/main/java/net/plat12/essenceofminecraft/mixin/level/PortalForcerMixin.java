package net.plat12.essenceofminecraft.mixin.level;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.PortalForcer;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PortalForcer.class)
public class PortalForcerMixin {

    @Redirect(
            method = "createPortal",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/block/Blocks;OBSIDIAN:Lnet/minecraft/world/level/block/Block;",
                    opcode = Opcodes.GETSTATIC)
    )
    private Block eomc$useCryingObsidian() {
        return ModConfig.World.CRYING_OBSIDIAN_PORTALS.getAsBoolean() ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN;
    }
}