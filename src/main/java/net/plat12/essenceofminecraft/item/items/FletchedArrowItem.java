package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.entity.entities.projectile.FletchedArrowProjectile;
import org.jetbrains.annotations.Nullable;

public class FletchedArrowItem extends ArrowItem {
    public FletchedArrowItem(Properties p_40512_) {
        super(p_40512_);
    }

    @Override
    public FletchedArrowProjectile createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        return new FletchedArrowProjectile(level, shooter, ammo.copyWithCount(1), weapon);
    }

    @Override
    public FletchedArrowProjectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        FletchedArrowProjectile arrow = new FletchedArrowProjectile(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }


}
