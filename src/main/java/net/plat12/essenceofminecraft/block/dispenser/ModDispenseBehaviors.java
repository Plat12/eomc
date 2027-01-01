package net.plat12.essenceofminecraft.block.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

public class ModDispenseBehaviors {
    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DISPENSE_BEHAVIORS =
            DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, EssenceOfMinecraft.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<PlaceOrUseDispenseBehavior>> PLACE_OR_USE =
            DISPENSE_BEHAVIORS.register("place_or_use", () -> PlaceOrUseDispenseBehavior.MAP_CODEC);

    public static void register(IEventBus bus) {
        DISPENSE_BEHAVIORS.register(bus);
    }
}
