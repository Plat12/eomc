package net.plat12.essenceofminecraft.util.misc.lerp;

import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;

import java.util.function.Function;

public class Lerpable {

    public static Codec<Lerpable> CODEC = Codec.DOUBLE.xmap(Lerpable::new, l -> pack(l.value, l.oldValue));

    private float value;
    private float oldValue;


    public Lerpable(float value) {
        this.value = value;
        this.oldValue = value;
    }

    public Lerpable() {
        this(0.0f);
    }

    private Lerpable(double packed) {
        float[] unpacked = unpack(packed);
        value = unpacked[0];
        oldValue = unpacked[1];
    }

    private static double pack(float value, float oldValue) {
        int bits1 = Float.floatToIntBits(value);
        int bits2 = Float.floatToIntBits(oldValue);
        long packed = ((long) bits1 << 32) | (bits2 & 0xFFFFFFFFL);
        return Double.longBitsToDouble(packed);
    }

    public static float[] unpack(double d) {
        long packed = Double.doubleToLongBits(d);
        int bits1 = (int) (packed >> 32);
        int bits2 = (int) packed;
        return new float[]{Float.intBitsToFloat(bits1), Float.intBitsToFloat(bits2)};
    }

    public void setOld() {
        oldValue = value;
    }

    public float get() {
        return value;
    }

    public float get(float lerp) {
        return Mth.lerp(lerp, oldValue, value);
    }

    public void set(float value) {
        this.value = Math.abs(value) < 1.0E-6 ? 0.0f : value;
    }


    public void setForced(float value) {
        this.value = this.oldValue = value;
    }

    public void reset() {
        setForced(0.0f);
    }


    public void set(Function<Float, Float> action) {
        this.set(action.apply(value));
    }

    public void add(float value) {
        set(this.value + value);
    }

    public void sub(float value) {
        add(-value);
    }

    public void mul(float value) {
        set(this.value * value);
    }

    public void div(float value) {
        set(this.value / value);
    }

    public void wrap(float modulo) {
        set(value % modulo);
    }

    public void wrap() {
        wrap(1.0f);
    }

    public void clamp(float min, float max) {
        value = Math.clamp(value, min, max);
    }


}