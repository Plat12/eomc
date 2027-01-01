package net.plat12.essenceofminecraft.mixin.advancement;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.TreeNodePosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.*;

@Mixin(TreeNodePosition.class)
public class TreeNodePositionMixin {

    @ModifyExpressionValue(method = {"<init>", "addChild"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/advancements/AdvancementNode;children()Ljava/lang/Iterable;"))
    private Iterable<AdvancementNode> eomc$placeLargestBranchesInCenter(Iterable<AdvancementNode> children) {
        List<AdvancementNode> sorted = new ArrayList<>();
        children.forEach(sorted::add);
        sorted.sort(Comparator.<AdvancementNode, Boolean>comparing(n -> n.advancement().display().map(DisplayInfo::hidden).orElse(false))
                .thenComparing(Comparator.comparingInt(TreeNodePositionMixin::eomc$countBranchSize).reversed())
                .thenComparing(n -> n.holder().id()));

        Deque<AdvancementNode> centered = new ArrayDeque<>();
        for (AdvancementNode child : sorted) {
            if (centered.size() % 2 == 0) {
                centered.addFirst(child);
            } else {
                centered.addLast(child);
            }
        }
        return centered;
    }

    private static int eomc$countBranchSize(AdvancementNode node) {
        int size = 1;
        for (AdvancementNode child : node.children()) {
            size += eomc$countBranchSize(child);
        }
        return size;
    }
}
