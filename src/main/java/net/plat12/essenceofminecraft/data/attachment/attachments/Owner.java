package net.plat12.essenceofminecraft.data.attachment.attachments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.entity.goal.ThrallAssistGoal;
import net.plat12.essenceofminecraft.entity.goal.ThrallFollowGoal;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public record Owner(EntityReference<LivingEntity> reference, long expirationTime) {

    public static final Codec<Owner> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EntityReference.<LivingEntity>codec().fieldOf("ownerId").forGetter(Owner::reference),
            Codec.LONG.fieldOf("expirationTime").forGetter(Owner::expirationTime)
    ).apply(instance, Owner::new));

    public static void set(Mob thrall, LivingEntity owner, long duration) {
        thrall.setData(ModDataAttachments.OWNER,
                new Owner(EntityReference.of(owner), thrall.level().getGameTime() + duration));
        addThrallGoals(thrall);
    }

    public static void remove(LivingEntity thrall) {
        thrall.removeData(ModDataAttachments.OWNER);
    }

    public static @Nullable Owner of(LivingEntity entity) {
        Owner owner = entity.getExistingDataOrNull(ModDataAttachments.OWNER);
        return owner == null || entity.level().getGameTime() > owner.expirationTime ? null : owner;
    }

    public static @Nullable LivingEntity getOwner(LivingEntity thrall) {
        Owner owner = of(thrall);
        if (owner == null) return null;
        LivingEntity entity = EntityReference.getLivingEntity(owner.reference, thrall.level());
        return entity != null && entity.isAlive() && entity.level() == thrall.level() ? entity : null;
    }

    public static boolean isOwnedBy(LivingEntity thrall, LivingEntity owner) {
        Owner data = of(thrall);
        return data != null && data.reference.matches(owner);
    }

    public static boolean areAllied(LivingEntity first, LivingEntity second) {
        Owner firstOwner = of(first);
        Owner secondOwner = of(second);
        if (firstOwner == null && secondOwner == null) return false;
        UUID firstId = getOwnerId(first, firstOwner);
        UUID secondId = getOwnerId(second, secondOwner);
        return second.getUUID().equals(firstId) || first.getUUID().equals(secondId)
                || firstId != null && firstId.equals(secondId);
    }

    private static @Nullable UUID getOwnerId(LivingEntity entity, @Nullable Owner owner) {
        if (owner != null) return owner.reference.getUUID();
        return entity instanceof OwnableEntity pet && pet.getOwnerReference() != null
                ? pet.getOwnerReference().getUUID() : null;
    }

    public static void restoreThrall(Mob mob) {
        if (!mob.hasData(ModDataAttachments.OWNER)) return;
        if (of(mob) == null) {
            remove(mob);
        } else {
            addThrallGoals(mob);
        }
    }

    private static void addThrallGoals(Mob thrall) {
        if (thrall.targetSelector.getAvailableGoals().stream()
                .anyMatch(goal -> goal.getGoal() instanceof ThrallAssistGoal)) return;
        thrall.targetSelector.addGoal(0, new ThrallAssistGoal(thrall));
        thrall.goalSelector.addGoal(1, new ThrallFollowGoal(thrall, 1.2));
    }
}
