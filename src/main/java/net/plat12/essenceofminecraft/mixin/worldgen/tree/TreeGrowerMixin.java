package net.plat12.essenceofminecraft.mixin.worldgen.tree;

import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.plat12.essenceofminecraft.worldgen.ModConfiguredFeatures;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(TreeGrower.class)
public class TreeGrowerMixin {
    @Shadow
    @Final
    @Mutable
    public static TreeGrower PALE_OAK;

    @Shadow
    @Final
    @Mutable
    public static TreeGrower DARK_OAK;

    @Shadow
    @Final
    public static TreeGrower OAK;

    @Shadow
    @Final
    public static TreeGrower BIRCH;

    @Shadow
    @Final
    public static TreeGrower ACACIA;

    @Shadow
    @Final
    public static TreeGrower CHERRY;

    @Shadow
    @Final
    public static TreeGrower MANGROVE;

    @Shadow
    @Final
    public static TreeGrower AZALEA;

    @Shadow
    @Final
    public static TreeGrower POPLAR;

    @Shadow
    @Final
    @Mutable
    private WeightedList<ResourceKey<Feature>> megaTrees;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void eomc$addMissingSaplingTrees(CallbackInfo ci) {
        PALE_OAK = new TreeGrower(WeightedList.of(ModConfiguredFeatures.PALE_OAK_SINGLE_KEY), WeightedList.of(TreeFeatures.PALE_OAK),
                WeightedList.of(), ModConfiguredFeatures.PALE_OAK_SINGLE_KEY);
        DARK_OAK = new TreeGrower(WeightedList.of(ModConfiguredFeatures.DARK_OAK_SINGLE_KEY), WeightedList.of(TreeFeatures.DARK_OAK),
                WeightedList.of(), ModConfiguredFeatures.DARK_OAK_SINGLE_KEY);
        ((TreeGrowerMixin) (Object) OAK).megaTrees = WeightedList.of(ModConfiguredFeatures.MEGA_OAK_KEY);
        ((TreeGrowerMixin) (Object) BIRCH).megaTrees = WeightedList.of(ModConfiguredFeatures.MEGA_BIRCH_KEY);
        ((TreeGrowerMixin) (Object) ACACIA).megaTrees = WeightedList.of(ModConfiguredFeatures.MEGA_ACACIA_KEY);
        ((TreeGrowerMixin) (Object) CHERRY).megaTrees = WeightedList.of(ModConfiguredFeatures.MEGA_CHERRY_KEY);
        ((TreeGrowerMixin) (Object) MANGROVE).megaTrees = WeightedList.of(ModConfiguredFeatures.MEGA_MANGROVE_KEY);
        ((TreeGrowerMixin) (Object) AZALEA).megaTrees = WeightedList.of(ModConfiguredFeatures.MEGA_AZALEA_KEY);
        ((TreeGrowerMixin) (Object) POPLAR).megaTrees = WeightedList.of(
                new Weighted<>(ModConfiguredFeatures.MEGA_RED_POPLAR_KEY, 1),
                new Weighted<>(ModConfiguredFeatures.MEGA_ORANGE_POPLAR_KEY, 1),
                new Weighted<>(ModConfiguredFeatures.MEGA_YELLOW_POPLAR_KEY, 1));
    }
}