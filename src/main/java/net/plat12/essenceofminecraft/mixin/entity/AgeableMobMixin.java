package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AgeableMob.class)
public abstract class AgeableMobMixin {

    @Shadow
    public abstract boolean isBaby();

    @ModifyVariable(method = "setAge", at = @At("HEAD"), argsOnly = true, name = "newAge")
    private int eomc$requireGrassToGrow(int newAge) {

        return newAge < 0
                || !this.isBaby()
                || !((Object) this instanceof Animal self)
                || !self.is(ModTags.Entities.NEEDS_GRASS_TO_GROW)
                || !(self.level() instanceof ServerLevel)
                || !ModConfig.Progression.Homesteading.ENABLE_HUSBANDRY_REWORK.get()
                || ModUtils.consumeGrass(self)
                ? newAge
                : -self.getRandom().nextIntBetweenInclusive(600, 1800);

    }
}
