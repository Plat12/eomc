package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.entity.entities.projectile.BouncingBallProjectile;

import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.util.ModUtils.floatInRange;

public class BouncingBallItem extends Item implements ProjectileItem {
    private final Supplier<EntityType<BouncingBallProjectile>> ballType;

    public BouncingBallItem(Properties properties, Supplier<EntityType<BouncingBallProjectile>> ballType) {
        super(properties);
        this.ballType = ballType;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        BouncingBallProjectile.shoot(this.ballType.get(), level, player, floatInRange(0.8f, 2f, player.getRandom()));
        if (!player.hasInfiniteMaterials()) {
            player.getItemInHand(hand).shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BouncingBallProjectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        BouncingBallProjectile projectile = new BouncingBallProjectile(this.ballType.get(), level);
        projectile.setPos(position.x(), position.y(), position.z());
        return projectile;
    }
}
