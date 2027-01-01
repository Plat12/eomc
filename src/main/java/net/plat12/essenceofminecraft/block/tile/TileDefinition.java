package net.plat12.essenceofminecraft.block.tile;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.neoforged.neoforge.registries.DeferredItem;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.items.CopperTileItem;
import net.plat12.essenceofminecraft.item.items.TileItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class TileDefinition {

    public static final List<TileDefinition> ALL = new ArrayList<>();

    private final String name;
    private final Supplier<? extends ItemLike> ingredient;
    private String textureName;
    private ResourceKey<BlockSoundSet> sounds = BlockSoundSets.STONE;
    private @Nullable TileTexture texture = TileTexture.recolored("tile");
    private @Nullable TileTexture iconTexture;
    private @Nullable Identifier textureSource;
    private ResourceKey<CreativeModeTab> creativeTab = CreativeModeTabs.BUILDING_BLOCKS;
    private Supplier<? extends ItemLike> creativeAnchor;
    private Function<Item.Properties, Item> factory = p -> new TileItem(p, sounds);
    private boolean soldByMasons = true;
    private DeferredItem<Item> item;

    private TileDefinition(String name, Supplier<? extends ItemLike> ingredient) {
        this.name = name;
        this.ingredient = ingredient;
        this.textureName = name;
        this.creativeAnchor = ingredient;
    }

    public static TileDefinition tile(String material, Supplier<? extends ItemLike> ingredient) {
        return new TileDefinition(material + "_tile", ingredient);
    }

    public static ColorCollection<DeferredItem<Item>> coloredTiles(String material, ColorCollection<Item> ingredients,
                                                                   Function<TileDefinition, TileDefinition> settings) {
        Map<DyeColor, DeferredItem<Item>> tiles = new EnumMap<>(DyeColor.class);
        for (DyeColor color : List.of(DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.BLACK, DyeColor.BROWN,
                DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.LIME, DyeColor.GREEN, DyeColor.CYAN,
                DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK)) {
            tiles.put(color, settings.apply(tile(color.getName() + "_" + material, () -> ingredients.pick(color))).register());
        }
        return ColorCollection.VALUES.map(tiles::get);
    }

    public static WeatheringCopperCollection<DeferredItem<Item>> copperTiles(WeatheringCopperCollection<Item> ingredients,
                                                                             WeatheringCopperCollection<Item> creativeAnchors) {
        return new WeatheringCopperCollection<>(
                WeatheringCopperCollection.STATES.map(s -> {
                    String material = WeatheringCopperCollection.PREFIXES.weathering().pick(s) + "copper";
                    TileDefinition definition = tile(material, () -> ingredients.weathering().pick(s))
                            .texture(TileTexture.shrunk())
                            .iconTexture(TileTexture.blended("tile"))
                            .textureSource(Identifier.withDefaultNamespace("block/" + (material.equals("copper") ? "copper_block" : material)))
                            .after(() -> creativeAnchors.weathering().oxidized())
                            .item(p -> new CopperTileItem(p, s, false));
                    return (material.equals("copper") ? definition : definition.notSoldByMasons()).register();
                }),
                WeatheringCopperCollection.STATES.map(s ->
                        tile(WeatheringCopperCollection.PREFIXES.waxed().pick(s) + "copper", () -> ingredients.waxed().pick(s))
                                .sharedTexture(WeatheringCopperCollection.PREFIXES.weathering().pick(s) + "copper_tile")
                                .after(() -> creativeAnchors.waxed().oxidized())
                                .item(p -> new CopperTileItem(p, s, true))
                                .notSoldByMasons()
                                .register()));
    }

    public TileDefinition sounds(ResourceKey<BlockSoundSet> sounds) {
        this.sounds = sounds;
        return this;
    }

    public TileDefinition texture(TileTexture texture) {
        this.texture = texture;
        return this;
    }

    public TileDefinition iconTexture(TileTexture iconTexture) {
        this.iconTexture = iconTexture;
        return this;
    }

    public TileDefinition textureSource(Identifier textureSource) {
        this.textureSource = textureSource;
        return this;
    }

    public TileDefinition handDrawnTexture() {
        this.texture = null;
        return this;
    }

    public TileDefinition sharedTexture(String textureName) {
        this.textureName = textureName;
        return handDrawnTexture();
    }

    public TileDefinition after(Supplier<? extends ItemLike> creativeAnchor) {
        this.creativeAnchor = creativeAnchor;
        return this;
    }

    public TileDefinition after(ResourceKey<CreativeModeTab> creativeTab, Supplier<? extends ItemLike> creativeAnchor) {
        this.creativeTab = creativeTab;
        return after(creativeAnchor);
    }

    public TileDefinition item(Function<Item.Properties, Item> factory) {
        this.factory = factory;
        return this;
    }

    public TileDefinition notSoldByMasons() {
        this.soldByMasons = false;
        return this;
    }

    public DeferredItem<Item> register() {
        item = ModItems.ITEMS.registerItem(name, factory);
        ALL.add(this);
        return item;
    }

    public Item getItem() {
        return item.get();
    }

    public Item getIngredient() {
        return ingredient.get().asItem();
    }

    public String getTextureName() {
        return textureName;
    }

    public @Nullable TileTexture getTexture() {
        return texture;
    }

    public @Nullable TileTexture getIconTexture() {
        return iconTexture != null ? iconTexture : texture;
    }

    public Identifier getTextureSource() {
        return textureSource != null ? textureSource : BuiltInRegistries.ITEM.getKey(getIngredient()).withPrefix("block/");
    }

    public ResourceKey<CreativeModeTab> getCreativeTab() {
        return creativeTab;
    }

    public Item getCreativeAnchor() {
        return creativeAnchor.get().asItem();
    }

    public boolean isSoldByMasons() {
        return soldByMasons;
    }
}
