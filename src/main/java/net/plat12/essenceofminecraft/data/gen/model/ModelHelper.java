package net.plat12.essenceofminecraft.data.gen.model;

import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

import java.util.Optional;
import java.util.function.BiConsumer;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class ModelHelper {
    public static final Identifier CUBE_ALL = Identifier.withDefaultNamespace("block/cube_all");
    public static final Identifier CUBE_BOTTOM_TOP = Identifier.withDefaultNamespace("block/cube_bottom_top");
    public static final Identifier GENERATED = Identifier.withDefaultNamespace("item/generated");

    public static Identifier block(String name) {
        return modIdentifier("block/" + name);
    }

    public static Identifier item(String name) {
        return modIdentifier("item/" + name);
    }

    public static TextureMapping textures(String slot, Identifier texture) {
        return with(new TextureMapping(), slot, texture);
    }

    public static TextureMapping with(TextureMapping mapping, String slot, Identifier texture) {
        return mapping.putForced(TextureSlot.create(slot), new Material(texture));
    }

    public static Identifier create(BiConsumer<Identifier, ModelInstance> output, Identifier model, Identifier parent, TextureMapping textures) {
        return new ModelTemplate(Optional.of(parent), Optional.empty()).create(model, textures, output);
    }
}
