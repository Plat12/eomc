package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.plat12.essenceofminecraft.util.ModUtils;

public class ModDamageTypes {
    public static void bootstrap(BootstrapContext<DamageType> context) {
        context.register(ModUtils.ELECTRICITY,
                new DamageType("essenceofminecraft.electricity", DamageScaling.NEVER, 0.1F, DamageEffects.HURT));
        context.register(ModUtils.EXTREME_HEAT,
                new DamageType("essenceofminecraft.extreme_heat", DamageScaling.NEVER, 0, DamageEffects.BURNING));
    }
}
