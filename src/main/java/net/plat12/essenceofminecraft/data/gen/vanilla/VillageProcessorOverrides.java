package net.plat12.essenceofminecraft.data.gen.vanilla;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.ProcessorLists;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class VillageProcessorOverrides {
    public static void bootstrap(BootstrapContext<StructureProcessorList> context) {
        ProcessorLists.bootstrap(new BootstrapContext<>() {
            @Override
            public Holder.Reference<StructureProcessorList> register(ResourceKey<StructureProcessorList> key, StructureProcessorList processorList) {
                if (!key.identifier().getPath().startsWith("zombie_")) return null;
                List<StructureProcessor> processors = new ArrayList<>(processorList.list());
                processors.add(new RuleProcessor(List.of(
                        new ProcessorRule(new TagMatchTest(BlockTags.BEDS), AlwaysTrueTest.INSTANCE, Blocks.AIR.defaultBlockState()))));
                return context.register(key, new StructureProcessorList(processors));
            }

            @Override
            public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
                return context.lookup(key);
            }

            @Override
            public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
                return context.listContextElements(key);
            }
        });
    }
}
