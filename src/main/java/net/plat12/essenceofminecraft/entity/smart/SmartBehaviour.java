package net.plat12.essenceofminecraft.entity.smart;

import com.mojang.serialization.Codec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig.Mobs.DynamicDifficulty;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig.Mobs.DynamicDifficulty.SmartBehaviours;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.entity.smart.goal.*;
import net.plat12.essenceofminecraft.entity.smart.goal.common.AmbushGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.common.DodgeGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.common.RetreatGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.common.TrackGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.melee.CutOffGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.melee.FlankGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.melee.HazardSenseGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.melee.HitAndRunGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.melee.OpportunistGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.melee.ShieldSenseGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.melee.SpreadOutGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.melee.TakeShelterGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.ranged.ClearShotGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.ranged.KeepDistanceGoal;
import net.plat12.essenceofminecraft.entity.smart.goal.ranged.PatientShotGoal;
import net.plat12.essenceofminecraft.util.misc.AutoStringRepresentable;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

public enum SmartBehaviour implements AutoStringRepresentable {
    FLANK(ModTags.Entities.CAN_FLANK, SmartBehaviours.FLANK, FlankGoal::new),
    AMBUSH(ModTags.Entities.CAN_AMBUSH, SmartBehaviours.AMBUSH, AmbushGoal::new),
    DODGE(ModTags.Entities.CAN_DODGE, SmartBehaviours.DODGE, DodgeGoal::new),
    KEEP_DISTANCE(ModTags.Entities.CAN_KEEP_DISTANCE, SmartBehaviours.KEEP_DISTANCE, KeepDistanceGoal::new),
    LEAD_SHOTS(ModTags.Entities.CAN_LEAD_SHOTS, SmartBehaviours.LEAD_SHOTS, null),
    TRACK(ModTags.Entities.CAN_TRACK, SmartBehaviours.TRACK, TrackGoal::new),
    RETREAT(ModTags.Entities.CAN_RETREAT, SmartBehaviours.RETREAT, RetreatGoal::new),
    TAKE_SHELTER(ModTags.Entities.CAN_TAKE_SHELTER, SmartBehaviours.TAKE_SHELTER, TakeShelterGoal::new),
    SHIELD_SENSE(ModTags.Entities.CAN_SHIELD_SENSE, SmartBehaviours.SHIELD_SENSE, ShieldSenseGoal::new),
    CUT_OFF(ModTags.Entities.CAN_CUT_OFF, SmartBehaviours.CUT_OFF, CutOffGoal::new),
    HIT_AND_RUN(ModTags.Entities.CAN_HIT_AND_RUN, SmartBehaviours.HIT_AND_RUN, HitAndRunGoal::new),
    OPPORTUNIST(ModTags.Entities.CAN_OPPORTUNIST, SmartBehaviours.OPPORTUNIST, OpportunistGoal::new),
    CLEAR_SHOT(ModTags.Entities.CAN_CLEAR_SHOT, SmartBehaviours.CLEAR_SHOT, ClearShotGoal::new),
    HAZARD_SENSE(ModTags.Entities.CAN_HAZARD_SENSE, SmartBehaviours.HAZARD_SENSE, HazardSenseGoal::new),
    PATIENT_SHOT(ModTags.Entities.CAN_PATIENT_SHOT, SmartBehaviours.PATIENT_SHOT, PatientShotGoal::new),
    SPREAD_OUT(ModTags.Entities.CAN_SPREAD_OUT, SmartBehaviours.SPREAD_OUT, SpreadOutGoal::new);

    public static final Codec<SmartBehaviour> CODEC = StringRepresentable.fromEnum(SmartBehaviour::values);

    private final TagKey<EntityType<?>> users;
    private final BooleanValue enabled;
    private final @Nullable BiFunction<PathfinderMob, SmartAi, SmartGoal> goal;

    SmartBehaviour(TagKey<EntityType<?>> users, BooleanValue enabled,
                   @Nullable BiFunction<PathfinderMob, SmartAi, SmartGoal> goal) {
        this.users = users;
        this.enabled = enabled;
        this.goal = goal;
    }

    public boolean isEnabled() {
        return DynamicDifficulty.ENABLED.getAsBoolean() && enabled.getAsBoolean();
    }

    public boolean canBeUsedBy(Mob mob) {
        if (!(mob instanceof PathfinderMob)) return false;
        if (isRanged()) return mob.is(users) || usesRangedWeapon(mob);
        return mob.is(users) && !(isMelee() && usesRangedWeapon(mob));
    }

    public boolean isRanged() {
        return switch (this) {
            case KEEP_DISTANCE, LEAD_SHOTS, CLEAR_SHOT, PATIENT_SHOT -> true;
            default -> false;
        };
    }

    public boolean isMelee() {
        return switch (this) {
            case FLANK, TAKE_SHELTER, SHIELD_SENSE, CUT_OFF, HIT_AND_RUN, OPPORTUNIST, HAZARD_SENSE, SPREAD_OUT -> true;
            default -> false;
        };
    }

    public static boolean usesRangedWeapon(Mob mob) {
        return mob instanceof RangedAttackMob && mob.isHolding(SmartBehaviour::isRangedWeapon);
    }

    public static boolean isRangedWeapon(ItemStack stack) {
        return stack.getItem() instanceof ProjectileWeaponItem || stack.getItem() instanceof TridentItem;
    }

    public @Nullable SmartGoal createGoal(PathfinderMob mob, SmartAi ai) {
        return goal == null ? null : goal.apply(mob, ai);
    }
}
