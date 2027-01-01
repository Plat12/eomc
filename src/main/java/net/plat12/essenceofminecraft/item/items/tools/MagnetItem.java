package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;

public class MagnetItem extends Item {
    public MagnetItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        Vec3 start = player.getEyePosition();
        Vec3 end = level.clip(new ClipContext(start, start.add(player.getLookAngle().scale(64)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult result = ProjectileUtil.getEntityHitResult(level, player, start, end, new AABB(start, end).inflate(1),
                e -> e instanceof ItemEntity, 0.5f);
        if (!(result != null && result.getEntity() instanceof ItemEntity item)) return InteractionResult.CONSUME;

        if (!level.isClientSide()) {
            Vec3 target = new Vec3(
                    player.getX(),
                    player.getY() + player.getBbHeight() * 0.5 - item.getBbHeight() * 0.5,
                    player.getZ());
            Vec3 from = item.position();

            int ticks = Math.clamp(8 + (int) (from.distanceTo(target) * 1.5), 4, 12);
            double k = (1.0 - Math.pow(0.98, ticks)) / 0.02;
            Vec3 diff = target.subtract(from);
            item.setDeltaMovement(new Vec3(diff.x / k, (diff.y + 2 * ticks) / k - 1.96, diff.z / k));
            item.setOnGround(false);
            item.syncVelocity = true;
            item.needsSync = true;
            item.setNoPickUpDelay();
            player.getItemInHand(hand).hurtAndBreak(1, player, hand);
            if (player instanceof ServerPlayer p) {
                ModAdvancements.grantCriterion(p, "use_magnet");
            }
        }
        return InteractionResult.SUCCESS;
    }


}
