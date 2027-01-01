package net.plat12.essenceofminecraft.mixin.item;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.CompassAngleState;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import javax.annotation.Nullable;
import net.plat12.essenceofminecraft.util.ClientUtils;

@Mixin(CompassAngleState.class)
public class CompassAngleStateMixin {

    @Shadow
    @Final
    private CompassAngleState.CompassTarget compassTarget;

    @ModifyVariable(
            method = "calculate",
            at = @At(value = "STORE", ordinal = 0),
            ordinal = 0
    )
    private GlobalPos eomc$pointNorth(GlobalPos original, ItemStack stack, ClientLevel level, int seed, @Nullable ItemOwner entity) {
        if (this.compassTarget == CompassAngleState.CompassTarget.SPAWN) {
            return ClientUtils.getNorth(level, entity);
        }
        return original;
    }
}