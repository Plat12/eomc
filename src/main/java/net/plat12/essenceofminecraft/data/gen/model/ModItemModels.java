package net.plat12.essenceofminecraft.data.gen.model;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.renderer.item.properties.conditional.HasComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.model.ArmorStandTypeProperty;
import net.plat12.essenceofminecraft.item.model.FireworkFuseLengthProperty;
import net.plat12.essenceofminecraft.item.model.PaintGlowingProperty;
import net.plat12.essenceofminecraft.item.model.nodule.OreNoduleCracksProperty;
import net.plat12.essenceofminecraft.item.model.nodule.OreNoduleTierProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.data.gen.model.ModelHelper.GENERATED;
import static net.plat12.essenceofminecraft.data.gen.model.ModelHelper.item;
import static net.plat12.essenceofminecraft.util.ClientUtils.*;

public class ModItemModels {
    private final ItemModelGenerators generators;

    public ModItemModels(ItemModelGenerators generators) {
        this.generators = generators;
    }

    private static ItemTintSource tint(MapCodec<ItemTintSource> codec) {
        return codec.codec().parse(JsonOps.INSTANCE, new JsonObject()).getOrThrow();
    }

    private static List<RangeSelectItemModel.Entry> entries(int firstThreshold, List<ItemModel.Unbaked> models) {
        List<RangeSelectItemModel.Entry> entries = new ArrayList<>();
        for (int i = 0; i < models.size(); i++) {
            entries.add(ItemModelUtils.override(models.get(i), firstThreshold + i));
        }
        return entries;
    }

    public void register() {
        registerCanvasAndPaint();
        registerInstrument("copper_horn", ModItems.COPPER_HORN.get());
        registerInstrument("copper_trumpet", ModItems.COPPER_TRUMPET.get());
        registerEchoBell();
        registerEngravableDisc();
        registerOreNodule();
        registerTintedItems();
        registerVanillaOverrides();
    }

    private void registerCanvasAndPaint() {
        generators.itemModelOutput.accept(ModBlocks.CANVAS.asItem(), ItemModelUtils.conditional(
                ItemModelUtils.hasComponent(ModDataComponents.CANVAS.get()),
                ItemModelUtils.tintedModel(layered("canvas_painted", "canvas_painted_overlay", "canvas_painted"), tint(CANVAS_TINT_CODEC)),
                ItemModelUtils.plainModel(layered("canvas", "canvas"))));

        ItemModel.Unbaked paint = ItemModelUtils.tintedModel(layered("paint", "paint_overlay", "paint"), tint(PAINT_TINT_CODEC));
        generators.itemModelOutput.accept(ModItems.PAINT.get(), ItemModelUtils.conditional(
                new PaintGlowingProperty(),
                ItemModelUtils.composite(paint, ItemModelUtils.plainModel(layered("paint_glowing", "paint_glowing"))),
                paint));
    }

