package net.plat12.essenceofminecraft.mixin.entity.ai.behaviour;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers.TransportItemTarget;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.data.attachment.attachments.CopperGolemMemory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;
import java.util.function.Predicate;

import static net.plat12.essenceofminecraft.data.attachment.attachments.CopperGolemMemory.updateMemory;


@Mixin(TransportItemsBetweenContainers.class)
public abstract class TransportItemsBetweenContainersMixin {

    @Shadow
    private TransportItemTarget target;
    @Shadow
    private TransportItemsBetweenContainers.TransportItemState state;
    @Shadow
    private int ticksSinceReachingTarget;
    @Shadow
    @Final
    private Predicate<BlockState> destinationBlockType;
    @Shadow
    @Final
    private Predicate<BlockState> sourceBlockType;
    @Unique
    private boolean eomc$targetFromMemory;
    @Unique
    private CopperGolemMemory eomc$lastCheckedMemory;

    @Unique
    private static boolean eomc$isSameChest(BlockPos remembered, TransportItemTarget current) {
        if (remembered.equals(current.pos())) return true;
        BlockState state = current.state();
        return state.getValueOrElse(ChestBlock.TYPE, ChestType.SINGLE) != ChestType.SINGLE
                && ChestBlock.getConnectedBlockPos(current.pos(), state).equals(remembered);
    }

