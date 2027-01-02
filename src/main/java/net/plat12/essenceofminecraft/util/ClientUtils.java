package net.plat12.essenceofminecraft.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.IntCollection;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.canvas.Canvas;
import net.plat12.essenceofminecraft.data.component.components.canvas.Paint;
import net.plat12.essenceofminecraft.data.component.components.itemstack.SerializableItemStack;
import net.plat12.essenceofminecraft.data.component.components.song.NoteBlockSong;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.HotbarCyclePacket;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static net.plat12.essenceofminecraft.util.ColorUtils.*;
import static net.plat12.essenceofminecraft.util.ModUtils.*;

public class ClientUtils {

    public static final MapCodec<ItemTintSource> FIREWORK_TINT_CODEC_TOP =
            simpleTintCodec(() -> ClientUtils.FIREWORK_TINT_CODEC_TOP,
                    (stack, level, entity) -> 0xFF000000 | getFireworkTintColor(stack, 0));

    public static final MapCodec<ItemTintSource> FIREWORK_TINT_CODEC_MIDDLE =
            simpleTintCodec(() -> ClientUtils.FIREWORK_TINT_CODEC_MIDDLE,
                    (stack, level, entity) -> 0xFF000000 | getFireworkTintColor(stack, 1));

    public static final MapCodec<ItemTintSource> FIREWORK_TINT_CODEC_BOTTOM =
            simpleTintCodec(() -> ClientUtils.FIREWORK_TINT_CODEC_BOTTOM,
                    (stack, level, entity) -> 0xFF000000 | getFireworkTintColor(stack, 2));

    public static final MapCodec<ItemTintSource> DISC_PRIMARY_TINT_CODEC =
            simpleTintCodec(() -> ClientUtils.DISC_PRIMARY_TINT_CODEC,
                    (stack, level, entity) -> {
                        NoteBlockSong song = stack.get(ModDataComponents.NOTE_BLOCK_SONG);
                        return song != null ? song.color() : 0xFF6570AE;
                    });

    public static final MapCodec<ItemTintSource> DISC_SECONDARY_TINT_CODEC =
            simpleTintCodec(() -> ClientUtils.DISC_SECONDARY_TINT_CODEC,
                    (stack, level, entity) -> {
                        NoteBlockSong song = stack.get(ModDataComponents.NOTE_BLOCK_SONG);
                        return song != null ? song.complementaryColor() : 0xFF9A8F51;
                    });

    public static final MapCodec<ItemTintSource> CANVAS_TINT_CODEC =
            simpleTintCodec(() -> ClientUtils.CANVAS_TINT_CODEC,
                    (stack, level, entity) -> {
                        Canvas canvas = stack.get(ModDataComponents.CANVAS);
                        return canvas != null ? canvas.getAverageColor() : 0xFF9e968b;
                    });

    public static final MapCodec<ItemTintSource> PAINT_TINT_CODEC =
            simpleTintCodec(() -> ClientUtils.PAINT_TINT_CODEC,
                    (stack, level, entity) -> {
                        Paint paint = stack.get(ModDataComponents.PAINT);
                        return paint != null ? paint.getColor() : Canvas.WHITE;
                    });

    public static final MapCodec<ItemTintSource> REVENANT_SCRAP_TINT_CODEC =
            simpleTintCodec(() -> ClientUtils.REVENANT_SCRAP_TINT_CODEC,
                    (stack, level, entity) -> getRevenantScrapColor(stack));

    private static final String PAGE_STRING = new StringBuilder().repeat('A', 1023).toString();

    public static final Map<Pair<BlockState, Direction>, Integer> UNIVERSAL_COLOR_CACHE = new HashMap<>();

    public static GlobalPos getNorth(ClientLevel level, ItemOwner entity) {
        Vec3 position = entity != null ? entity.position() : Vec3.ZERO;
        BlockPos pos = BlockPos.containing(position);
        return GlobalPos.of(level.dimension(), new BlockPos(pos.getX(), pos.getY(), -29_999_999));
    }

    public static void takePanorama() {
        try {
            Files.createDirectories(ACTUAL_DIRECTORY);
        } catch (IOException e) {
            return;
        }
        MC.get().grabPanoramixScreenshot(new File(DEFAULT_DIRECTORY.toString()));
        RenderSystem.getDevice().createCommandEncoder().submit();
        RenderSystem.executePendingTasks();
    }

