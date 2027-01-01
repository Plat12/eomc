package net.plat12.essenceofminecraft.data.gen.vanilla;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.core.dispenser.EquipSulfurCubeDispenseBehavior;
import net.minecraft.data.worldgen.BootstrapContext;
import net.plat12.essenceofminecraft.block.dispenser.PlaceOrUseDispenseBehavior;

import java.util.List;

public class DispenseBehaviorOverrides {

    public static void bootstrap(BootstrapContext<List<DispenseBehavior>> context) {
        context.register(DispenseBehaviorIds.DEFAULT, List.of(
                EquipSulfurCubeDispenseBehavior.INSTANCE,
                PlaceOrUseDispenseBehavior.INSTANCE,
                DropItemDispenseBehavior.INSTANCE));
    }
}
