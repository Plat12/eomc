package net.plat12.essenceofminecraft.effect.effects;

import net.minecraft.world.effect.MobEffectCategory;

public abstract class XorYEffect extends BaseEffect {

    protected final boolean isX;

    public XorYEffect(MobEffectCategory pCategory, int pColor, boolean isX) {
        super(pCategory, pColor);
        this.isX = isX;
    }

    public final boolean isX() {
        return isX;
    }

    public final boolean isY() {
        return !isX;
    }
}