    public static MapCodec<ItemTintSource> simpleTintCodec(Supplier<MapCodec<ItemTintSource>> self, TintCalculator calculator) {
        return MapCodec.of(
                Encoder.empty(),
                Decoder.unit(() -> new ItemTintSource() {
                    @Override
                    public int calculate(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity) {
                        return calculator.calculate(itemStack, clientLevel, livingEntity);
                    }

                    @Override
                    public MapCodec<? extends ItemTintSource> type() {
                        return self.get();
                    }
                })
        );
    }

    @FunctionalInterface
    public interface TintCalculator {
        int calculate(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity);
    }

    public static void cycleHotbar(boolean cycleAll, boolean directionUp) {
        HotbarCyclePacket.cycleSlots(MC.getPlayer(), cycleAll, directionUp);
        ClientPacketDistributor.sendToServer(new HotbarCyclePacket(cycleAll, directionUp));
    }

    public static boolean doMoveBars() {
        return ModConfig.Hunger.ENABLE_HUNGER_REWORK.getAsBoolean() &&
                MC.get().gui.hud.contextualInfoBar.getFirst().ordinal() < 2 &&
                !isRegenerating();
    }

    public static boolean isRegenerating() {
        return ((ModUtils.FoodRegenHandlerHolder) MC.getPlayer().getFoodData()).eomc$getProgress() < 1.0D;
    }

    public static int getBlockTextureColor(Level level, BlockPos pos) {
        return getBlockTextureColor(level.getBlockState(pos), level, pos);
    }

    public static int getBlockTextureColor(BlockState state, Level level, BlockPos pos) {
        return getBlockTextureColor(state, level, pos, Direction.NORTH);
    }

    public static int getBlockTextureColor(BlockState state, Level level, BlockPos pos, Direction direction) {
        return getBlockTextureColor(state, level, pos, direction, UNIVERSAL_COLOR_CACHE, 0x2A, 0xBC);
    }

    public static int getBlockTextureColor(BlockState state, Level level, BlockPos pos, Direction direction,
                                           Map<Pair<BlockState, Direction>, Integer> cache, int grayMin, int grayMax) {
        if (!(level instanceof ClientLevel client)) {
            return 0xFFFFFF;
        }

        if (state.equals(Blocks.GRASS_BLOCK.defaultBlockState().setValue(BlockStateProperties.SNOWY, true))) {
            state = Blocks.SNOW_BLOCK.defaultBlockState();
        } else if (state.getBlock() == Blocks.GRASS_BLOCK && !direction.getAxis().isVertical()) {
            state = Blocks.DIRT.defaultBlockState();
        }


        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        List<BlockStateModelPart> faceParts = new ArrayList<>();
        model.collectParts(client, pos, state, level.getRandom(), faceParts);
        List<BakedQuad> faceQuads = faceParts.getFirst().getQuads(direction);
        TextureAtlasSprite sprite;
        int tintColor;
        BlockState finalState = state;
        if (!faceQuads.isEmpty()) {
            BakedQuad face = faceQuads.getFirst();
            BakedQuad.MaterialInfo info = face.materialInfo();
            if (info.isTinted()) {
                tintColor = Optional.ofNullable(Minecraft.getInstance().getBlockColors().getTintSource(state, info.tintIndex()))
                        .map(s -> s.colorInWorld(finalState, client, pos)).orElse(-1);
            } else {
                tintColor = -1;
            }
            sprite = info.sprite();
        } else if (state.getRenderShape() == RenderShape.INVISIBLE && !state.getFluidState().isEmpty()) {
            FluidState fluidState = state.getFluidState();
            FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluidState);
            tintColor = Optional.ofNullable(fluidModel.fluidTintSource())
                    .map(s -> s.colorInWorld(fluidState, finalState, client, pos)).orElse(-1);
            sprite = fluidModel.stillMaterial().sprite();
        } else {
            tintColor = Optional.ofNullable(Minecraft.getInstance().getBlockColors().getTintSource(state, 0))
                    .map(s -> s.colorInWorld(finalState, client, pos)).orElse(-1);
            sprite = model.particleMaterial(client, pos, state).sprite();
        }

        int spriteColor = cache.computeIfAbsent(Pair.of(state, direction), k ->
                getAverageOklabColor(sprite.contents().getOriginalImage().getPixels())
        );

        if (tintColor == -1) {
            tintColor = (grayMax << 16) | (grayMax << 8) | grayMax;
        }

