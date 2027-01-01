package net.plat12.essenceofminecraft.entity.smart;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig.Mobs.DynamicDifficulty;
import net.plat12.essenceofminecraft.entity.smart.goal.SmartGoal;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public record SmartAi(SmartBehaviour behaviour, int smartness) {
    private static final int LOWEST = 1;
    private static final int HIGHEST = 3;

    public static final Codec<SmartAi> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SmartBehaviour.CODEC.fieldOf("behaviour").forGetter(SmartAi::behaviour),
            Codec.intRange(LOWEST, HIGHEST).fieldOf("smartness").forGetter(SmartAi::smartness)
    ).apply(instance, SmartAi::new));

    public static @Nullable SmartAi of(Mob mob) {
        return mob.getExistingDataOrNull(ModDataAttachments.SMART_AI);
    }

    public static void grantOnJoin(Mob mob, DifficultyInstance difficulty) {
        if (DynamicDifficulty.ENABLED.getAsBoolean() && mob instanceof PathfinderMob && mob instanceof Enemy) {
            mob.setData(ModDataAttachments.SMART_AI_DIFFICULTY, difficulty.getEffectiveDifficulty());
        }
    }

    public static void applyOnJoin(Mob mob) {
        Float difficulty = mob.getExistingDataOrNull(ModDataAttachments.SMART_AI_DIFFICULTY);
        if (difficulty != null) {
            mob.removeData(ModDataAttachments.SMART_AI_DIFFICULTY);
            tryGrantSmartAi(mob, difficulty);
        }
        addSmartGoal(mob);
    }

    private static void tryGrantSmartAi(Mob mob, float difficulty) {

        List<SmartBehaviour> options = Arrays.stream(SmartBehaviour.values())
                .filter(behaviour -> behaviour.isEnabled() && behaviour.canBeUsedBy(mob))
                .toList();
        if (options.isEmpty()) return;

        RandomSource random = mob.getRandom();
        double chance = getProgressBetween(difficulty, DynamicDifficulty.START_DIFFICULTY.getAsDouble(), DynamicDifficulty.FULL_DIFFICULTY.getAsDouble())
                * DynamicDifficulty.MAX_CHANCE.getAsDouble()
                * DynamicDifficulty.CHANCE_MULTIPLIER.getAsDouble();
        if (random.nextDouble() >= chance) return;

        SmartBehaviour behaviour = options.get(random.nextInt(options.size()));
        mob.setData(ModDataAttachments.SMART_AI, new SmartAi(behaviour, getRandomSmartness(difficulty, random)));
    }

    private static void addSmartGoal(Mob mob) {
        SmartAi ai = of(mob);
        if (ai == null || !(mob instanceof PathfinderMob pathfinder)
                || mob.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof SmartGoal)) return;

        SmartGoal goal = ai.behaviour.createGoal(pathfinder, ai);
        if (goal != null) {
            mob.goalSelector.addGoal(1, goal);
        }
    }

    public static void copyToConvertedMob(Mob original, Mob outcome) {
        SmartAi ai = of(original);
        if (ai == null || !ai.behaviour.canBeUsedBy(outcome)) return;
        outcome.setData(ModDataAttachments.SMART_AI, ai);
        addSmartGoal(outcome);
    }

    private static int getRandomSmartness(float difficulty, RandomSource random) {
        double progress = getProgressBetween(difficulty, DynamicDifficulty.SMARTNESS_START_DIFFICULTY.getAsDouble(),
                DynamicDifficulty.SMARTNESS_FULL_DIFFICULTY.getAsDouble());
        int smartness = (int) Math.round(LOWEST + random.nextDouble() * progress * (HIGHEST - LOWEST));
        return Math.min(smartness, DynamicDifficulty.MAX_SMARTNESS.getAsInt());
    }

    private static double getProgressBetween(double value, double start, double end) {
        if (end <= start) return value >= end ? 1 : 0;
        return Math.clamp((value - start) / (end - start), 0, 1);
    }

    public double scaleWithSmartness(Lerpable value) {
        return value.getValueAt((double) (smartness - LOWEST) / (HIGHEST - LOWEST));
    }
}
