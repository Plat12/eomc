package net.plat12.essenceofminecraft.block;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.blocks.functional.RunestoneBlock;

import java.util.Set;
import java.util.stream.Collectors;

public class ModPoiTypes {
    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, EssenceOfMinecraft.MOD_ID);


    public static final DeferredHolder<PoiType, PoiType> RECORDING_JUKEBOX = POI_TYPES
            .register("recording_jukebox", () ->
                    new PoiType(Set.of(ModBlocks.RECORDING_JUKEBOX.get().defaultBlockState()),
                            0, 1));

    public static final DeferredHolder<PoiType, PoiType> RUNESTONE = POI_TYPES
            .register("runestone", () ->
                    new PoiType(ModBlocks.RUNESTONE.get().getStateDefinition().getPossibleStates().stream()
                            .filter(state -> state.getValue(RunestoneBlock.FACING) == Direction.UP
                                    && !state.getValue(RunestoneBlock.ACTIVE))
                            .collect(Collectors.toUnmodifiableSet()),
                            0, 1));

    public static final DeferredHolder<PoiType, PoiType> TRANQUILGLASS = POI_TYPES
            .register("tranquilglass", () ->
                    new PoiType(Set.of(ModBlocks.TRANQUILGLASS.get().defaultBlockState()),
                            0, 1));
}
