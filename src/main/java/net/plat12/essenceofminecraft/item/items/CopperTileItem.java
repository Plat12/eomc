package net.plat12.essenceofminecraft.item.items;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.plat12.essenceofminecraft.item.ModItems;

public class CopperTileItem extends TileItem {

    private final WeatherState weatherState;
    private final boolean waxed;

    public CopperTileItem(Properties properties, WeatherState weatherState, boolean waxed) {
        super(properties, BlockSoundSets.COPPER);
        this.weatherState = weatherState;
        this.waxed = waxed;
    }

    public static TileItem getVariant(WeatherState weatherState, boolean waxed) {
        return (TileItem) (waxed ? ModItems.COPPER_TILES.waxed() : ModItems.COPPER_TILES.weathering()).pick(weatherState).get();
    }

    public WeatherState getWeatherState() {
        return weatherState;
    }

    public boolean isWaxed() {
        return waxed;
    }

    @Override
    public Identifier getFrontTexture() {
        return waxed ? getVariant(weatherState, false).getFrontTexture() : super.getFrontTexture();
    }
}
