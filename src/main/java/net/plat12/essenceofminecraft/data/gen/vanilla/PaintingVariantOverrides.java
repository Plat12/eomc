package net.plat12.essenceofminecraft.data.gen.vanilla;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;

import java.util.List;
import java.util.Optional;

public class PaintingVariantOverrides {
    private static final List<Painting> PAINTINGS = List.of(
            new Painting("dimma", 4, 2),
            new Painting("blick", 3, 4),
            new Painting("mote", 4, 4),
            new Painting("svedd", 4, 2),
            new Painting("svunnen", 4, 4),
            new Painting("vanner", 3, 4),
            new Painting("ursprung", 4, 3),
            new Painting("bergen", 4, 3),
            new Painting("jeb", 1, 1),
            new Painting("sorgen", 3, 4),
            new Painting("doomguy", 2, 4),
            new Painting("badguymelt", 4, 2),
            new Painting("cruelsun", 10, 11),
            new Painting("mystery_man", 1, 2),
            new Painting("alt", 2, 3),
            new Painting("backrooms", 4, 3),
            new Painting("blackwall", 5, 5),
            new Painting("blackwall_small", 2, 2),
            new Painting("blackwall_tall", 2, 4),
            new Painting("calypso", 3, 2),
            new Painting("claudius", 4, 4),
            new Painting("clouds", 4, 3),
            new Painting("death", 4, 5),
            new Painting("dog", 4, 2),
            new Painting("dreamland", 5, 3),
            new Painting("folken", 2, 2),
            new Painting("forgotten", 4, 4),
            new Painting("forgotten_mc", 3, 3),
            new Painting("friend", 2, 2),
            new Painting("furnace", 2, 3),
            new Painting("heavy_weather", 4, 3),
            new Painting("home", 2, 2),
            new Painting("homecoming", 4, 3),
            new Painting("isle", 4, 2),
            new Painting("kier_water", 4, 2),
            new Painting("knight", 3, 4),
            new Painting("mill", 4, 4),
            new Painting("mushroom", 4, 2),
            new Painting("ophelia", 4, 4),
            new Painting("remorse", 4, 2),
            new Painting("remorse_alt", 4, 2),
            new Painting("residence", 5, 5),
            new Painting("reuben", 3, 3),
            new Painting("somewhere", 4, 2),
            new Painting("sunrise", 4, 4),
            new Painting("trotsky", 4, 3),
            new Painting("valley", 4, 3),
            new Painting("verge", 4, 2),
            new Painting("villa", 4, 3),
            new Painting("volition", 3, 4),
            new Painting("windmills", 5, 4),
            new Painting("witherstorm", 7, 4),
            new Painting("wulf_detail", 2, 2),
            new Painting("wulf_medium", 2, 3)
    );
    public static final List<ResourceKey<PaintingVariant>> KEYS = PAINTINGS.stream().map(Painting::key).toList();

    public static void bootstrap(BootstrapContext<PaintingVariant> context) {
        for (Painting painting : PAINTINGS) {
            Component title = Component.translatableWithFallback("painting.minecraft." + painting.name + ".title", painting.name + ".png")
                    .withStyle(ChatFormatting.YELLOW);
            context.register(painting.key(), new PaintingVariant(painting.width, painting.height,
                    painting.key().identifier(), Optional.of(title), Optional.empty()));
        }
    }

    private record Painting(String name, int width, int height) {
        private ResourceKey<PaintingVariant> key() {
            return ResourceKey.create(Registries.PAINTING_VARIANT, Identifier.withDefaultNamespace(name));
        }
    }
}
