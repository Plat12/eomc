package net.plat12.essenceofminecraft.block.entity.entities;

import net.minecraft.core.*;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.block.entity.ModBlockEntities;
import net.plat12.essenceofminecraft.block.entity.entities.abstracts.ExtendedBlockEntity;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.component.components.CaskData;
import net.plat12.essenceofminecraft.data.component.components.WineData;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.effect.ModEffects;
import net.plat12.essenceofminecraft.item.ModItems;
import net.plat12.essenceofminecraft.item.items.WineBottleItem;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.sound.SoundHelper;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;
import net.plat12.essenceofminecraft.util.container.RestrictedItemHandler;

import java.util.*;
import java.util.stream.Collectors;

import static net.minecraft.world.Containers.dropContents;
import static net.plat12.essenceofminecraft.item.items.WineBottleItem.getTemperature;
import static net.plat12.essenceofminecraft.util.ModUtils.floatInRange;
import static net.plat12.essenceofminecraft.util.ModUtils.redstoneSignal;

public class CaskBlockEntity extends ExtendedBlockEntity {


    public static final double FERMENTATION_TIME_RANDOMNESS = 0.25D;

    public static final int TOTAL_EFFECT_DURATION_AT_4_STACKS = 90; // in minutes
    public static final int EFFECT_AMPLIFIER_AT_4_STACKS = 3;
    public static final int BERYL_WINE_INNATE_EFFECT_DURATION = 4; // in minutes
    public static final int GLIMMERING_INNATE_EFFECT_DURATION = 6 * 60 * 20; // in ticks
    public static final int OPTIMAL_BERYL_WINE_EFFECTS = 2;
    public static final float BOTTLES_PER_INGREDIENT = 0.25F;


    public static final Map<Item, Item> WINE_MAP = Map.of(
            ModItems.GRAPES.get(), ModItems.RED_WINE_BOTTLE.get(),
            Items.SWEET_BERRIES, ModItems.BURGUNDY_WINE_BOTTLE.get(),
            Items.MELON_SLICE, ModItems.BERYL_WINE_BOTTLE.get(),
            Items.GLOW_BERRIES, ModItems.GLOWING_WINE_BOTTLE.get(),
            Items.APPLE, ModItems.CIDER_BOTTLE.get(),
            ModItems.WANDERBERRIES.get(), ModItems.WANDERING_WINE_BOTTLE.get(),
            Items.GOLDEN_APPLE, ModItems.GLIMMERING_CIDER_BOTTLE.get(),
            Items.ENCHANTED_GOLDEN_APPLE, ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE.get(),
            Items.HONEY_BLOCK, ModItems.MEAD_BOTTLE.get()
    );


    public static final Map<Item, Integer> WINE_COLORS = Map.of(
            ModItems.RED_WINE_BOTTLE.get(), 0x7A2842,
            ModItems.BURGUNDY_WINE_BOTTLE.get(), 0x751516,
            ModItems.BERYL_WINE_BOTTLE.get(), 0x216C16,
            ModItems.GLOWING_WINE_BOTTLE.get(), 0xC59500,
            ModItems.CIDER_BOTTLE.get(), 0xAA531B,
            ModItems.WANDERING_WINE_BOTTLE.get(), 0x027574,
            ModItems.GLIMMERING_CIDER_BOTTLE.get(), 0xF0F374,
            ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE.get(), 0xEBBEE3,
            ModItems.MEAD_BOTTLE.get(), 0xFF9116
    );

    public static final Set<Item> WINE_INGREDIENTS = WINE_MAP.keySet();

    public static final Map<Item, Float> SPECIAL_FERMENTATION_FACTORS = Map.of(
            ModItems.BURGUNDY_WINE_BOTTLE.get(), 0.5F,
            ModItems.GLIMMERING_CIDER_BOTTLE.get(), 2F,
            ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE.get(), 6F

    );

