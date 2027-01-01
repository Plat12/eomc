package net.plat12.essenceofminecraft.entity.client.projectile;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.plat12.essenceofminecraft.entity.entities.projectile.ZappedSpikeProjectile;

import java.util.ArrayList;
import java.util.List;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;


public class ZappedSpikeRenderer extends ArrowRenderer<ZappedSpikeProjectile, ArrowRenderState> {
    public static final int FRAME_COUNT = 4;
    public static final List<Identifier> ZAPPED_SPIKE_LOCATIONS = createLocations();
    public static final int FRAMETIME_MS = 100;

    public ZappedSpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static List<Identifier> createLocations() {
        List<Identifier> Identifiers = new ArrayList<>();
        for (int i = 0; i < FRAME_COUNT; i++) {
            int frameNumber = i + 1;
            Identifiers.add(Identifier.fromNamespaceAndPath(MOD_ID,
                    "textures/entity/zapped_spike" + frameNumber + ".png"));

        }
        return Identifiers;

    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState renderState) {
        long currentTime = System.currentTimeMillis();
        int frameIndex = (int) ((currentTime / FRAMETIME_MS) % FRAME_COUNT);
        return ZAPPED_SPIKE_LOCATIONS.get(frameIndex);
    }

    @Override
    protected int getBlockLightLevel(ZappedSpikeProjectile entity, BlockPos pos) {
        return 15;
    }

    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }
}
