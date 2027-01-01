package net.plat12.essenceofminecraft.block.entity.entities.blast;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.ValueInput;

public class StoredTicks {

    public static final Codec<StoredTicks> CODEC = Codec.DOUBLE.xmap(StoredTicks::new, StoredTicks::value);
    private double value;


    public StoredTicks(double value) {
        this.value = value;
    }

    public StoredTicks() {
        this(0.0D);
    }

    public double value() {
        return value;
    }

    public long longValue() {
        return (long) value;
    }

    public void set(double value) {
        this.value = value;
    }

    public void set(ValueInput input, String key) {
        set(input.read(key, CODEC).orElse(new StoredTicks()).value);
    }


    public void add(double ticks) {
        this.value += ticks;
    }

    public void subtract(double ticks) {
        add(-ticks);
    }

    public void addClamped(double ticks) {
        this.value = Math.max(0, this.value + ticks);
    }

    public long extractLong() {
        long whole = (long) value;
        value -= whole;
        return whole;
    }

    public boolean isPositive() {
        return value > 0;
    }

    public void reset() {
        value = 0;
    }
}