    public static final Map<Set<Item>, Holder<MobEffect>> ADDITIVE_MAP = Map.ofEntries(
            Map.entry(Set.of(Items.WITHER_ROSE), MobEffects.WITHER),
            Map.entry(Set.of(Items.CLOSED_EYEBLOSSOM), MobEffects.SLOWNESS),
            Map.entry(Set.of(Items.WARPED_FUNGUS, Items.CRIMSON_FUNGUS, Items.TORCHFLOWER,
                    ModItems.CRIMSON_SHELF_FUNGUS.get(), ModItems.WARPED_SHELF_FUNGUS.get()), MobEffects.FIRE_RESISTANCE),
            Map.entry(Set.of(Items.WILDFLOWERS, Items.OXEYE_DAISY, Items.OPEN_EYEBLOSSOM, Items.DANDELION, Items.SUNFLOWER), MobEffects.NIGHT_VISION),
            Map.entry(Set.of(Items.LILY_OF_THE_VALLEY, Items.ALLIUM), MobEffects.JUMP_BOOST),
            Map.entry(Set.of(Items.ORANGE_TULIP, Items.PINK_TULIP, Items.WHITE_TULIP, Items.RED_TULIP), MobEffects.SPEED),
            Map.entry(Set.of(Items.POPPY, Items.ROSE_BUSH), ModEffects.REACH),
            Map.entry(Set.of(Items.BLUE_ORCHID, Items.CORNFLOWER), MobEffects.WATER_BREATHING),
            Map.entry(Set.of(Items.PINK_PETALS, Items.LILAC, Items.PEONY, Items.SPORE_BLOSSOM, Items.CACTUS_FLOWER), MobEffects.HASTE),
            Map.entry(Set.of(Items.AZURE_BLUET, Items.PITCHER_PLANT), MobEffects.LUCK),
            Map.entry(Set.of(Items.SEAGRASS), MobEffects.DOLPHINS_GRACE),
            Map.entry(Set.of(Items.BROWN_MUSHROOM, Items.RED_MUSHROOM), MobEffects.INVISIBILITY)
    );


    public static final Set<Item> ADDITIVES = ADDITIVE_MAP.keySet().stream().flatMap(Set::stream).collect(Collectors.toSet());

    public static final Map<Item, MobEffectInstance> INNATE_EFFECTS = Map.of(
            ModItems.GLIMMERING_CIDER_BOTTLE.get(), new MobEffectInstance(MobEffects.ABSORPTION, GLIMMERING_INNATE_EFFECT_DURATION, 5, true, true),
            ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE.get(), new MobEffectInstance(MobEffects.HEALTH_BOOST, GLIMMERING_INNATE_EFFECT_DURATION, 5, true, true)
    );


    public static final List<Holder<MobEffect>> BERYL_WINE_EFFECTS =
            List.of(MobEffects.STRENGTH, MobEffects.REGENERATION, MobEffects.RESISTANCE);


