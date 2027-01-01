package net.plat12.essenceofminecraft.item.model;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.plat12.essenceofminecraft.util.ModUtils;
import org.jetbrains.annotations.Nullable;

public class DepthSensorProperty extends NeedleDirectionHelper implements RangeSelectItemModelProperty {
    public static final int RANGE_UPPER_LIMIT = 192;
    public static final int RANGE_LOWER_LIMIT = -64;
    public static final MapCodec<DepthSensorProperty> MAP_CODEC = MapCodec.unit(DepthSensorProperty::new);

    private final NeedleDirectionHelper.Wobbler wobbler;
    private final NeedleDirectionHelper.Wobbler noTargetWobbler;
    private final RandomSource random = RandomSource.create();

    public DepthSensorProperty() {
        super(true);
        this.wobbler = this.newWobbler(0.8F);
        this.noTargetWobbler = clampedWobbler(0.8F);
    }

    public static NeedleDirectionHelper.Wobbler clampedWobbler(final float scale) {
        return new NeedleDirectionHelper.Wobbler() {
            private static final float EPSILON = 0.01f;
            private float rotation;
            private float deltaRotation;
            private long lastUpdateTick;

            @Override
            public float rotation() {
                return this.rotation;
            }

            @Override
            public boolean shouldUpdate(long p_387925_) {
                return this.lastUpdateTick != p_387925_;
            }

            @Override
            public void update(long p_387682_, float p_388243_) {
                this.lastUpdateTick = p_387682_;
                float targetDiff = p_388243_ - this.rotation;

                this.deltaRotation += targetDiff * 0.1F;
                this.deltaRotation = this.deltaRotation * scale;

                float newRotation = this.rotation + this.deltaRotation;

                this.rotation = Math.clamp(newRotation, 0.0F + EPSILON, 1.0F - EPSILON);
            }
        };
    }

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        return level != null ? calculate(stack, level, seed, owner) : 0f;
    }

    @Override
    protected float calculate(ItemStack stack, ClientLevel level, int seed, @Nullable ItemOwner owner) {
        long gameTime = level.getGameTime();

        if (!(level.dimension() == Level.OVERWORLD)) {
            return getRandomlySpinningRotation(gameTime);
        }

        if (this.wobbler.shouldUpdate(gameTime)) {
            double y = owner != null
                    ? owner.asLivingEntity() instanceof Entity entity
                    ? entity.getY() : owner.position().y
                    : ModUtils.MC.getPlayer().position().y;
            int clampedY = Math.clamp(Math.round(y), RANGE_LOWER_LIMIT, RANGE_UPPER_LIMIT);

            float normalized;
            if (clampedY < 64) {
                normalized = (clampedY - RANGE_LOWER_LIMIT) / (float) (64 - RANGE_LOWER_LIMIT) * 0.75f;
            } else {
                normalized = 0.75f + (clampedY - 64) / (float) (RANGE_UPPER_LIMIT - 64) * 0.25f;
            }

            float epsilon = 0.02f;
            normalized = epsilon + normalized * (1.0f - 2 * epsilon);
            this.wobbler.update(gameTime, normalized);
        }
        return this.wobbler.rotation();
    }

    private float getRandomlySpinningRotation(long gameTime) {
        if (this.noTargetWobbler.shouldUpdate(gameTime)) {
            this.noTargetWobbler.update(gameTime, this.random.nextFloat());
        }

        return this.noTargetWobbler.rotation();
    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
        return MAP_CODEC;
    }
}