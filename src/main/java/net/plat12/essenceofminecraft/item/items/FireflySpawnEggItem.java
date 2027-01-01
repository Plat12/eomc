package net.plat12.essenceofminecraft.item.items;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.block.blocks.functional.FireflyJarBlock.FireflyVariant;
import net.plat12.essenceofminecraft.util.misc.FireflySwarmManager;

public class FireflySpawnEggItem extends Item {
    public static final int SPAWNED_FIREFLIES = 8;

    public FireflySpawnEggItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel level) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            Vec3 center = Vec3.atCenterOf(pos);
            if (FireflySwarmManager.countNear(level, center, FireflySwarmManager.VIEW_RANGE)
                    >= FireflySwarmManager.MAX_FIREFLIES) {
                return InteractionResult.PASS;
            }
            FireflySwarmManager.spawnSwarm(level, center, FireflyVariant.byBiome(level.getBiome(pos).key()), SPAWNED_FIREFLIES, 1, false);
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.SUCCESS;
    }
}
