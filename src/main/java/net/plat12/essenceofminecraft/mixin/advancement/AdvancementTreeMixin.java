package net.plat12.essenceofminecraft.mixin.advancement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Comparator;
import java.util.List;
import java.util.stream.StreamSupport;

@Mixin(AdvancementTree.class)
public class AdvancementTreeMixin {
    private static final List<String> eomc$TAB_ORDER = List.of(
            "minecraft:story/root",
            "minecraft:nether/root",
            "minecraft:end/root",
            "minecraft:adventure/root",
            "minecraft:husbandry/root"
    );

    @ModifyReturnValue(method = "roots", at = @At("RETURN"))
    private Iterable<AdvancementNode> eomc$sortTabs(Iterable<AdvancementNode> roots) {
        return StreamSupport.stream(roots.spliterator(), false)
                .sorted(Comparator.<AdvancementNode>comparingInt(r -> {
                    int index = eomc$TAB_ORDER.indexOf(r.holder().id().toString());
                    return index == -1 ? eomc$TAB_ORDER.size() : index;
                }).thenComparing(r -> r.holder().id()))
                .toList();
    }
}