        float brightnessIncrease = state.getLightEmission(level, pos) / 15f;
        float grayRange = grayMax / 255.0f - grayMin / 255.0f;

        int spritRed = (spriteColor >> 16) & 0xFF;
        int spritGreen = (spriteColor >> 8) & 0xFF;
        int spritBlue = spriteColor & 0xFF;

        int tintRed = (tintColor >> 16) & 0xFF;
        int tintGreen = (tintColor >> 8) & 0xFF;
        int tintBlue = tintColor & 0xFF;

        int red = Math.clamp((int) (spritRed * tintRed / 255.0f / grayRange), 0, 255);
        int green = Math.clamp((int) (spritGreen * tintGreen / 255.0f / grayRange), 0, 255);
        int blue = Math.clamp((int) (spritBlue * tintBlue / 255.0f / grayRange), 0, 255);

        red = Math.clamp((int) (red * (1 + brightnessIncrease)), 0, 255);
        green = Math.clamp((int) (green * (1 + brightnessIncrease)), 0, 255);
        blue = Math.clamp((int) (blue * (1 + brightnessIncrease)), 0, 255);

        return (red << 16) | (green << 8) | blue;


    }

    public static int getItemTextureColor(Item item) {
        return getItemTextureColor(new ItemStack(item));
    }

    public static int getItemTextureColor(ItemStack stack) {
        return getItemTextureColor(stack, MC.getLevel(), MC.getPlayer());
    }

    public static int getItemTextureColor(ItemStack stack, Level level, Player player) {
        if (stack.isEmpty()) {
            return 0xFFFFFF;
        }
        int tintColor;
        if (!stack.hasFoil()) {
            int[] tintColors = getTintColors(stack, level, player);
            tintColor = -1;
            if (tintColors.length > 0) {
                tintColor = averageColors(Arrays.stream(tintColors).boxed().toList());
            }
        } else {
            tintColor = 0xA755FF;
        }

        int averageColor = averageColors(
                getItemModelQuads(stack, level, player)
                        .map(q -> q.materialInfo().sprite().contents().getOriginalImage())
                        .distinct()
                        .map(i -> getAverageOklabColor(i.getPixels()))
                        .toList());
        return tintColor == -1 ? averageColor : tintColor(averageColor, tintColor);

    }

    public static Stream<BakedQuad> getItemModelQuads(ItemStack stack, Level level, Player player) {
        ItemStackRenderState renderState = new ItemStackRenderState();

        MC.get().getItemModelResolver()
                .updateForTopItem(renderState, stack, ItemDisplayContext.GUI, level, player, player.getId());

        return Arrays.stream(renderState.layers)
                .flatMap(layerRenderState -> layerRenderState.quads.all().stream());
    }

    public static int[][] getItemModelTints(ItemStack stack, Level level, Player player) {
        if (stack.isEmpty()) {
            return new int[0][];
        }

        Minecraft mc = Minecraft.getInstance();
        ItemModelResolver resolver = mc.getItemModelResolver();
        ItemStackRenderState renderState = new ItemStackRenderState();
        resolver.updateForTopItem(renderState, stack, ItemDisplayContext.GUI, level, player, player.getId());

        int[][] tintLayers = new int[renderState.layers.length][];
        for (int i = 0; i < renderState.layers.length; i++) {
            ItemStackRenderState.LayerRenderState layerState = renderState.layers[i];
            tintLayers[i] = Optional.ofNullable(layerState.tintLayers).map(IntCollection::toIntArray).orElse(new int[0]);
        }

        return tintLayers;
    }

    public static int[] getTintColors(ItemStack stack, Level level, Player player) {
        if (stack.isEmpty()) {
            return new int[0];
        }

        int[][] tintLayers = getItemModelTints(stack, level, player);

        List<Integer> validColorsList = new ArrayList<>();

        for (int[] layerTints : tintLayers) {
            if (layerTints == null) continue;
            for (int layerTint : layerTints) {
                validColorsList.add(layerTint);
            }
        }

        return validColorsList.stream().mapToInt(Integer::intValue).toArray();
    }

    public static void collectColorsFromFace(Level level, double minX, double maxX, double minY, double maxY, double minZ, double maxZ,
                                             List<Integer> blockColors, Direction direction,
                                             int grayMin, int grayMax) {
        int startX = (int) Math.floor(minX);
        int endX = (int) Math.ceil(maxX);
        int startY = (int) Math.floor(minY);
        int endY = (int) Math.ceil(maxY);
        int startZ = (int) Math.floor(minZ);
        int endZ = (int) Math.ceil(maxZ);

        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                for (int z = startZ; z < endZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(pos);

                    if (!state.isAir()) {
                        blockColors.add(getBlockTextureColor(state, level, pos, direction, UNIVERSAL_COLOR_CACHE, grayMin, grayMax));
                    }
                }
            }
        }
    }

    public static Component getPageText(List<Holder<Enchantment>> enchantsByPage, int pageIndex) {
        long seed = ClientStorage.getSeed();
        seed = Long.rotateLeft(seed ^ (pageIndex * 0x9E3779B97F4A7C15L), 27);
        Holder<Enchantment> currentEnchant = enchantsByPage.get(pageIndex);
        seed = Long.rotateLeft(seed ^ currentEnchant.getRegisteredName().hashCode(), 31);
        EnchantmentNames names = EnchantmentNames.getInstance();
        Font font = Minecraft.getInstance().font;
        StringBuilder fullText = new StringBuilder();
        int iteration = 0;
        final int targetLength = 1023;
        while (fullText.length() < targetLength) {
            long iterationSeed = Long.rotateLeft(seed ^ (iteration * 0x517CC1B727220A95L), 13);
            names.initSeed(iterationSeed);

            String rawName = names.getRandomName(font, getPageWidth(font)).getString(targetLength);

            if (fullText.length() + rawName.length() > targetLength - 1) {
                int remainingLength = targetLength - 1 - fullText.length();
                fullText.append(rawName, 0, remainingLength);
                break;
            } else {
                fullText.append(rawName).append(" ");
            }
            iteration++;
        }
        ChatFormatting color = currentEnchant.is(EnchantmentTags.CURSE) ? ChatFormatting.DARK_RED
                : currentEnchant.is(EnchantmentTags.TREASURE) ? ChatFormatting.DARK_PURPLE
                : ChatFormatting.DARK_GRAY;
        return Component.literal(fullText.toString())
                .setStyle(Style.EMPTY.withColor(color).withFont(ModUtils.ALT_FONT));
    }

    private static int getPageWidth(Font font) {
        return font.width(PAGE_STRING);
    }

    public static Component getFullName(Holder<Enchantment> holder, int level) {
        final Minecraft minecraft = Minecraft.getInstance();
        final Player player = minecraft.player;
        ChatFormatting color =
                level > holder.value().getMaxLevel() ? ChatFormatting.AQUA
                        : holder.is(EnchantmentTags.CURSE) ? ChatFormatting.RED
                        : holder.is(EnchantmentTags.TREASURE) ? ChatFormatting.LIGHT_PURPLE
                        : ChatFormatting.GRAY;

        if (!ClientStorage.isEnchantmentDiscovered(holder.key()) &&
                player != null && !player.isSpectator() && !player.isCreative()) {
            return createObfuscatedName(holder, color);
        }

        Enchantment enchantValue = holder.value();
        if (enchantValue.getMaxLevel() == 1) {
            return enchantValue.description().copy().withStyle(color);
        }
        return Component.translatable("tooltip.essenceofminecraft.enchantment_with_level",
                enchantValue.description(), romanNumeral(level)).withStyle(color);

    }

    public static Component createObfuscatedName(Holder<Enchantment> holder, ChatFormatting color) {
        final String nameWithoutLevel = holder.value().description().getString();
        final int originalLength = nameWithoutLevel.length() * 6;

        EnchantmentNames enchantmentNames = EnchantmentNames.getInstance();
        enchantmentNames.initSeed(ClientStorage.getSeed() ^ nameWithoutLevel.hashCode());

        Style style = Style.EMPTY.withFont(ModUtils.ALT_FONT).withColor(color);

        return Component.literal(
                enchantmentNames.getRandomName(null, originalLength).getString(originalLength)
        ).withStyle(style);
    }

    public static int getRevenantScrapColor(ItemStack stack) {
        ItemStack storedItem = new ItemStack(Items.REDSTONE_BLOCK);
        SerializableItemStack serializableItemStack = stack.get(ModDataComponents.STORED_ITEM);
        if (serializableItemStack != null) {
            storedItem = serializableItemStack.value();
        }
        Item colorItem = storedItem.getItem();
        Repairable repairable = storedItem.get(DataComponents.REPAIRABLE);
        if (repairable != null) {
            colorItem = repairable.items().get(0).value();
        }
        return 0xFF000000 | getItemTextureColor(colorItem);
    }
}