    private void registerInstrument(String name, Item item) {
        Identifier held = transformed(name, name, ExtendedModelTemplateBuilder.builder()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(0, 180, 0).translation(0, 3, 1).scale(0.55F))
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.translation(0, 3, 1).scale(0.55F))
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0, -90, 25).translation(1.13F, 3.2F, 1.13F).scale(0.68F))
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0, 90, -25).translation(1.13F, 3.2F, 1.13F).scale(0.68F)));
        Identifier tooting = transformed("tooting_" + name, name, ExtendedModelTemplateBuilder.builder()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(0, -125, 0).translation(-1, 2, 2).scale(0.5F))
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(0, 55, 0).translation(-1, 2, 2).scale(0.5F))
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0, -55, -5).translation(-1, -2.5F, -7.5F))
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0, 115, 5).translation(0, -2.5F, -7.5F)));
        generators.itemModelOutput.accept(item, ItemModelUtils.conditional(
                ItemModelUtils.isUsingItem(), ItemModelUtils.plainModel(tooting), ItemModelUtils.plainModel(held)));
    }

    private void registerEchoBell() {
        for (String texture : List.of("echo_bell", "echo_bell_active")) {
            echoBell(texture, texture, 45, 0, 4);
            echoBell(texture + "_using_0", texture, 0, 4, 2);
            echoBell(texture + "_using_1", texture, 45, 0, 4);
            echoBell(texture + "_using_2", texture, 90, -4, 2);
        }
    }

    private void echoBell(String name, String texture, int angle, int x, int y) {
        transformed(name, texture, ExtendedModelTemplateBuilder.builder()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(55, -85, 0).translation(8, 0.5F, -5.5F))
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(0, 0, angle).translation(x, y, 0).scale(0.9F))
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(0, 0, -angle).translation(-x, y, 0).scale(0.9F)));
    }

    private void registerEngravableDisc() {
        generators.itemModelOutput.accept(ModItems.ENGRAVABLE_DISC.get(), ItemModelUtils.conditional(
                new HasComponent(ModDataComponents.NOTE_BLOCK_SONG.get(), true),
                ItemModelUtils.tintedModel(layered("engravable_disc_engraved", "engravable_disc_engraved_overlay_1",
                                "engravable_disc_engraved_overlay_2", "engravable_disc_engraved"),
                        tint(DISC_PRIMARY_TINT_CODEC), tint(DISC_SECONDARY_TINT_CODEC)),
                ItemModelUtils.plainModel(layered("engravable_disc", "engravable_disc"))));
    }

    private void registerOreNodule() {
        List<ItemModel.Unbaked> cracks = numbered("nodule_", 0, 7);
        List<ItemModel.Unbaked> tiers = Stream.of("coal", "copper", "iron", "lapis", "redstone", "gold", "emerald", "diamond")
                .map(tier -> ItemModelUtils.plainModel(layered("nodule_sliver_" + tier, "nodule_sliver_" + tier)))
                .toList();
        generators.itemModelOutput.accept(ModItems.ORE_NODULE.get(), ItemModelUtils.composite(
                ItemModelUtils.rangeSelect(new OreNoduleCracksProperty(), cracks.getFirst(), entries(0, cracks)),
                ItemModelUtils.rangeSelect(new OreNoduleTierProperty(), tiers.getFirst(), entries(0, tiers))));
    }

    private void registerTintedItems() {
        generators.itemModelOutput.accept(ModItems.REVENANT_SCRAP.get(), ItemModelUtils.tintedModel(
                layered("revenant_scrap", "revenant_scrap_overlay", "revenant_scrap_base"),
                tint(REVENANT_SCRAP_TINT_CODEC)));
    }

    private void registerVanillaOverrides() {
        List<ItemModel.Unbaked> armorStands = numbered("armor_stand_", 0, 7);
        generators.itemModelOutput.accept(Items.ARMOR_STAND, ItemModelUtils.composite(
                ItemModelUtils.rangeSelect(new ArmorStandTypeProperty(), armorStands.get(6), entries(0, armorStands))));

        generators.itemModelOutput.accept(Items.FIREWORK_ROCKET, ItemModelUtils.composite(
                ItemModelUtils.tintedModel(
                        layered("firework", "firework_overlay_top", "firework_overlay_mid", "firework_overlay_bot", "firework"),
                        tint(FIREWORK_TINT_CODEC_TOP), tint(FIREWORK_TINT_CODEC_MIDDLE), tint(FIREWORK_TINT_CODEC_BOTTOM)),
                ItemModelUtils.rangeSelect(new FireworkFuseLengthProperty(),
                        ItemModelUtils.plainModel(Identifier.withDefaultNamespace("item/air")),
                        entries(1, numbered("firework_length_", 1, 2)))));
    }

    private List<ItemModel.Unbaked> numbered(String prefix, int first, int last) {
        List<ItemModel.Unbaked> models = new ArrayList<>();
        for (int i = first; i <= last; i++) {
            models.add(ItemModelUtils.plainModel(layered(prefix + i, prefix + i)));
        }
        return models;
    }

    private Identifier layered(String name, String... layers) {
        TextureMapping textures = new TextureMapping();
        for (int i = 0; i < layers.length; i++) {
            ModelHelper.with(textures, "layer" + i, item(layers[i]));
        }
        return ModelHelper.create(generators.modelOutput, item(name), GENERATED, textures);
    }

    private Identifier transformed(String name, String texture, ExtendedModelTemplateBuilder template) {
        return template.parent(GENERATED).build()
                .create(item(name), ModelHelper.textures("layer0", item(texture)), generators.modelOutput);
    }
}
