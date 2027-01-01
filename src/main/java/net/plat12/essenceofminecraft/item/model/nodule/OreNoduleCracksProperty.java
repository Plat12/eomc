package net.plat12.essenceofminecraft.item.model.nodule;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.item.items.OreNoduleItem;
import org.jetbrains.annotations.Nullable;

public class OreNoduleCracksProperty implements RangeSelectItemModelProperty {

    public static final MapCodec<OreNoduleCracksProperty> MAP_CODEC = MapCodec.unit(new OreNoduleCracksProperty());

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        OreNoduleItem.State state = stack.get(ModDataComponents.ORE_NODULE_STATE);
        return state == null ? 0 : state.cracks();
    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
        return MAP_CODEC;
    }
}
