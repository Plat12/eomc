package net.plat12.essenceofminecraft.entity.entities.haygolem;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.function.Predicate;

public class HayGolemEntity extends AbstractGolem {
    protected HayGolemEntity(EntityType<? extends AbstractGolem> type, Level level) {
        super(type, level);
    }
    private static final String FAKE_PLAYER_PROFILE = "Hay Golem Actor";
    public static final int DEFAULT_INTERACTION_COOLDOWN = 20;
    private HayGolemInventory inventory = null;

    public Profession getProfession() {
        if (inventory == null) {
            return getMainHandItem().is(ItemTags.HOES) ? Profession.TILLER : Profession.UNEMPLOYED;
        }
        return inventory.isComposter ? Profession.FERTILIZER : Profession.HARVESTER;
    }

    public boolean isUnemployed() {
        return getProfession() == Profession.UNEMPLOYED;
    }

    public boolean isTiller() {
        return getProfession() == Profession.TILLER;
    }

    public boolean isHarvester() {
        return getProfession() == Profession.HARVESTER;
    }

    public boolean isFertilizer() {
        return getProfession() == Profession.FERTILIZER;
    }

    public boolean trySetProfession(ItemStack stack) {
        if (stack.is(ItemTags.HOES)) {
            this.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
            return true;
        }
        boolean isComposter = stack.is(Items.COMPOSTER);
        if (isComposter || stack.is(Items.BARREL)) {
            this.inventory = new HayGolemInventory(isComposter);
            return true;
        }
        return false;
    }

    public void shear() {
        this.drop(getMainHandItem(), true, Prediction.SERVER_ONLY);
        if (inventory == null) return;
        boolean isComposter = inventory.isComposter;
        this.dropInventory();
        this.inventory = null;
        ItemStack container = new ItemStack(isComposter ? Items.COMPOSTER : Items.BARREL);
        this.drop(container, true, Prediction.SERVER_ONLY);
    }

    @Override
    protected void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        if (!(player instanceof ServerPlayer)) return;
        if (isUnemployed()) {
            if (trySetProfession(stack)) {
                stack.shrink(1);
                player.setItemInHand(hand, stack);
            }
        } else if (stack.is(Items.SHEARS)) {
            shear();
        }
    }

    @Override
    protected void pickUpItem(ServerLevel level, ItemEntity entity) {
        if (inventory == null) return;
        ItemStack stack = entity.getItem();
        int taken = inventory.pickUp(stack);
        if (taken > 0) {
            onItemPickup(entity);
            take(entity, taken);
            if (stack.isEmpty()) {
                entity.discard();
            }
        } else {
            // check inner conditions for bullshit to override
            super.pickUpItem(level, entity);
        }
    }



    @Override
    public boolean wantsToPickUp(ServerLevel level, ItemStack itemStack) {
        return inventory != null && inventory.accepts(itemStack);
    }

    private void fillHandFromInventory() {
        if (inventory == null || inventory.isEmpty()) return;
        try (Transaction tx = Transaction.openRoot()) {
            ItemStack mainHandItem = getMainHandItem();
            boolean emptyMainHand = mainHandItem.isEmpty();
            int toExtract = emptyMainHand ? -1 : mainHandItem.getMaxStackSize() - mainHandItem.count();
            if (toExtract == 0)  {
                tx.close();
                return;
            }
            Predicate<ItemStack> matcher = toExtract < 0 ? _ -> true : s -> ItemStack.isSameItemSameComponents(s, mainHandItem);
            ItemStack extracted = inventory.extractLast(matcher.and(inventory.getExtractionFilter()), toExtract, tx);
            if (!extracted.isEmpty()) {
                if (emptyMainHand) {
                    setItemInHand(InteractionHand.MAIN_HAND, extracted);
                } else  {
                    setItemInHand(InteractionHand.MAIN_HAND, mainHandItem.copyWithCount(
                            mainHandItem.count() + extracted.count()));
                }
                tx.commit();
            }
        }
    }

    private void dropInventory() {
        this.inventory.dropAll(level(), blockPosition());
    }

    public static FakePlayer getActor(ServerLevel level) {
        return ModUtils.getFakePlayer(level, FAKE_PLAYER_PROFILE);
    }

    public boolean canTill(ServerLevel level, BlockPos pos) {
        if (!isTiller()) return false;
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.FARMLAND)) return false;
        BlockState tilledState = ModUtils.getTilledState(level, pos);
        return tilledState != null && tilledState.is(Blocks.FARMLAND) && ModUtils.isNearWater(level, pos, tilledState);
    }

    public int getInteractionCooldown() {
        return isTiller() ? ModUtils.intRound(DEFAULT_INTERACTION_COOLDOWN / getAttributeValue(Attributes.ATTACK_SPEED))
                : DEFAULT_INTERACTION_COOLDOWN;

    }





    public enum Profession {
        UNEMPLOYED,
        HARVESTER,
        FERTILIZER,
        TILLER;
    }
}
