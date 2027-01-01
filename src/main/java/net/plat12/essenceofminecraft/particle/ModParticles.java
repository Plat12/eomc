package net.plat12.essenceofminecraft.particle;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.particle.particles.options.ColoredDripParticleOption;
import net.plat12.essenceofminecraft.particle.particles.options.TermiteParticleOption;
import net.plat12.essenceofminecraft.particle.particles.types.ColoredDripParticleType;
import net.plat12.essenceofminecraft.particle.particles.types.ColoredParticleType;
import net.plat12.essenceofminecraft.particle.particles.types.SplineParticleType;
import net.plat12.essenceofminecraft.particle.particles.types.TermiteParticleType;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.MOD_ID;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, MOD_ID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FIREFLY =
            PARTICLE_TYPES.register("firefly", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PALE_FIREFLY =
            PARTICLE_TYPES.register("pale_firefly", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SCULK_FIREFLY =
            PARTICLE_TYPES.register("sculk_firefly", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LUSH_FIREFLY =
            PARTICLE_TYPES.register("lush_firefly", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> END_FIREFLY =
            PARTICLE_TYPES.register("end_firefly", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SOUL_FIREFLY =
            PARTICLE_TYPES.register("soul_firefly", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WARPED_FIREFLY =
            PARTICLE_TYPES.register("warped_firefly", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CRIMSON_FIREFLY =
            PARTICLE_TYPES.register("crimson_firefly", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MUSHROOM_FIREFLY =
            PARTICLE_TYPES.register("mushroom_firefly", () -> new SimpleParticleType(false));



    public static final DeferredHolder<ParticleType<?>, ParticleType<ColoredDripParticleOption>> HANGING_COLORED_DROPLET =
            PARTICLE_TYPES.register("hanging_colored_droplet", ColoredDripParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColoredDripParticleOption>> FALLING_COLORED_DROPLET =
            PARTICLE_TYPES.register("falling_colored_droplet", ColoredDripParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColoredDripParticleOption>> LANDING_COLORED_DROPLET =
            PARTICLE_TYPES.register("landing_colored_droplet", ColoredDripParticleType::new);


    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WANDERING_TERMITE =
            PARTICLE_TYPES.register("wandering_termite", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, ParticleType<TermiteParticleOption>> TRAIL_TERMITE =
            PARTICLE_TYPES.register("trail_termite", TermiteParticleType::new);


    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ZAPPED_SPARK =
            PARTICLE_TYPES.register("zapped_spark", () -> new SimpleParticleType(true));


    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> IMPROVED_PALE_OAK_LEAVES =
            PARTICLE_TYPES.register("improved_pale_oak_leaves", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> IMPROVED_CHERRY_LEAVES =
            PARTICLE_TYPES.register("improved_cherry_leaves", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> IMPROVED_TINTED_LEAVES =
            PARTICLE_TYPES.register("improved_tinted_leaves", ColoredParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> ACACIA_LEAVES =
            PARTICLE_TYPES.register("acacia_leaves", ColoredParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> AZALEA_LEAVES =
            PARTICLE_TYPES.register("azalea_leaves", ColoredParticleType::new);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FLOWERING_AZALEA_LEAVES =
            PARTICLE_TYPES.register("flowering_azalea_leaves", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BIRCH_LEAVES =
            PARTICLE_TYPES.register("birch_leaves", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> JUNGLE_LEAVES =
            PARTICLE_TYPES.register("jungle_leaves", ColoredParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> MANGROVE_LEAVES =
            PARTICLE_TYPES.register("mangrove_leaves", ColoredParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> POPLAR_LEAVES =
            PARTICLE_TYPES.register("poplar_leaves", ColoredParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> SPRUCE_LEAVES =
            PARTICLE_TYPES.register("spruce_leaves", ColoredParticleType::new);

    public static final DeferredHolder<ParticleType<?>, SplineParticleType> ENCHANT_SPLINE =
            PARTICLE_TYPES.register("enchant_spline", SplineParticleType::new);

    public static final DeferredHolder<ParticleType<?>, SplineParticleType> CURSE_SPLINE =
            PARTICLE_TYPES.register("curse_spline", SplineParticleType::new);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CUBIC_SMOKE =
            PARTICLE_TYPES.register("cubic_smoke", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> UNDEAD =
            PARTICLE_TYPES.register("undead", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SplineParticleType> UNDEAD_SPLINE =
            PARTICLE_TYPES.register("undead_spline", SplineParticleType::new);

    public static final DeferredHolder<ParticleType<?>, ColoredParticleType> ORBIT =
            PARTICLE_TYPES.register("orbit", ColoredParticleType::new);



    public static void register(IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }

}
