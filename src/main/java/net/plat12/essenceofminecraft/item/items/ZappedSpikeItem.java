package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.entity.entities.projectile.ZappedSpikeProjectile;

import static net.plat12.essenceofminecraft.util.ModUtils.floatInRange;

public class ZappedSpikeItem extends Item implements ProjectileItem {
    public ZappedSpikeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ZappedSpikeProjectile.shoot(level, player, floatInRange(1.25f, 3f, player.getRandom()));
        if (!player.hasInfiniteMaterials()) {
            player.getItemInHand(hand).shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public ZappedSpikeProjectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        ZappedSpikeProjectile projectile = new ZappedSpikeProjectile(ModEntities.ZAPPED_SPIKE.get(), level);
        projectile.setPos(position.x(), position.y(), position.z());
        projectile.pickup = AbstractArrow.Pickup.ALLOWED;
        return projectile;
    }
}
