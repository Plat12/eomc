package net.plat12.essenceofminecraft.gui.ui;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class ConfigurableSlot extends ResourceHandlerSlot {
    public static final Predicate<Player> ALWAYS_ALLOW_PICKUP = p -> true;
    public static final Predicate<ItemStack> NEVER_ALLOW_PLACE = s -> false;
    public static final BiConsumer<Player, ItemStack> NOOP_ON_TAKE = (a, b) -> {
    };
    private final BiConsumer<Player, ItemStack> onTake;
    private final Predicate<Player> mayPickup;
    private final Predicate<ItemStack> mayPlace;

    public ConfigurableSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> slotModifier,
                            int index, int xPosition, int yPosition, BiConsumer<Player, ItemStack> onTake,
                            Predicate<Player> mayPickup, Predicate<ItemStack> mayPlace) {
        super(handler, slotModifier, index, xPosition, yPosition,
                mayPlace == NEVER_ALLOW_PLACE ? Section.RESULT : Section.INPUT);
        this.onTake = onTake;
        this.mayPickup = mayPickup;
        this.mayPlace = mayPlace;
    }

    public static ConfigurableSlot resultSlot(ResourceHandler<ItemResource> handler,
                                              IndexModifier<ItemResource> slotModifier,
                                              int index, int xPosition, int yPosition,
                                              BiConsumer<Player, ItemStack> onTake,
                                              Predicate<Player> mayPickup) {
        return new ConfigurableSlot(handler, slotModifier, index, xPosition, yPosition,
                onTake, mayPickup, NEVER_ALLOW_PLACE);
    }

    public static ConfigurableSlot outputSlot(ResourceHandler<ItemResource> handler,
                                              IndexModifier<ItemResource> slotModifier,
                                              int index, int xPosition, int yPosition) {
        return new ConfigurableSlot(handler, slotModifier, index, xPosition, yPosition,
                NOOP_ON_TAKE, ALWAYS_ALLOW_PICKUP, NEVER_ALLOW_PLACE);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return mayPlace.test(stack);
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        super.onTake(player, stack);
        onTake.accept(player, stack);
    }


    @Override
    public boolean mayPickup(Player player) {
        return mayPickup.test(player);
    }


}

