package net.plat12.essenceofminecraft.particle.particles.cube;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CubeParticle extends SingleQuadParticle {

    protected float quadSizeo;
    protected float alphao;
    protected float rColo;
    protected float bColo;
    protected float gColo;

    public CubeParticle(ClientLevel level, double x, double y, double z,
                        double xSpeed, double ySpeed, double zSpeed,
                        TextureAtlasSprite sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, sprite);
        quadSizeo = quadSize;
        alphao = alpha;
        rColo = rCol;
        bColo = bCol;
        gColo = gCol;


    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ > lifetime) {
            this.remove();
            return;
        }

        if (this.removed) return;


        this.yd -= this.gravity;
        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;

        this.move(this.xd, this.yd, this.zd);

        if (this.onGround) {
            this.xd *= 0.7F;
            this.zd *= 0.7F;
        }
    }


    @Override
    public void extract(QuadParticleRenderState reusedState, Camera camera, float partialTick) {
        Quaternionf orientation = new Quaternionf();


        Vec3 cameraPos = camera.position();
        float x = (float) (Mth.lerp(partialTick, this.xo, this.x) - cameraPos.x());
        float y = (float) (Mth.lerp(partialTick, this.yo, this.y) - cameraPos.y());
        float z = (float) (Mth.lerp(partialTick, this.zo, this.z) - cameraPos.z());

        float alpha = Mth.lerp(partialTick, alphao, this.alpha);
        float red = Mth.lerp(partialTick, rColo, rCol);
        float green = Mth.lerp(partialTick, gColo, gCol);
        float blue = Mth.lerp(partialTick, bColo, bCol);
        int color = ARGB.colorFromFloat(alpha, red, green, blue);
        int lightColor = this.getLightCoords(partialTick);

        float halfSize = Mth.lerp(partialTick, quadSizeo, quadSize);

        renderCubeFaces(reusedState, orientation, x, y, z, halfSize, color, lightColor);
    }

    protected void renderCubeFaces(QuadParticleRenderState reusedState, Quaternionf baseOrientation,
                                   float x, float y, float z, float halfSize,
                                   int color, int lightColor) {

        Quaternionf frontOrientation = new Quaternionf(baseOrientation);
        Vector3f frontOffset = new Vector3f(0, 0, halfSize);
        baseOrientation.transform(frontOffset);
        addQuad(reusedState, x + frontOffset.x, y + frontOffset.y, z + frontOffset.z,
                frontOrientation, halfSize, color, lightColor);

        Quaternionf backOrientation = new Quaternionf(baseOrientation);
        backOrientation.mul(new Quaternionf().rotateY((float) Math.PI));
        Vector3f backOffset = new Vector3f(0, 0, -halfSize);
        baseOrientation.transform(backOffset);
        addQuad(reusedState, x + backOffset.x, y + backOffset.y, z + backOffset.z,
                backOrientation, halfSize, color, lightColor);

        Quaternionf rightOrientation = new Quaternionf(baseOrientation);
        rightOrientation.mul(new Quaternionf().rotateY((float) Math.PI / 2));
        Vector3f rightOffset = new Vector3f(halfSize, 0, 0);
        baseOrientation.transform(rightOffset);
        addQuad(reusedState, x + rightOffset.x, y + rightOffset.y, z + rightOffset.z,
                rightOrientation, halfSize, color, lightColor);

        Quaternionf leftOrientation = new Quaternionf(baseOrientation);
        leftOrientation.mul(new Quaternionf().rotateY((float) -Math.PI / 2));
        Vector3f leftOffset = new Vector3f(-halfSize, 0, 0);
        baseOrientation.transform(leftOffset);
        addQuad(reusedState, x + leftOffset.x, y + leftOffset.y, z + leftOffset.z,
                leftOrientation, halfSize, color, lightColor);

        Quaternionf topOrientation = new Quaternionf(baseOrientation);
        topOrientation.mul(new Quaternionf().rotateX((float) -Math.PI / 2));
        Vector3f topOffset = new Vector3f(0, halfSize, 0);
        baseOrientation.transform(topOffset);
        addQuad(reusedState, x + topOffset.x, y + topOffset.y, z + topOffset.z,
                topOrientation, halfSize, color, lightColor);

        Quaternionf bottomOrientation = new Quaternionf(baseOrientation);
        bottomOrientation.mul(new Quaternionf().rotateX((float) Math.PI / 2));
        Vector3f bottomOffset = new Vector3f(0, -halfSize, 0);
        baseOrientation.transform(bottomOffset);
        addQuad(reusedState, x + bottomOffset.x, y + bottomOffset.y, z + bottomOffset.z,
                bottomOrientation, halfSize, color, lightColor);
    }

    protected void addQuad(QuadParticleRenderState reusedState,
                           float x, float y, float z,
                           Quaternionf orientation,
                           float size,
                           int color, int lightColor) {
        reusedState.add(
                this.getLayer(),
                x,
                y,
                z,
                orientation.x,
                orientation.y,
                orientation.z,
                orientation.w,
                size,
                this.getU0(),
                this.getU1(),
                this.getV0(),
                this.getV1(),
                color,
                lightColor
        );
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }


}
