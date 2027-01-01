package net.plat12.essenceofminecraft.mixin.client;


import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.plat12.essenceofminecraft.item.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Definition(id = "orb", type = ExperienceOrb.class)
    @Expression("? instanceof orb")
    @ModifyExpressionValue(
            method = "handleTakeItemEntity",
            at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 0)
    )
    private boolean eomc$playXpSoundForEssence(boolean original, @Local(name = "from") Entity from) {
        return original
                || (from instanceof ItemEntity itemEntity && itemEntity.getItem().is(ModItems.MYSTIC_ESSENCE));
    }
}