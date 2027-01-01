package net.plat12.essenceofminecraft.block.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.entities.*;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCoreBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entities.blast.BlastCrucibleBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entities.luminary.LuminaryBlockEntity;


public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EssenceOfMinecraft.MOD_ID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CustomEnchantingTableBlockEntity>> CUSTOM_ENCHANTING_TABLE_BE = BLOCK_ENTITIES.register(
            "custom_enchanting_table_be",
            () -> new BlockEntityType<>(
                    CustomEnchantingTableBlockEntity::new,
                    Blocks.ENCHANTING_TABLE
            )
    );

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastCoreBlockEntity>> BLAST_CORE = BLOCK_ENTITIES.register(
            "blast_core_be",
            () -> new BlockEntityType<>(
                    BlastCoreBlockEntity::new,
                    ModBlocks.BLAST_CORE.get()
            )
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastCrucibleBlockEntity>> BLAST_CRUCIBLE = BLOCK_ENTITIES.register(
            "blast_crucible_be",
            () -> new BlockEntityType<>(
                    BlastCrucibleBlockEntity::new,
                    ModBlocks.BLAST_CRUCIBLE.get()
            )
    );


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SnaultBlockEntity>> SNAULT = BLOCK_ENTITIES.register(
            "snault_be",
            () -> new BlockEntityType<>(
                    SnaultBlockEntity::new,
                    ModBlocks.SNAULT.get()
            )
    );


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TilesBlockEntity>> TILES = BLOCK_ENTITIES.register(
            "tiles_be",
            () -> new BlockEntityType<>(
                    TilesBlockEntity::new,
                    ModBlocks.TILES.get()
            )
    );


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CaskBlockEntity>> CASK = BLOCK_ENTITIES.register(
            "cask_be",
            () -> new BlockEntityType<>(
                    CaskBlockEntity::new,
                    ModBlocks.CASK.get()
            )
    );


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LuminaryBlockEntity>> LUMINARY = BLOCK_ENTITIES.register(
            "luminary_be",
            () -> new BlockEntityType<>(
                    LuminaryBlockEntity::new,
                    ModBlocks.LUMINARY.get()
            )
    );


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RecordingJukeboxBlockEntity>> RECORDING_JUKEBOX = BLOCK_ENTITIES.register(
            "recording_jukebox_be",
            () -> new BlockEntityType<>(
                    RecordingJukeboxBlockEntity::new,
                    ModBlocks.RECORDING_JUKEBOX.get()
            )
    );


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CanvasBlockEntity>> CANVAS = BLOCK_ENTITIES.register(
            "canvas_be",
            () -> new BlockEntityType<>(
                    CanvasBlockEntity::new,
                    ModBlocks.CANVAS.get()
            )
    );


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FilterBlockEntity>> FILTER = BLOCK_ENTITIES.register(
            "filter_be",
            () -> new BlockEntityType<>(
                    FilterBlockEntity::new,
                    ModBlocks.FILTER.get()
            )
    );


}
