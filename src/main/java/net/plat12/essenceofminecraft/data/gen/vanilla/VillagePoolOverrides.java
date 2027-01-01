package net.plat12.essenceofminecraft.data.gen.vanilla;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.data.worldgen.ProcessorLists;
import net.minecraft.data.worldgen.placement.VillagePlacements;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class VillagePoolOverrides {
    private final BootstrapContext<StructureTemplatePool> context;
    private final HolderGetter<StructureProcessorList> processors;
    private final HolderGetter<PlacedFeature> features;

    private VillagePoolOverrides(BootstrapContext<StructureTemplatePool> context) {
        this.context = context;
        this.processors = context.lookup(Registries.PROCESSOR_LIST);
        this.features = context.lookup(Registries.PLACED_FEATURE);
    }

    public static void bootstrap(BootstrapContext<StructureTemplatePool> context) {
        new VillagePoolOverrides(context).register();
    }

    private void register() {
        pool("desert/town_centers")
                .piece("desert/town_centers/desert_meeting_point_1", 11)
                .piece("desert/town_centers/desert_meeting_point_2", 11)
                .piece("desert/town_centers/desert_meeting_point_3", 11)
                .piece("desert/zombie/town_centers/desert_meeting_point_1", ProcessorLists.ZOMBIE_DESERT, 22)
                .piece("desert/zombie/town_centers/desert_meeting_point_2", ProcessorLists.ZOMBIE_DESERT, 22)
                .piece("desert/zombie/town_centers/desert_meeting_point_3", ProcessorLists.ZOMBIE_DESERT, 22)
                .register();
        pool("desert/zombie/decor")
                .piece("desert/desert_lamp_1", ProcessorLists.ZOMBIE_DESERT, 10)
                .feature(VillagePlacements.PATCH_CACTUS_VILLAGE, 4)
                .empty(10)
                .register();

        pool("plains/town_centers")
                .piece("plains/town_centers/plains_fountain_01", ProcessorLists.MOSSIFY_20_PERCENT, 8)
                .piece("plains/town_centers/plains_meeting_point_1", ProcessorLists.MOSSIFY_20_PERCENT, 8)
                .piece("plains/town_centers/plains_meeting_point_2", 8)
                .piece("plains/town_centers/plains_meeting_point_3", ProcessorLists.MOSSIFY_70_PERCENT, 8)
                .piece("plains/zombie/town_centers/plains_fountain_01", ProcessorLists.ZOMBIE_PLAINS, 17)
                .piece("plains/zombie/town_centers/plains_meeting_point_1", ProcessorLists.ZOMBIE_PLAINS, 17)
                .piece("plains/zombie/town_centers/plains_meeting_point_2", ProcessorLists.ZOMBIE_PLAINS, 17)
                .piece("plains/zombie/town_centers/plains_meeting_point_3", ProcessorLists.ZOMBIE_PLAINS, 17)
                .register();
        pool("plains/zombie/decor")
                .piece("plains/plains_lamp_1", ProcessorLists.ZOMBIE_PLAINS, 1)
                .feature(VillagePlacements.OAK_VILLAGE, 1)
                .feature(VillagePlacements.FLOWER_PLAIN_VILLAGE, 1)
                .empty(2)
                .register();

        Pool savanna = pool("savanna/town_centers");
        for (int i = 1; i <= 4; i++) {
            savanna.piece("savanna/town_centers/savanna_meeting_point_" + i, 8);
        }
        for (int i = 1; i <= 4; i++) {
            savanna.piece("savanna/zombie/town_centers/savanna_meeting_point_" + i, ProcessorLists.ZOMBIE_SAVANNA, 17);
        }
        savanna.register();
        pool("savanna/zombie/decor")
                .piece("savanna/savanna_lamp_post_01", ProcessorLists.ZOMBIE_SAVANNA, 4)
                .feature(VillagePlacements.ACACIA_VILLAGE, 4)
                .empty(4)
                .register();

        Pool snowy = pool("snowy/town_centers");
        for (int i = 1; i <= 3; i++) {
            snowy.piece("snowy/town_centers/snowy_meeting_point_" + i, 11);
        }
        for (int i = 1; i <= 3; i++) {
            snowy.piece("snowy/zombie/town_centers/snowy_meeting_point_" + i, 22);
        }
        snowy.register();

        pool("taiga/town_centers")
                .piece("taiga/town_centers/taiga_meeting_point_1", ProcessorLists.MOSSIFY_10_PERCENT, 17)
                .piece("taiga/town_centers/taiga_meeting_point_2", ProcessorLists.MOSSIFY_10_PERCENT, 17)
                .piece("taiga/zombie/town_centers/taiga_meeting_point_1", ProcessorLists.ZOMBIE_TAIGA, 33)
                .piece("taiga/zombie/town_centers/taiga_meeting_point_2", ProcessorLists.ZOMBIE_TAIGA, 33)
                .register();
        pool("taiga/zombie/decor")
                .piece("taiga/taiga_decoration_1", 4)
                .piece("taiga/taiga_decoration_2", 1)
                .piece("taiga/taiga_decoration_3", 1)
                .piece("taiga/taiga_decoration_4", 1)
                .feature(VillagePlacements.SPRUCE_VILLAGE, 4)
                .feature(VillagePlacements.PINE_VILLAGE, 4)
                .feature(VillagePlacements.PATCH_TAIGA_GRASS_VILLAGE, 4)
                .feature(VillagePlacements.PATCH_BERRY_BUSH_VILLAGE, 1)
                .empty(4)
                .register();
    }

    private Pool pool(String name) {
        return new Pool(name);
    }

    private class Pool {
        private final String name;
        private final List<Pair<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>, Integer>> elements = new ArrayList<>();

        private Pool(String name) {
            this.name = name;
        }

        private Pool piece(String structure, int weight) {
            elements.add(Pair.of(StructurePoolElement.legacy("minecraft:village/" + structure), weight));
            return this;
        }

        private Pool piece(String structure, ResourceKey<StructureProcessorList> processor, int weight) {
            elements.add(Pair.of(StructurePoolElement.legacy("minecraft:village/" + structure, processors.getOrThrow(processor)), weight));
            return this;
        }

        private Pool feature(ResourceKey<PlacedFeature> feature, int weight) {
            elements.add(Pair.of(StructurePoolElement.feature(features.getOrThrow(feature)), weight));
            return this;
        }

        private Pool empty(int weight) {
            elements.add(Pair.of(StructurePoolElement.empty(), weight));
            return this;
        }

        private void register() {
            Holder<StructureTemplatePool> fallback = context.lookup(Registries.TEMPLATE_POOL).getOrThrow(Pools.EMPTY);
            context.register(ResourceKey.create(Registries.TEMPLATE_POOL, Identifier.withDefaultNamespace("village/" + name)),
                    new StructureTemplatePool(fallback, elements, StructureTemplatePool.Projection.RIGID));
        }
    }
}
