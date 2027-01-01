package net.plat12.essenceofminecraft.mixin.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;


@Mixin(Blocks.class)
public class BlocksMixin {
    @ModifyVariable(
            method = "register(Lnet/minecraft/resources/ResourceKey;Ljava/util/function/Function;Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)Lnet/minecraft/world/level/block/Block;",
            at = @At("HEAD"),
            argsOnly = true
    )
    private static BlockBehaviour.Properties eomc$modifyBlockProperties(BlockBehaviour.Properties properties, ResourceKey<Block> id) {
        String blockId = id.identifier().getPath();

        if (!blockId.contains("leaves")) {
            return switch (blockId) {
                case "end_portal", "end_portal_frame", "ender_chest", "end_stone", "end_stone_bricks" ->
                        properties.sound(ModSounds.MOONSTONE);
                case "bookshelf" -> properties.sound(BlockSoundSets.CHISELED_BOOKSHELF);
                case "dirt_path" -> properties.speedFactor(ModUtils.PATH_SPEED);
                case "brown_mushroom", "red_mushroom", "warped_fungus", "crimson_fungus" ->
                        properties.offsetType(BlockBehaviour.OffsetType.XZ);
                default -> properties;
            };
        }
        return blockId.equals("cherry_leaves") || blockId.equals("flowering_azalea_leaves")
                || blockId.endsWith("poplar_leaves")
                ? properties : properties.sound(BlockSoundSets.AZALEA_LEAVES);
    }
}