    private final ItemStackContainer contents = new ItemStackContainer(8) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            CaskBlockEntity.this.setChanged();
        }

        @Override
        public boolean isValid(int slot, ItemResource resource) {
            return slot < 4 ? (canAddIngredient(resource.toStack(), this, slot)) : isAdditive(resource.toStack());
        }
    };


    private final ResourceHandler<ItemResource> itemHandler =
            new RestrictedItemHandler(contents, _ -> !isFermenting() && !hasWine(), _ -> false);

    private long sealingTime;
    private long completionTime;
    private double fermentationProgress;
    private int maxWineAmount;
    private int wineAmount;
    private ItemStack wine = ItemStack.EMPTY;

    public CaskBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.CASK.get(), pos, blockState);
    }

    private static boolean isIngredient(ItemStack stack) {
        return WINE_INGREDIENTS.contains(stack.getItem());
    }

    public static boolean isAdditive(ItemStack stack) {
        return ADDITIVES.contains(stack.getItem());
    }

    private static float getBottleRatio(WineBottleItem wineType) {
        return isIsSpecialWine(wineType) ? BOTTLES_PER_INGREDIENT * 2F : BOTTLES_PER_INGREDIENT;
    }

    private static boolean isIsSpecialWine(WineBottleItem wineType) {
        return wineType != null && (wineType == ModItems.ENCHANTED_GLIMMERING_CIDER_BOTTLE.get()
                || wineType == ModItems.GLIMMERING_CIDER_BOTTLE.get());
    }

    public static boolean canSeal(ItemStackContainer caskContents) {
        return getIngredientCount(caskContents) >= (1 / getBottleRatio(getWineType(caskContents)));
    }

    public static boolean canAddIngredient(ItemStack stack, ItemStackContainer contents) {
        return canAddIngredient(stack, contents, -1);
    }

    public static boolean canAddIngredient(ItemStack stack, ItemStackContainer contents, int slot) {
        if (!isIngredient(stack) || slot >= 4) {
            return false;
        }

        Item currentIngredient = null;
        int currentSlot = -1;
        int occupiedCount = 0;

        for (int i = 0; i < 4; i++) {
            ItemStack currentStack = contents.getStackInSlot(i);
            if (!currentStack.isEmpty()) {
                currentIngredient = currentStack.getItem();
                currentSlot = i;
                occupiedCount++;
            }
        }
        if (currentIngredient == null || currentIngredient == stack.getItem()) {
            return true;
        }
        return slot >= 0 && currentSlot == slot && occupiedCount == 1;
    }

    public static WineBottleItem getWineType(ItemStackContainer contents) {
        for (int i = 0; i < 4; i++) {
            ItemStack stack = contents.getStackInSlot(i);
            if (!stack.isEmpty()) {
                return (WineBottleItem) WINE_MAP.getOrDefault(stack.getItem(), null);
            }
        }
        return null;
    }

    public static int getIngredientCount(ItemStackContainer contents) {
        int count = 0;
        for (int i = 0; i < 4; i++) {
            count += contents.getStackInSlot(i).getCount();
        }
        return count;
    }

    public void seal() {
        sealingTime = level.getGameTime();
        WineBottleItem wineType = getWineType();
        if (wineType == null) {
            return;
        }
        int ingredientCount = getIngredientCount(this.contents);
        maxWineAmount = getBottleCount(wineType, ingredientCount);
        setCompletionTime(wineType);
        List<ItemStack> additives = getAdditives();
        wine = createWine(wineType, additives);
        contents.clear();
        setChanged();
        if (!level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
        SoundHelper.sound(ModSounds.CASK_SEAL).at(getBlockPos()).withPitch(0.5f).play(level);
    }

    public void updateFermentation() {
        long currentTime = level.getGameTime();
        if (currentTime < completionTime) {
            fermentationProgress = (currentTime - sealingTime) / (double) (completionTime - sealingTime);
            setChangedNoBlockUpdate();
            return;
        }
        completeFermentation(currentTime);
    }

    private void completeFermentation(long currentTime) {
        fermentationProgress = 1D;
        wineAmount = maxWineAmount;
        updateWine(currentTime);
        completionTime = 0L;
        sealingTime = 0L;
        setChanged();
    }

    public ItemStack dispenseBottle() {
        if (wineAmount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = wine.copy();

        if (wineAmount > 1) {
            wineAmount--;
        } else {
            resetCask();
        }
        setChanged();
        return stack;
    }

    private void resetCask() {
        contents.clear();
        maxWineAmount = 0;
        wineAmount = 0;
        wine = ItemStack.EMPTY;
        completionTime = 0L;
        sealingTime = 0L;
        fermentationProgress = 0D;
    }

    private void setCompletionTime(WineBottleItem wineType) {
        double fermentationFactor = SPECIAL_FERMENTATION_FACTORS.getOrDefault(wineType, 1F);
        double baseFermentationTime =
                ModConfig.Progression.Homesteading.Wine.FERMENTATION_MINUTES.getAsDouble() * (1 + maxWineAmount / 4D)
                        * 1200D * fermentationFactor;
        double totalFermentationTime = baseFermentationTime + (baseFermentationTime
                * floatInRange((float) -FERMENTATION_TIME_RANDOMNESS, (float) FERMENTATION_TIME_RANDOMNESS, level.getRandom()));
        completionTime = (long) (sealingTime + totalFermentationTime);
    }

    private int getBottleCount(WineBottleItem wineType, int ingredientCount) {
        float ratio = getBottleRatio(wineType);
        return (int) Math.ceil(ingredientCount * ratio);
    }

    private ItemStack createWine(WineBottleItem wineType, List<ItemStack> additives) {
        ItemStack wine = new ItemStack(wineType);
        MobEffectInstance innateEffect = getInnateEffect(wineType);

        Map<Holder<MobEffect>, Integer> effectCounts = new HashMap<>();

        for (ItemStack additive : additives) {
            Holder<MobEffect> effect = getAdditiveEffect(additive.getItem());
            if (effect != null) {
                effectCounts.put(effect, effectCounts.getOrDefault(effect, 0) + additive.getCount());
            }
        }

        List<MobEffectInstance> effects = new ArrayList<>();
        int durationMultiplier = wineType == ModItems.GLOWING_WINE_BOTTLE.get() ? 2 : 1;

        for (Map.Entry<Holder<MobEffect>, Integer> entry : effectCounts.entrySet()) {
            Holder<MobEffect> effect = entry.getKey();
            int count = entry.getValue();

            double countRatio = (double) count / 256D;
            double totalDuration = countRatio * TOTAL_EFFECT_DURATION_AT_4_STACKS * 1200;
            int perBottleDuration = (int) Math.ceil(totalDuration / maxWineAmount);
            int amplifier = ModUtils.intRound(countRatio * EFFECT_AMPLIFIER_AT_4_STACKS);

            effects.add(new MobEffectInstance(effect, perBottleDuration * durationMultiplier,
                    amplifier, true, true));
        }

        if (effects.size() > OPTIMAL_BERYL_WINE_EFFECTS && wineType == ModItems.BERYL_WINE_BOTTLE.get()) {
            effects.replaceAll(effect -> new MobEffectInstance(effect.getEffect(),
                    effect.getDuration() / 2, effect.getAmplifier(), effect.isAmbient(), effect.isVisible()));
        }

        WineData wineData = new WineData(getBottlingLocation(),
                completionTime, effects, innateEffect, temperature());
        // Note! completion time here is approximate, the actual time may vary.
        // The actual completion time is only truly set when fermentation finishes in updateWine()
        // Same goes for the globalpos and temperature
        wine.set(ModDataComponents.WINE_DATA, wineData);
        return wine;
    }

    private MobEffectInstance getInnateEffect(WineBottleItem wineType) {
        if (wineType == ModItems.BERYL_WINE_BOTTLE.get()) {
            return new MobEffectInstance(getBerylWineEffect(),
                    BERYL_WINE_INNATE_EFFECT_DURATION * 60 * 20, 0, true, true);
        }
        return INNATE_EFFECTS.get(wineType);

    }

    private Holder<MobEffect> getBerylWineEffect() {
        return BERYL_WINE_EFFECTS.get(level.getRandom().nextInt(BERYL_WINE_EFFECTS.size()));
    }

    private void updateWine(long currentTime) {
        WineData oldData = wine.get(ModDataComponents.WINE_DATA);
        WineData newData = new WineData(getBottlingLocation(), currentTime,
                oldData.baseEffects(), oldData.innateEffect(), temperature());
        wine.set(ModDataComponents.WINE_DATA, newData);
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        return itemHandler;
    }

    public ItemStackContainer getContents() {
        return contents;
    }

    public GlobalPos getBottlingLocation() {
        return GlobalPos.of(level.dimension(), getBlockPos());
    }

    public boolean isFermenting() {
        return sealingTime != 0L && completionTime != 0L && fermentationProgress < 1.0D;
    }

    public boolean shouldDropItems() {
        return !isFermenting() && !hasWine();
    }

    public boolean hasWine() {
        return wineAmount > 0;
    }

    public double getFermentationProgress() {
        return fermentationProgress;
    }

    private float temperature() {
        return getTemperature(level, worldPosition);
    }

    public List<ItemStack> getAdditives() {
        List<ItemStack> additives = new ArrayList<>();
        for (int i = 4; i < contents.size(); i++) {
            ItemStack stack = contents.getStackInSlot(i);
            if (!stack.isEmpty()) {
                additives.add(stack);
            }
        }
        return additives;
    }


    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (shouldDropItems()) {
            dropItems(level, pos);
        } else {
            CaskData caskData = new CaskData
                    (sealingTime, completionTime, fermentationProgress, maxWineAmount, wineAmount, wine);
            ItemStack stack = new ItemStack(ModBlocks.CASK.get());
            stack.set(ModDataComponents.CASK_DATA, caskData);
            Containers.dropItemStack(level,
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    stack
            );
        }
    }

    public double getFillPercentage() {
        return maxWineAmount == 0 ? 0 : (double) wineAmount / maxWineAmount;
    }

    public WineBottleItem getWineType() {
        for (int i = 0; i < 4; i++) {
            ItemStack stack = contents.getStackInSlot(i);
            if (!stack.isEmpty()) {
                return (WineBottleItem) WINE_MAP.getOrDefault(stack.getItem(), null);
            }
        }
        return wine == ItemStack.EMPTY ? null : (WineBottleItem) wine.getItem();
    }

    public int getWineColor() {
        return WINE_COLORS.getOrDefault(wine.getItem(), 0);
    }

    public void dropItems(Level level, BlockPos pos) {
        List<ItemStack> items = new ArrayList<>();
        items.add(new ItemStack(ModBlocks.CASK.get()));
        for (int i = 0; i < contents.size(); i++) {
            items.add(contents.getStackInSlot(i));
        }
        dropContents(level, pos, NonNullList.copyOf(items));
        contents.clear();
    }

    private Holder<MobEffect> getAdditiveEffect(Item additive) {
        for (Set<Item> key : ADDITIVE_MAP.keySet()) {
            if (key.contains(additive)) {
                return ADDITIVE_MAP.get(key);
            }
        }
        return null;
    }

    @Override
    public int comparatorOutput(BlockState state, Level level, BlockPos pos, Direction direction) {
        if (hasWine()) return redstoneSignal(getFillPercentage());
        if (isFermenting()) return redstoneSignal(fermentationProgress);
        return contents.comparatorOutput();
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter input) {
        super.applyImplicitComponents(input);
        CaskData newData = input.get(ModDataComponents.CASK_DATA.get());
        if (newData != null) {
            this.sealingTime = newData.sealingTime();
            this.completionTime = newData.completionTime();
            this.fermentationProgress = newData.fermentationProgress();
            this.maxWineAmount = newData.maxWineAmount();
            this.wineAmount = newData.wineAmount();
            this.wine = newData.wine();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("sealingTime", sealingTime);
        output.putLong("completionTime", completionTime);
        output.putDouble("fermentationProgress", fermentationProgress);
        output.putInt("maxWineAmount", maxWineAmount);
        output.putInt("wineAmount", wineAmount);
        if (!wine.isEmpty()) {
            output.storeNullable("wine", ItemStack.CODEC, wine);
        }
        contents.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.sealingTime = input.getLongOr("sealingTime", 0L);
        this.completionTime = input.getLongOr("completionTime", 0L);
        this.fermentationProgress = input.getDoubleOr("fermentationProgress", 0D);
        this.maxWineAmount = input.getIntOr("maxWineAmount", 0);
        this.wineAmount = input.getIntOr("wineAmount", 0);
        this.wine = input.read("wine", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.contents.deserialize(input);
    }


}
