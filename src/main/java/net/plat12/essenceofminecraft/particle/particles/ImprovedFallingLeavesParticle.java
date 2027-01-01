package net.plat12.essenceofminecraft.particle.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;


public class ImprovedFallingLeavesParticle extends SingleQuadParticle {

    private final Leaf style;
    private final float fallSpeed;
    private final float swaySpeed;
    private final float turnSpeed;
    private final float fallingLean;
    private final float restingLean;
    private float spinSpeed;
    private float swayProgress;
    private float glideSpeed = 0;
    private float heading;
    private float oHeading;
    private float tilt = 0;
    private float oTilt = 0;
    private float settling = 0;
    private float oSettling = 0;
    private Vec3 drift = Vec3.ZERO;
    private boolean isLying = false;
    private boolean isFloating = false;

    public ImprovedFallingLeavesParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, Leaf style, RandomSource randomSource) {
        super(level, x, y, z, sprites.get(randomSource));
        this.style = style;
        this.fallSpeed = style.fallSpeed * (0.85F + this.random.nextFloat() * 0.3F);
        this.swaySpeed = Mth.TWO_PI / (style.swayDuration * (0.8F + this.random.nextFloat() * 0.4F));
        this.spinSpeed = style.spinSpeed * (this.random.nextBoolean() ? 1 : -1);
        this.turnSpeed = (this.random.nextFloat() - 0.5F) * 0.04F;
        this.fallingLean = 0.5F + this.random.nextFloat() * 0.4F;
        this.restingLean = 0.3F + this.random.nextFloat() * 0.25F;
        this.swayProgress = this.random.nextBoolean() ? 0 : Mth.PI;
        this.heading = this.random.nextFloat() * Mth.TWO_PI;
        this.oHeading = this.heading;
        this.roll = this.random.nextFloat() * Mth.TWO_PI;
        this.oRoll = this.roll;

        this.lifetime = 500;
        this.quadSize = style.size * (this.random.nextBoolean() ? 0.05F : 0.075F);
        this.setSize(this.quadSize, this.quadSize);
    }


    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.oHeading = this.heading;
        this.oTilt = this.tilt;
        this.oRoll = this.roll;
        this.oSettling = this.settling;
        this.settling = Mth.lerp(0.2F, this.settling, this.isLying || this.isFloating ? 1 : 0);

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        if (this.isLying) {
            this.tilt *= 0.7F;
            return;
        }

        BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
        FluidState fluid = this.level.getFluidState(pos);
        if (fluid.is(FluidTags.WATER)
                && this.y <= pos.getY() + fluid.getHeight(this.level, pos) + (this.isFloating ? 0.1 : 0)) {
            this.floatOnWater(pos, fluid);
        } else {
            this.isFloating = false;
            this.glideDown(pos);
        }
        this.move(this.xd, this.yd, this.zd);

        if (this.onGround) {
            this.isLying = true;
            this.lifetime = this.age + this.random.nextIntBetweenInclusive(80, 120);
            this.setPos(this.x, this.y + 0.01 + this.quadSize * Mth.sin(this.restingLean), this.z);
        }
    }

    private void glideDown(BlockPos pos) {
        this.swayProgress += this.swaySpeed;
        float sway = Mth.sin(this.swayProgress);
        this.tilt = Mth.lerp(0.3F, this.tilt, this.style.swayAngle * sway);
        this.heading += this.turnSpeed;
        this.roll += this.spinSpeed;

        this.glideSpeed = this.glideSpeed * 0.92F + Mth.sin(this.tilt) * this.style.glideStrength;
        this.drift = this.drift.lerp(this.getWindAt(pos).scale(this.style.windInfluence), 0.08);

        this.xd = this.drift.x + Mth.cos(this.heading) * this.glideSpeed;
        this.zd = this.drift.z - Mth.sin(this.heading) * this.glideSpeed;
        this.yd = Mth.lerp(0.15, this.yd, -this.fallSpeed * (0.6F + 0.7F * Math.abs(sway)));
    }

    private void floatOnWater(BlockPos pos, FluidState fluid) {
        if (!this.isFloating) {
            this.isFloating = true;
            this.lifetime = Math.min(this.lifetime, this.age + this.random.nextIntBetweenInclusive(200, 300));
        }
        this.tilt = Mth.lerp(0.15F, this.tilt, Mth.sin(this.age * 0.12F) * 0.08F);
        this.spinSpeed *= 0.95F;
        this.roll += this.spinSpeed + this.turnSpeed * 0.3F;
        this.glideSpeed *= 0.9F;

        Vec3 current = fluid.getFlow(this.level, pos).scale(0.05).add(this.getWindAt(pos).scale(0.3));
        this.drift = this.drift.lerp(current, 0.1);
        this.xd = this.drift.x;
        this.zd = this.drift.z;
        double surface = pos.getY() + fluid.getHeight(this.level, pos) + 0.01 + this.quadSize * 0.3
                + Mth.sin(this.age * 0.08F) * 0.004;
        this.yd = (surface - this.y) * 0.3;
    }

    private Vec3 getWindAt(BlockPos pos) {
        double time = this.level.getGameTime();
        double angle = Math.sin(time * 0.00031) * 2 + Math.sin(time * 0.00073) * 1.3;
        double gustTime = time - (pos.getX() + pos.getZ()) * 2;
        double gust = Math.max(Math.sin(gustTime * 0.013) + Math.sin(gustTime * 0.0047) - 0.9, 0);
        float rain = this.level.getRainLevel(1);
        double strength = 0.01 + gust * 0.045 * (1 + rain) + rain * 0.02 + this.level.getThunderLevel(1) * 0.03;
        double shelter = Math.min(this.level.getBrightness(LightLayer.SKY, pos) / 8D, 1);
        return new Vec3(Math.cos(angle), 0, Math.sin(angle)).scale(strength * shelter);
    }


    @Override
    public FacingCameraMode getFacingCameraMode() {
        return (quaternionf, camera, partialTick) -> {
            float settled = Mth.lerp(partialTick, this.oSettling, this.settling);
            quaternionf.rotationY(Mth.lerp(partialTick, this.oHeading, this.heading))
                    .rotateZ(-Mth.lerp(partialTick, this.oTilt, this.tilt))
                    .rotateX(Mth.HALF_PI + Mth.lerp(settled, this.fallingLean, this.restingLean));

            Vector3f toCamera = camera.position().subtract(this.x, this.y, this.z).normalize().toVector3f();
            Vector3f normal = new Vector3f(0, 0, 1).rotate(quaternionf);
            if (normal.dot(toCamera) < 0) {
                normal.negate();
            }
            float missingAngle = 0.45F - (float) Math.asin(Math.min(normal.dot(toCamera), 1));
            if (missingAngle > 0) {
                Vector3f axis = normal.cross(toCamera).normalize();
                quaternionf.premul(new Quaternionf().rotationAxis(missingAngle * settled, axis));
            }
        };
    }

    @Override
    protected void extractRotatedQuad(QuadParticleRenderState renderState, Quaternionf rotation, float x, float y, float z, float partialTick) {
        super.extractRotatedQuad(renderState, rotation, x, y, z, partialTick);
        Quaternionf backRotation = new Quaternionf(rotation).rotateY(Mth.PI);
        renderState.add(this.getLayer(), x, y, z, backRotation.x, backRotation.y, backRotation.z, backRotation.w, this.getQuadSize(partialTick),
                this.getU1(), this.getU0(), this.getV0(), this.getV1(),
                ARGB.colorFromFloat(this.alpha, this.rCol, this.gCol, this.bCol), this.getLightCoords(partialTick));
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }


    public record UntintedProvider(SpriteSet sprites, Leaf style) implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel clientLevel, double x, double y, double z, double dx, double dy, double dz, RandomSource randomSource) {
            return new ImprovedFallingLeavesParticle(clientLevel, x, y, z, this.sprites, this.style, randomSource);
        }
    }


    public record TintedLeavesProvider(SpriteSet sprites, Leaf style) implements ParticleProvider<ColorParticleOption> {

        @Override
        public Particle createParticle(ColorParticleOption option, ClientLevel clientLevel, double x, double y, double z, double dx, double dy, double dz, RandomSource randomSource) {
            ImprovedFallingLeavesParticle p = new ImprovedFallingLeavesParticle(clientLevel, x, y, z, this.sprites, this.style, randomSource);
            p.setColor(option.getRed(), option.getGreen(), option.getBlue());
            p.setAlpha(option.getAlpha());
            return p;
        }
    }
}
