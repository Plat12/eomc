package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.entities.TilesBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entityblocks.TilesBlock;
import net.plat12.essenceofminecraft.block.tile.TileSlot;
import net.plat12.essenceofminecraft.sound.SoundHelper;

public class TileItem extends Item {

    private final ResourceKey<BlockSoundSet> sounds;

    public TileItem(Properties properties, ResourceKey<BlockSoundSet> sounds) {
        super(properties);
        this.sounds = sounds;
    }

    public ResourceKey<BlockSoundSet> getSounds() {
        return sounds;
    }

    public Identifier getFrontTexture() {
        return BuiltInRegistries.ITEM.getKey(this).withPrefix("block/");
    }

    public Identifier getSideTexture() {
        return getFrontTexture();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        Direction face = context.getClickedFace().getOpposite();
        BlockPos pos = clickedPos.relative(context.getClickedFace());
        TileSlot slot = TileSlot.forPlacement(face, context.getClickLocation().subtract(Vec3.atLowerCornerOf(clickedPos)));
        if (TilesBlock.isUnsupported(level, pos, slot)) return InteractionResult.FAIL;

        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.TILES.get())) {
            if (!state.canBeReplaced() || !state.getFluidState().isEmpty()) return InteractionResult.FAIL;
            level.setBlock(pos, ModBlocks.TILES.get().defaultBlockState(), Block.UPDATE_ALL);
        }

        if (!(level.getBlockEntity(pos) instanceof TilesBlockEntity tiles) || tiles.hasTile(slot))
            return InteractionResult.FAIL;

        tiles.setTile(slot, this);
        SoundHelper.sound(level.registryAccess().getOrThrow(sounds).value().placeSound()).at(pos).withPitch(0.8f, 1.2f).serverOnly().play(level);
        context.getItemInHand().consume(1, context.getPlayer());
        return InteractionResult.SUCCESS;
    }
}
