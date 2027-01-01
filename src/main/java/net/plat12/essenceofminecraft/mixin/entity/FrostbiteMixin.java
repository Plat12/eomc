package net.plat12.essenceofminecraft.mixin.entity;

import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.monster.zombie.Frostbite;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.item.items.tools.ClimbingPickItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Frostbite.class)
public class FrostbiteMixin {

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void eomc$trySpawnWithClimbingPicks(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
        if (ModConfig.Mobs.Spawning.CLIMBING_FROSTBITES.getAsBoolean() && random.nextDouble() < 0.2) {
            ClimbingPickItem.giveClimbingPicks((Frostbite) (Object) this);
        }
    }
}
