package net.plat12.essenceofminecraft.entity.entities.haygolem;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;

import java.util.function.Predicate;

public class HayGolemInventory extends ItemStackContainer {

    public static final int SIZE = 27;

    public final boolean isComposter;

    public final Predicate<ItemStack> IS_PLANTABLE = s -> s.is(ModTags.Items.HAY_GOLEM_PLANTABLE);

    public HayGolemInventory(boolean isComposter) {
        super(SIZE);
        this.isComposter = isComposter;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return accepts(resource.toStack());
    }

    public boolean accepts(ItemStack stack) {
        return isComposter ? stack.is(Items.BONE_MEAL) : stack.is(ModTags.Items.HAY_GOLEM_COLLECTABLE);
    }

    public Predicate<ItemStack> getExtractionFilter() {
        return isComposter ? _ -> true : IS_PLANTABLE;
    }


}
