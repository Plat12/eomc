package net.plat12.essenceofminecraft.block.dispenser;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.plat12.essenceofminecraft.item.items.InstrumentItem;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.slf4j.Logger;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.util.ModUtils.getFakePlayer;

public class PlaceOrUseDispenseBehavior implements DispenseBehavior {
    public static final PlaceOrUseDispenseBehavior INSTANCE = new PlaceOrUseDispenseBehavior();
    public static final MapCodec<PlaceOrUseDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        if (!ModConfig.Machines.SMART_DISPENSERS.get()) return DispenseResult.failure();

        Direction facing = source.state().getValue(DispenserBlock.FACING);
        FakePlayer player = getFakePlayer(source.level(), "Dispenser");
        player.getAbilities().instabuild = false;
        player.getAbilities().mayBuild = true;
        player.snapTo(source.center().relative(facing, 0.7).subtract(0, player.getEyeHeight(), 0),
                facing.toYRot(), facing.getStepY() * -90);
        player.setYHeadRot(facing.toYRot());

        DispenserBlockEntity dispenser = source.blockEntity();
        Inventory inventory = player.getInventory();
        inventory.clearContent();
        inventory.setSelectedSlot(0);
        for (int slot = 0; slot < dispenser.getContainerSize(); slot++) {
            ItemStack stack = dispenser.getItem(slot);
            inventory.setItem(slot, stack.copy());
            if (!dispensed.isEmpty() && stack == dispensed) {
                inventory.setSelectedSlot(slot);
            }
        }

        try {
            boolean succeeded = dispensed.getItem() instanceof BlockItem blockItem
                    ? placeBlock(source, blockItem, player, facing)
                    : useItem(source, player, facing);
            if (!succeeded) return DispenseResult.failure();

            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                ItemStack stack = inventory.removeItemNoUpdate(slot);
                if (slot < dispenser.getContainerSize()) {
                    dispenser.setItem(slot, stack);
                } else if (!stack.isEmpty()) {
                    DropItemDispenseBehavior.spawnItem(source, stack);
                }
            }
            return DispenseResult.success(dispenser.getItem(inventory.getSelectedSlot()));
        } catch (Exception e) {
            LOGGER.error("Error trying to place or use {} from the dispenser at {}", dispensed, source.pos(), e);
            return DispenseResult.failure();
        } finally {
            player.stopUsingItem();
            if (player.isSleeping()) {
                player.stopSleeping();
            }
            inventory.clearContent();
        }
    }

    private boolean placeBlock(BlockSource source, BlockItem blockItem, FakePlayer player, Direction facing) {
        ServerLevel level = source.level();
        BlockPos target = source.pos().relative(facing);
        Direction preferredFace = level.getBlockState(target.below()).canBeReplaced() ? facing : Direction.UP;

        for (Direction face : Stream.concat(Stream.of(preferredFace, facing), Stream.of(Direction.values())).distinct().toList()) {
            BlockPos support = target.relative(face.getOpposite());
            for (BlockPos clicked : new BlockPos[]{support, target}) {
                BlockPlaceContext context = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, player.getMainHandItem(),
                        new BlockHitResult(Vec3.atCenterOf(support).relative(face, 0.5), face, clicked, false));
                if (context.getClickedPos().equals(target) && blockItem.place(context).consumesAction()) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean useItem(BlockSource source, FakePlayer player, Direction facing) {
        ServerLevel level = source.level();
        InteractionHand hand = InteractionHand.MAIN_HAND;
        Inventory inventory = player.getInventory();
        List<ItemStack> originalStacks = IntStream.range(0, inventory.getContainerSize())
                .mapToObj(slot -> inventory.getItem(slot).copy()).toList();
        ItemStack original = originalStacks.get(inventory.getSelectedSlot());

        InteractionResult result = InteractionResult.PASS;
        BlockPos target = source.pos().relative(facing);
        if (!level.isEmptyBlock(target)) {
            result = useItemOnBlock(level, player, hand, new BlockHitResult(
                    source.center().relative(facing, 0.5), facing.getOpposite(), target, false));
        }

        if (!result.consumesAction() && !(result instanceof InteractionResult.Fail)
                && !original.isEmpty() && ItemStack.matches(original, player.getItemInHand(hand))
                && !original.has(DataComponents.CONSUMABLE) && !original.has(DataComponents.EQUIPPABLE)) {
            InteractionResult cancelResult = CommonHooks.onItemRightClick(player, hand);
            result = cancelResult != null ? cancelResult : player.getItemInHand(hand).use(level, player, hand);
        }

        if (result instanceof InteractionResult.Success success && success.heldItemTransformedTo() != null) {
            player.setItemInHand(hand, success.heldItemTransformedTo());
        }

        boolean startedUnfinishedUse = player.isUsingItem() && !original.has(DataComponents.INSTRUMENT)
                && !(original.getItem() instanceof InstrumentItem);
        return result.consumesAction() && !startedUnfinishedUse
                || IntStream.range(0, inventory.getContainerSize())
                .anyMatch(slot -> !ItemStack.matches(originalStacks.get(slot), inventory.getItem(slot)));
    }

    private InteractionResult useItemOnBlock(ServerLevel level, FakePlayer player, InteractionHand hand, BlockHitResult hitResult) {
        PlayerInteractEvent.RightClickBlock event = CommonHooks.onRightClickBlock(player, hand, hitResult.getBlockPos(), hitResult);
        if (event.isCanceled()) return event.getCancellationResult();

        UseOnContext context = new UseOnContext(player, hand, hitResult);
        if (!event.getUseItem().isFalse()) {
            InteractionResult result = player.getItemInHand(hand).onItemUseFirst(context);
            if (result != InteractionResult.PASS) return result;
        }
        if (!event.getUseBlock().isFalse()) {
            BlockState state = level.getBlockState(hitResult.getBlockPos());
            InteractionResult result = state.useItemOn(player.getItemInHand(hand), level, player, hand, hitResult);
            if (result.consumesAction()) return result;
            if (result instanceof InteractionResult.TryEmptyHandInteraction && player.getItemInHand(hand).isEmpty()
                    && state.getMenuProvider(level, hitResult.getBlockPos()) == null) {
                return state.useWithoutItem(level, player, hitResult);
            }
        }
        return event.getUseItem().isFalse() ? InteractionResult.PASS : player.getItemInHand(hand).useOn(context);
    }

    @Override
    public MapCodec<PlaceOrUseDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