    @Unique
    private static void eomc$unvisit(ServerLevel level, PathfinderMob body, BlockPos pos) {
        Set<GlobalPos> visited = new HashSet<>(body.getBrain()
                .getMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS).orElse(Set.of()));
        if (visited.remove(new GlobalPos(level.dimension(), pos))) {
            body.getBrain().setMemoryWithExpiry(MemoryModuleType.VISITED_BLOCK_POSITIONS, visited, 6000L);
        }
    }

    @Unique
    private static ItemStack eomc$takeBestStack(CopperGolem golem, Container container) {
        CopperGolemMemory memory = golem.getData(ModDataAttachments.COPPER_GOLEM_MEMORY);
        int size = container.getContainerSize();

        ItemStack best = ItemStack.EMPTY;
        boolean bestHasHome = false;
        int bestTotal = 0;
        for (int i = 0; i < size; i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;

            boolean alreadyEvaluated = false;
            for (int j = 0; j < i; j++) {
                if (ItemStack.isSameItemSameComponents(container.getItem(j), stack)) {
                    alreadyEvaluated = true;
                    break;
                }
            }
            if (alreadyEvaluated) continue;

            int total = 0;
            for (int j = i; j < size; j++) {
                ItemStack other = container.getItem(j);
                if (ItemStack.isSameItemSameComponents(other, stack)) total += other.getCount();
            }

            boolean hasHome = memory.hasKnownHome(stack.getItem());
            if (best.isEmpty() || (hasHome && !bestHasHome) || (hasHome == bestHasHome && total > bestTotal)) {
                best = stack;
                bestHasHome = hasHome;
                bestTotal = total;
            }
        }
        if (best.isEmpty()) return ItemStack.EMPTY;

        ItemStack template = best.copyWithCount(1);
        int limit = Math.min(16, template.getMaxStackSize());
        ItemStack taken = ItemStack.EMPTY;
        for (int i = 0; i < size && (taken.isEmpty() || taken.getCount() < limit); i++) {
            ItemStack slot = container.getItem(i);
            if (slot.isEmpty() || !ItemStack.isSameItemSameComponents(slot, template)) continue;

            int want = limit - (taken.isEmpty() ? 0 : taken.getCount());
            ItemStack part = container.removeItem(i, Math.min(slot.getCount(), want));
            if (taken.isEmpty()) taken = part;
            else taken.grow(part.getCount());
        }
        return taken;
    }

    @Shadow
    protected abstract AABB getTargetSearchArea(PathfinderMob mob);

    @Shadow
    protected abstract void clearMemoriesAfterMatchingTargetFound(PathfinderMob body);

    @WrapMethod(method = "getTransportTarget")
    private Optional<TransportItemTarget> eomc$preferRememberedChest(
            ServerLevel level, PathfinderMob body, Operation<Optional<TransportItemTarget>> original) {

        this.eomc$targetFromMemory = false;

        if (body instanceof CopperGolem golem && !golem.getMainHandItem().isEmpty()) {
            CopperGolemMemory.Lookup lookup = golem.getData(ModDataAttachments.COPPER_GOLEM_MEMORY)
                    .get(level, golem, this.getTargetSearchArea(body), this.destinationBlockType);

            CopperGolemMemory.forget(golem, lookup.stale());


            this.eomc$lastCheckedMemory = golem.getData(ModDataAttachments.COPPER_GOLEM_MEMORY);

            if (lookup.target().isPresent()) {
                TransportItemTarget remembered = TransportItemTarget.tryCreatePossibleTarget(lookup.target().get(), level);
                if (remembered != null) {
                    this.eomc$targetFromMemory = true;
                    return Optional.of(remembered);
                }
            }
        }
        return original.call(level, body);
    }


    @WrapMethod(method = "isTargetValidToPick")
    private TransportItemTarget eomc$skipKnownUseless(
            PathfinderMob body, Level level, BlockEntity blockEntity,
            Set<GlobalPos> visitedPositions, Set<GlobalPos> unreachablePositions, AABB searchArea,
            Operation<TransportItemTarget> original) {

        TransportItemTarget result = original.call(body, level, blockEntity, visitedPositions,
                unreachablePositions, searchArea);
        if (result == null || !(body instanceof CopperGolem golem)) return result;

        CopperGolemMemory.Snapshot snapshot = golem.getData(ModDataAttachments.COPPER_GOLEM_MEMORY)
                .freshSnapshot(result.pos(), result.state(), level.getGameTime(), 1200L);
        if (snapshot == null) return result;

        boolean pickingUp = golem.getMainHandItem().isEmpty();
        boolean useless = pickingUp ? snapshot.items().isEmpty() : !snapshot.items().isEmpty();
        return useless ? null : result;
    }

    @WrapMethod(method = "hasValidTarget")
    private boolean eomc$abandonForRememberedChest(Level level, PathfinderMob body, Operation<Boolean> original) {
        boolean valid = original.call(level, body);
        return valid && !eomc$shouldSwitchToRememberedChest(level, body);
    }

    @Unique
    private boolean eomc$shouldSwitchToRememberedChest(Level level, PathfinderMob body) {
        if (!(body instanceof CopperGolem golem) || !(level instanceof ServerLevel serverLevel) || this.target == null
                || this.eomc$targetFromMemory
                || this.state == TransportItemsBetweenContainers.TransportItemState.INTERACTING
                || golem.getMainHandItem().isEmpty()) return false;

        CopperGolemMemory memory = golem.getData(ModDataAttachments.COPPER_GOLEM_MEMORY);
        if (memory == this.eomc$lastCheckedMemory) return false;
        this.eomc$lastCheckedMemory = memory;

        Optional<BlockPos> remembered = memory
                .get(serverLevel, golem, this.getTargetSearchArea(body), this.destinationBlockType)
                .target();
        if (remembered.isEmpty() || eomc$isSameChest(remembered.get(), this.target)) return false;

        eomc$unvisit(serverLevel, golem, this.target.pos());
        return true;
    }

    @Inject(method = "onTargetInteraction", at = @At("HEAD"))
    private void eomc$memorizeOnOpen(TransportItemTarget chest, PathfinderMob body, CallbackInfo ci) {
        if (this.ticksSinceReachingTarget == 1) {
            eomc$memorize(body, chest);
        }
    }


    @WrapMethod(method = "pickUpItems")
    private void eomc$smartPickup(PathfinderMob body, Container container, Operation<Void> original) {
        if (!(body instanceof CopperGolem golem)) {
            original.call(body, container);
            return;
        }

        TransportItemTarget chest = this.target;
        ItemStack picked = eomc$takeBestStack(golem, container);
        if (picked.isEmpty()) {
            original.call(body, container);
            return;
        }

        body.setItemSlot(EquipmentSlot.MAINHAND, picked);
        body.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        container.setChanged();
        this.clearMemoriesAfterMatchingTargetFound(body);
        eomc$memorize(body, chest);
    }

    @WrapMethod(method = "putDownItem")
    private void eomc$memorizeAfterPutDown(PathfinderMob body, Container container, Operation<Void> original) {
        TransportItemTarget chest = this.target;
        original.call(body, container);
        eomc$memorize(body, chest);
    }


    @WrapMethod(method = "addItemsToContainer")
    private static ItemStack eomc$topUpThenFill(PathfinderMob body, Container container,
                                                Operation<ItemStack> original) {
        ItemStack held = body.getMainHandItem();
        int size = container.getContainerSize();

        for (int i = 0; i < size && !held.isEmpty(); i++) {
            ItemStack slot = container.getItem(i);
            if (slot.isEmpty() || !ItemStack.isSameItemSameComponents(slot, held)) continue;

            int space = slot.getMaxStackSize() - slot.getCount();
            if (space <= 0) continue;

            int moved = Math.min(space, held.getCount());
            slot.grow(moved);
            held.shrink(moved);
            container.setItem(i, slot);
        }
        if (held.isEmpty()) return ItemStack.EMPTY;

        for (int i = 0; i < size; i++) {
            if (!container.getItem(i).isEmpty()) continue;

            container.setItem(i, held.split(Math.min(held.getCount(), held.getMaxStackSize())));
            if (held.isEmpty()) return ItemStack.EMPTY;
        }
        return held;
    }


    @Inject(method = "markVisitedBlockPosAsUnreachable", at = @At("TAIL"))
    private void eomc$shareUnreachable(PathfinderMob body, Level level, BlockPos pos, CallbackInfo ci) {
        if (!(body instanceof CopperGolem golem) || !(level instanceof ServerLevel serverLevel)) return;

        GlobalPos globalPos = new GlobalPos(level.dimension(), pos);
        Set<GlobalPos> own = golem.getBrain()
                .getMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS).orElse(Set.of());
        if (!own.contains(globalPos)) return;

        List<CopperGolem> others = serverLevel.getEntitiesOfClass(CopperGolem.class,
                golem.getBoundingBox().inflate(CopperGolemMemory.TRANSMIT_RANGE),
                g -> g != golem && g.isAlive());
        for (CopperGolem other : others) {
            Set<GlobalPos> theirs = other.getBrain()
                    .getMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS).orElse(Set.of());
            if (theirs.contains(globalPos) || theirs.size() >= 320) continue;

            Set<GlobalPos> merged = new HashSet<>(theirs);
            merged.add(globalPos);
            other.getBrain().setMemoryWithExpiry(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS,
                    merged, 1200L);
        }
    }

    @ModifyConstant(method = "setVisitedBlockPos", constant = @Constant(intValue = 10))
    private int eomc$maxVisitedPositions(int vanilla) {
        return 64;
    }

    @ModifyConstant(method = "markVisitedBlockPosAsUnreachable", constant = @Constant(intValue = 50))
    private int eomc$maxUnreachablePositions(int vanilla) {
        return 320;
    }


    @Unique
    private void eomc$memorize(PathfinderMob body, TransportItemTarget chest) {
        if (!(body instanceof CopperGolem golem) || chest == null) return;

        boolean destination = this.destinationBlockType.test(chest.state());
        boolean source = this.sourceBlockType.test(chest.state());
        if (!destination && !source) return;

        Container container = chest.getBlockEntityContainer(body.level());
        if (container == null) return;

        if (source && !destination && !container.isEmpty()) {
            CopperGolemMemory.forget(golem, List.of(chest.pos()));
            return;
        }

        int size = container.getContainerSize();
        List<ItemStack> stacks = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            stacks.add(container.getItem(i));
        }

        long gameTime = golem.level().getGameTime();
        updateMemory(golem, m -> m.memorize(chest.pos(), chest.state(), stacks, gameTime, golem));
    }


}