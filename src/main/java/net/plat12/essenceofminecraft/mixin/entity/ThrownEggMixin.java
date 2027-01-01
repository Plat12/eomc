package net.plat12.essenceofminecraft.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ThrownEgg.class)
public abstract class ThrownEggMixin extends ThrowableItemProjectile {

    protected ThrownEggMixin(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    @WrapOperation(
            method = "onHit",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/RandomSource;nextInt(I)I",
                    ordinal = 0
            )
    )
    private int eomc$hatchFertilizedEgg(RandomSource random, int bound, Operation<Integer> original) {
        if (!ModConfig.Progression.Homesteading.ENABLE_HUSBANDRY_REWORK.get()) return original.call(random, bound);
        if (this.getItem().has(ModDataComponents.FERTILIZED)) {
            int roll = random.nextInt(2);
            if (roll == 0 && this.getOwner() instanceof ServerPlayer player) {
                Chicken dummyChicken = new Chicken(EntityTypes.CHICKEN, player.level());
                player.awardStat(Stats.ANIMALS_BRED);
                CriteriaTriggers.BRED_ANIMALS.trigger(player, dummyChicken, dummyChicken, dummyChicken);
            }
            return roll;
        }
        return original.call(random, bound);
    }
}
