package net.plat12.essenceofminecraft.item.items.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import org.jspecify.annotations.NonNull;

import static net.plat12.essenceofminecraft.util.ModUtils.isMoving;


public class ClimbingPickItem extends Item {
    private static final int TIME_UNTIL_BREAK = 300;
    private static final int FROSTBITES_UNTIL_TWO_PICKS = 8;
    private static final float DROP_CHANCE = 1f / (FROSTBITES_UNTIL_TWO_PICKS - 0.25f);
    public ClimbingPickItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties p_204112_) {
        super(p_204112_.hoe(material, attackDamage, attackSpeed));
    }


    public static boolean hasClimbingPicks(LivingEntity entity) {
        return !entity.isSpectator()
                && entity.getMainHandItem().is(ModItems.CLIMBING_PICK)
                && entity.getOffhandItem().is(ModItems.CLIMBING_PICK);
    }

    public static boolean isClimbingWithPicks(LivingEntity entity) {
        if (!hasClimbingPicks(entity)) {
            return false;
        }

        if (!(entity instanceof Player)) return entity.horizontalCollision;

        Level level = entity.level();
        Direction facing = entity.getDirection();
        BlockPos pos = entity.blockPosition();
        BlockPos.MutableBlockPos check = new BlockPos.MutableBlockPos();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        int frontX = x + facing.getStepX();
        int frontZ = z + facing.getStepZ();
        int topY = y + 1;

        if (hasCollision(level, check.set(frontX, topY, frontZ))
                || (hasCollision(level, check.set(frontX, y, frontZ))
                && !entity.onGround()
                && !hasCollision(level, check.set(x, y - 1, z)))) return true;


        Direction cw = facing.getClockWise();
        Direction ccw = facing.getCounterClockWise();
        return hasCollision(level, check.set(frontX + cw.getStepX(), topY, frontZ + cw.getStepZ()))
                || hasCollision(level, check.set(frontX + ccw.getStepX(), topY, frontZ + ccw.getStepZ()));
    }

    private static boolean hasCollision(Level level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    public static void tickClimbingEffects(LivingEntity livingEntity) {
        Level level = livingEntity.level();
        if (!(level instanceof ServerLevel)) return;
        if (livingEntity.onGround() || !isMoving(livingEntity, 0.005)) return;
        if (!isClimbingWithPicks(livingEntity)) return;

        long counter = livingEntity.tickCount;

        if (counter % 20 == 0) {
            ItemStack mainHandItemStack = livingEntity.getMainHandItem();
            float damageChance = mainHandItemStack.getMaxDamage() / (float) TIME_UNTIL_BREAK;
            if (livingEntity.getRandom().nextFloat() < damageChance) {
                mainHandItemStack.hurtAndBreak(1, livingEntity, EquipmentSlot.MAINHAND);
                livingEntity.getOffhandItem().hurtAndBreak(1, livingEntity, EquipmentSlot.OFFHAND);
            }
        }

        if (counter % 6 == 0) {
            boolean isMainHand = counter % 12 == 0;
            if (!playClimbingEffects(level, livingEntity, isMainHand)
                    && playClimbingEffects(level, livingEntity, !isMainHand)) {
                isMainHand = !isMainHand;
            }


            InteractionHand hand = isMainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            livingEntity.swing(hand, livingEntity.getItemInHand(hand).getInteractAnimation(), true);
            if (livingEntity instanceof ServerPlayer player && player.getDeltaMovement().y > 0) {
                ModAdvancements.grantCriterion(player, "use_climbing_picks");
            }

        }
    }


    private static boolean playClimbingEffects(Level level, LivingEntity livingEntity, boolean isMainHand) {
        if (!(level instanceof ServerLevel serverLevel)) return false;
        BlockHitResult hitResult = getParticleHitResult(livingEntity, serverLevel, isMainHand);
        if (hitResult.getType() == HitResult.Type.MISS) return false;
        BlockPos particleBlockPos = hitResult.getBlockPos();
        BlockState particleBlockState = serverLevel.getBlockState(particleBlockPos);
        if (particleBlockState.isAir()) return false;
        Vec3 particlePos = hitResult.getLocation();
        BlockSoundSet soundSet = particleBlockState.getSounds(level, particleBlockPos, livingEntity);
        SoundHelper.sound(soundSet.hitSound()).at(particlePos).withPitch(1, 1.4f).play(level);
        SoundHelper.sound(soundSet.stepSound()).at(particlePos).withPitch(0.7f, 1.1f).play(level);
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, particleBlockState),
                particlePos.x, particlePos.y, particlePos.z,
                8, 0.1, 0.05, 0.1, 0.05);
        return true;
    }

    private static @NonNull BlockHitResult getParticleHitResult(LivingEntity livingEntity, ServerLevel serverLevel, boolean isMainHand) {
        boolean isRight = livingEntity instanceof Avatar avatar
                ? (avatar.getMainArm() == HumanoidArm.RIGHT) == isMainHand
                : isMainHand;
        Vec3 origin = livingEntity.getEyePosition().add(0, -0.25, 0);
        BlockHitResult lookResult = getBlockHitResult(livingEntity, serverLevel, livingEntity.getLookAngle(), origin, isRight);
        return lookResult.getType() == HitResult.Type.BLOCK ? lookResult
                : getBlockHitResult(livingEntity, serverLevel, Vec3.directionFromRotation(0, livingEntity.getYRot()), origin, isRight);
    }

    private static @NonNull BlockHitResult getBlockHitResult(LivingEntity livingEntity, ServerLevel serverLevel, Vec3 direction, Vec3 origin, boolean isRight) {
        origin = origin.add(direction.cross(new Vec3(0, 1, 0)).normalize().scale(isRight ? 0.4 : -0.4));
        return serverLevel.clip(new ClipContext(
                origin, origin.add(direction.scale(2)),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                livingEntity
        ));
    }

    public static void giveClimbingPicks(Mob mob) {
        mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.CLIMBING_PICK.get()));
        mob.setDropChance(EquipmentSlot.MAINHAND, DROP_CHANCE);
        mob.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.CLIMBING_PICK.get()));
        mob.setDropChance(EquipmentSlot.OFFHAND, DROP_CHANCE);
    }



}
