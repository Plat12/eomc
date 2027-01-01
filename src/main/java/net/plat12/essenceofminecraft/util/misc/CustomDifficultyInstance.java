package net.plat12.essenceofminecraft.util.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;

public class CustomDifficultyInstance extends DifficultyInstance {
    public static final ResourceKey<NormalNoise> DIFFICULTY_NOISE =
            ResourceKey.create(Registries.NOISE, EssenceOfMinecraft.modIdentifier("difficulty"));
    public static final int HARD_THRESHOLD = Difficulty.HARD.ordinal();
    private final float multiplier;

    public CustomDifficultyInstance(Difficulty base, long levelTime, long chunkInhabitedTime, float moonPhaseFactor, float multiplier) {
        super(base, levelTime, chunkInhabitedTime, moonPhaseFactor);
        this.multiplier = multiplier;
    }

    public static DifficultyInstance at(ServerLevel level, BlockPos pos, boolean worldGenRegion) {
        long chunkTime = 0L;
        float moonPhase = 0f;
        if (level.hasChunkAt(pos)) {
            chunkTime = worldGenRegion ? chunkTime : level.getChunkAt(pos).getInhabitedTime();
            moonPhase = level.getMoonBrightness(pos);
        }
        if (!ModConfig.Mobs.DynamicDifficulty.ENABLED.getAsBoolean()) {
            return new DifficultyInstance(level.getDifficulty(), level.getOverworldClockTime(), chunkTime, moonPhase);
        }
        int y = pos.getY();
        int seaLevel = level.getSeaLevel();
        float progress = 0.0f;
        if (level.dimension() == Level.NETHER || level.dimension() == Level.END) {
            float noise = level.getChunkSource().randomState().getOrCreateNoise(DIFFICULTY_NOISE).get(pos.getX(), pos.getZ());
            progress = Math.clamp(0.5f + 0.75f * noise, 0.0f, 1.0f);
        } else if (y < seaLevel) {
            int maxDistance = seaLevel - level.getMinY();
            progress = (float) Math.min(seaLevel - y, maxDistance) / maxDistance;
        }
        float multiplier =
                1.0f + progress * ((float) ModConfig.Mobs.DynamicDifficulty.DEPTH_MULTIPLIER.getAsDouble() - 1);
        return new CustomDifficultyInstance(level.getDifficulty(), level.getOverworldClockTime(), chunkTime, moonPhase, multiplier);
    }

    @Override
    public float getEffectiveDifficulty() {
        return super.getEffectiveDifficulty() * multiplier;
    }

    @Override
    public boolean isHard() {
        return getEffectiveDifficulty() >= HARD_THRESHOLD;
    }

    @Override
    public boolean isHarderThan(float difficulty) {
        return getEffectiveDifficulty() > difficulty;
    }

    public boolean isHarderThan(DifficultyInstance other) {
        return this.getEffectiveDifficulty() > other.getEffectiveDifficulty();
    }

    @Override
    public float getSpecialMultiplier() {
        return 0.08f + Math.clamp((getEffectiveDifficulty() - 2.0F) / 2.0F, 0.0F, 1.0F);
    }
}
