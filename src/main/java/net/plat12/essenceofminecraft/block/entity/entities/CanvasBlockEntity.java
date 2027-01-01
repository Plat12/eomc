package net.plat12.essenceofminecraft.block.entity.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.ExtendedBlockEntity;
import net.plat12.essenceofminecraft.block.entity.entityblocks.CanvasBlock;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.canvas.Canvas;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.sound.ModSounds;

import static net.plat12.essenceofminecraft.util.ModUtils.redstoneSignal;

public class CanvasBlockEntity extends ExtendedBlockEntity {

    private Canvas canvas = new Canvas();
    private Component itemName;

    public CanvasBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.CANVAS.get(), pos, blockState);
    }

    public static int[] getHitPixelCoords(BlockHitResult hit) {
        Direction face = hit.getDirection();
        Vec3 pos = hit.getLocation();
        double x = pos.x - Math.floor(pos.x);
        double y = pos.y - Math.floor(pos.y);
        double z = pos.z - Math.floor(pos.z);

        int u;
        int v = switch (face) {
            case SOUTH -> {
                u = (int) (x * 16);
                yield (int) ((1.0 - y) * 16);
            }
            case WEST -> {
                u = (int) (z * 16);
                yield (int) ((1.0 - y) * 16);
            }
            case EAST -> {
                u = (int) ((1.0 - z) * 16);
                yield (int) ((1.0 - y) * 16);
            }
            default -> {
                u = (int) ((1.0 - x) * 16);
                yield (int) ((1.0 - y) * 16);
            }
        };

        u = Math.max(0, Math.min(15, u));
        v = Math.max(0, Math.min(15, v));

        return new int[]{u, v};
    }

    public InteractionResult useItemOn(Player player, BlockHitResult hitResult, BlockState state) {
        if (canvas.isLocked() || hitResult.getDirection() != state.getValue(CanvasBlock.FACING)) {
            return InteractionResult.PASS;
        }
        ItemStack mainHandItem = player.getMainHandItem();
        ItemStack offHandItem = player.getOffhandItem();
        Vec3 soundPos = hitResult.getLocation();
        if (!mainHandItem.is(Tags.Items.TOOLS_BRUSH)) {
            if (mainHandItem.is(Tags.Items.BUCKETS_WATER)) {
                player.setItemInHand(InteractionHand.MAIN_HAND,
                        ItemUtils.createFilledResult(mainHandItem, player, new ItemStack(Items.BUCKET)));
                canvas.clear();
                this.setChanged();
                playSoundAt(SoundEvents.BUCKET_EMPTY, soundPos);
                return InteractionResult.SUCCESS;
            } else if (mainHandItem.is(Items.HONEYCOMB)) {
                mainHandItem.consume(1, player);
                canvas.lock();
                playSoundAt(SoundEvents.HONEYCOMB_WAX_ON.value(), soundPos);
                if (player instanceof ServerPlayer serverPlayer) {
                    ModAdvancements.grantCriterion(serverPlayer, "lock_canvas");
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        boolean bottle = offHandItem.get(DataComponents.POTION_CONTENTS) instanceof PotionContents potion &&
                potion.potion().map(p -> p.equals(Potions.WATER)).orElse(false);
        if (!bottle && !offHandItem.has(ModDataComponents.PAINT)) {
            return InteractionResult.PASS;
        }

        canvas.addPainter(player);
        int[] hitCoords = getHitPixelCoords(hitResult);
        if (bottle) {
            canvas.clear(hitCoords[0], hitCoords[1]);
            playSoundAt(SoundEvents.BOTTLE_EMPTY, soundPos);
        } else {
            canvas.add(hitCoords[0], hitCoords[1], offHandItem);
            playSoundAt(ModSounds.PAINT_USE.get(), soundPos);
            offHandItem.hurtAndBreak(1, player, InteractionHand.OFF_HAND);
            if (player instanceof ServerPlayer serverPlayer) {
                ModAdvancements.grantCriterion(serverPlayer, "paint_canvas");
            }
        }

        this.setChanged();
        return InteractionResult.SUCCESS;
    }

    public Canvas getCanvas() {
        return canvas;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        ItemStack canvasItem = new ItemStack(ModBlocks.CANVAS);
        if (!canvas.isEmpty()) {
            canvasItem.set(ModDataComponents.CANVAS, canvas);
        }
        if (itemName != null) {
            canvasItem.set(DataComponents.CUSTOM_NAME, itemName);
        }
        Containers.dropContents(level, pos, NonNullList.of(ItemStack.EMPTY, canvasItem));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (itemName != null) {
            output.store("itemName", ComponentSerialization.CODEC, itemName);
        }
        if (canvas != null && !canvas.isEmpty()) {
            output.store("canvas", Canvas.CODEC, canvas);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        itemName = input.read("itemName", ComponentSerialization.CODEC).orElse(null);
        canvas = input.read("canvas", Canvas.CODEC).orElse(new Canvas());
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        itemName = components.get(DataComponents.CUSTOM_NAME);
        canvas = components.getOrDefault(ModDataComponents.CANVAS, new Canvas()).copy();
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        return redstoneSignal(canvas.getPaintedPercentage());
    }
}
