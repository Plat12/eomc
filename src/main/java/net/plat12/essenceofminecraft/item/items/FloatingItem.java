package net.plat12.essenceofminecraft.item.items;


import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;


public class FloatingItem extends Item {
    public FloatingItem(Properties p_i48487_1_) {
        super(p_i48487_1_);
    }

    public static boolean floating(ItemStack stack, ItemEntity entity) {
        entity.setNoGravity(true);
        if (entity.getAge() > 100) {
            Player closestPlayer = entity.level().getNearestPlayer(entity, 24);

            if (closestPlayer != null) {
                Vec3 playerPos = closestPlayer.getEyePosition();
                Vec3 thisPos = entity.position();
                Vec3 direction = playerPos.subtract(thisPos).normalize();
                double distance = playerPos.distanceTo(thisPos);
                Vec3 velocity = direction.scale(Math.pow(1.1, distance) / 20d);
                entity.setDeltaMovement(velocity);
            }
        } else {
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.95));
        }

        return false;
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        return floating(stack, entity);
    }
}
