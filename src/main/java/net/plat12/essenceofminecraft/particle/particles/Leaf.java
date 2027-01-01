package net.plat12.essenceofminecraft.particle.particles;

public enum Leaf {
    OAK(2, 0.045F, 0.7F, 45, 0.01F, 0.03F, 1),
    BIRCH(2, 0.045F, 0.3F, 50, 0.005F, 0.35F, 1.2F),
    SPRUCE(2, 0.085F, 0.15F, 30, 0.003F, 0.05F, 0.4F),
    JUNGLE(2.4F, 0.07F, 0.45F, 70, 0.01F, 0.015F, 0.6F),
    ACACIA(2, 0.05F, 0.6F, 35, 0.01F, 0.08F, 1),
    MANGROVE(2, 0.06F, 0.5F, 55, 0.01F, 0.03F, 0.7F),
    CHERRY(1, 0.035F, 0.9F, 28, 0.014F, 0.06F, 1.5F),
    PALE_OAK(2, 0.035F, 0.6F, 60, 0.01F, 0.02F, 1),
    AZALEA(2, 0.045F, 0.7F, 40, 0.01F, 0.04F, 1),
    POPLAR(2, 0.04F, 0.85F, 20, 0.012F, 0.1F, 1.3F);

    public final float size;
    public final float fallSpeed;
    public final float swayAngle;
    public final float swayDuration;
    public final float glideStrength;
    public final float spinSpeed;
    public final float windInfluence;

    Leaf(float size, float fallSpeed, float swayAngle, float swayDuration, float glideStrength, float spinSpeed, float windInfluence) {
        this.size = size;
        this.fallSpeed = fallSpeed;
        this.swayAngle = swayAngle;
        this.swayDuration = swayDuration;
        this.glideStrength = glideStrength;
        this.spinSpeed = spinSpeed;
        this.windInfluence = windInfluence;
    }
}
