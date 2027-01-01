package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.data.ParticleDescriptionProvider;
import net.plat12.essenceofminecraft.particle.ModParticles;

import java.util.List;
import java.util.stream.IntStream;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModParticleDescriptionProvider extends ParticleDescriptionProvider {
    private static final List<Identifier> SGA = IntStream.rangeClosed('a', 'z')
            .mapToObj(letter -> Identifier.withDefaultNamespace("sga_" + (char) letter))
            .toList();

    public ModParticleDescriptionProvider(PackOutput output) {
        super(output);
    }

    private static List<Identifier> sequence(Identifier prefix, int first, int last) {
        return IntStream.rangeClosed(first, last).mapToObj(i -> prefix.withSuffix(String.valueOf(i))).toList();
    }

    @Override
    protected void addDescriptions() {
        spriteSet(ModParticles.ACACIA_LEAVES.get(), sequence(modIdentifier("leaf_acacia"), 1, 12));
        spriteSet(ModParticles.AZALEA_LEAVES.get(), sequence(modIdentifier("leaf_azalea"), 1, 12));
        spriteSet(ModParticles.BIRCH_LEAVES.get(), sequence(modIdentifier("leaf_birch"), 1, 12));
        spriteSet(ModParticles.CRIMSON_FIREFLY.get(), sequence(modIdentifier("firefly_crimson"), 1, 20));
        spriteSet(ModParticles.CUBIC_SMOKE.get(), modIdentifier("cube"));
        spriteSet(ModParticles.CURSE_SPLINE.get(), SGA);
        spriteSet(ModParticles.ENCHANT_SPLINE.get(), SGA);
        spriteSet(ModParticles.END_FIREFLY.get(), sequence(modIdentifier("firefly_end"), 1, 20));
        spriteSet(ModParticles.FALLING_COLORED_DROPLET.get(), Identifier.withDefaultNamespace("drip_fall"));
        spriteSet(ModParticles.FIREFLY.get(), sequence(modIdentifier("firefly"), 1, 20));
        spriteSet(ModParticles.FLOWERING_AZALEA_LEAVES.get(), sequence(modIdentifier("leaf_azalea_flowering"), 1, 12));
        spriteSet(ModParticles.HANGING_COLORED_DROPLET.get(), Identifier.withDefaultNamespace("drip_hang"));
        spriteSet(ModParticles.IMPROVED_CHERRY_LEAVES.get(), sequence(Identifier.withDefaultNamespace("cherry_"), 0, 11));
        spriteSet(ModParticles.IMPROVED_PALE_OAK_LEAVES.get(), sequence(Identifier.withDefaultNamespace("pale_oak_"), 0, 11));
        spriteSet(ModParticles.IMPROVED_TINTED_LEAVES.get(), sequence(Identifier.withDefaultNamespace("leaf_"), 0, 11));
        spriteSet(ModParticles.JUNGLE_LEAVES.get(), sequence(modIdentifier("leaf_jungle"), 1, 12));
        spriteSet(ModParticles.LANDING_COLORED_DROPLET.get(), Identifier.withDefaultNamespace("drip_land"));
        spriteSet(ModParticles.LUSH_FIREFLY.get(), sequence(modIdentifier("lush_firefly"), 1, 20));
        spriteSet(ModParticles.MANGROVE_LEAVES.get(), sequence(modIdentifier("leaf_mangrove"), 1, 12));
        spriteSet(ModParticles.MUSHROOM_FIREFLY.get(), sequence(modIdentifier("firefly_mushroom"), 1, 20));
        spriteSet(ModParticles.ORBIT.get(), Identifier.withDefaultNamespace("generic_0"));
        spriteSet(ModParticles.PALE_FIREFLY.get(), sequence(modIdentifier("firefly_pale"), 1, 20));
        spriteSet(ModParticles.POPLAR_LEAVES.get(), sequence(modIdentifier("leaf_poplar"), 1, 12));
        spriteSet(ModParticles.SCULK_FIREFLY.get(), sequence(modIdentifier("sculk_firefly"), 1, 20));
        spriteSet(ModParticles.SOUL_FIREFLY.get(), sequence(modIdentifier("firefly_soul"), 1, 20));
        spriteSet(ModParticles.SPRUCE_LEAVES.get(), sequence(modIdentifier("leaf_spruce"), 1, 12));
        spriteSet(ModParticles.TRAIL_TERMITE.get(), modIdentifier("termite"));
        spriteSet(ModParticles.UNDEAD.get(), modIdentifier("undead"));
        spriteSet(ModParticles.UNDEAD_SPLINE.get(), modIdentifier("undead"));
        spriteSet(ModParticles.WANDERING_TERMITE.get(), modIdentifier("termite"));
        spriteSet(ModParticles.WARPED_FIREFLY.get(), sequence(modIdentifier("firefly_warped"), 1, 20));
        spriteSet(ModParticles.ZAPPED_SPARK.get(), sequence(modIdentifier("zapped_spark"), 1, 6));
    }
}
