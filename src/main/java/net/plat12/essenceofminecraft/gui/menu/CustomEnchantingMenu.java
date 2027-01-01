package net.plat12.essenceofminecraft.gui.menu;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.plat12.essenceofminecraft.block.entity.entities.CustomEnchantingTableBlockEntity;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.gui.ModMenus;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.container.ItemStackContainer;
import net.plat12.essenceofminecraft.util.payload.clienttoserver.EnchantmentUpdatePacket;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.*;
import static net.plat12.essenceofminecraft.util.ModUtils.giveOrDrop;
import static net.plat12.essenceofminecraft.util.ModUtils.intRound;

public class CustomEnchantingMenu extends AbstractBlockEntityMenu<CustomEnchantingTableBlockEntity> {

    public static final int ENCHANT_ID = 0;
    public static final int DISCOVER_ID = 1;
    public static final int RANDOM_ENCHANT_ID = 2;
    private final Level level;
    private final Player player;

    private final ItemStackContainer enchantableSlot;
    private final ItemStackContainer essenceSlot;

    private final Map<ResourceKey<Enchantment>, Integer> enchantMap;
    private Map<ResourceKey<Enchantment>, Integer> randomEnchantments;
    private int neededEssence;
    private int neededEssenceForRandom;


    public CustomEnchantingMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf byteBuf) {
        this(containerId, playerInventory, null, (CustomEnchantingTableBlockEntity) blockEntityFromBuffer(byteBuf));
    }

    public CustomEnchantingMenu(int containerId, Inventory inventory, Player player, CustomEnchantingTableBlockEntity enchantingTable) {
        super(ModMenus.CUSTOM_ENCHANTING_TABLE_MENU.get(), containerId, enchantingTable);

        this.level = enchantingTable.getLevel() instanceof ServerLevel serverLevel ? serverLevel : ModUtils.MC.getLevel();
        this.player = player instanceof ServerPlayer serverPlayer ? serverPlayer : ModUtils.MC.getPlayer();

        this.enchantableSlot = createEnchantableSlot();
        this.essenceSlot = createEssenceSlot();
        this.enchantMap = new HashMap<>();
        this.randomEnchantments = new HashMap<>();
        setupSlots(inventory);
        blockEntity.openMenu();
    }

    private ItemStackContainer createEnchantableSlot() {
        return new ItemStackContainer(1) {
            @Override
            public boolean isValid(int index, ItemResource resource) {
                ItemStack stack = resource.toStack();
                return EnchantmentUtils.isEnchantableAndUnenchanted(stack) ||
                        EnchantmentUtils.hasUndiscoveredEnchantments(stack, level, player);
            }

            @Override
            protected int getCapacity(int index, ItemResource resource) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                CustomEnchantingMenu.this.updateRandomEnchantments();
                CustomEnchantingMenu.this.resetEnchants();
            }
        };
    }

    private void resetEnchants() {
        this.enchantMap.clear();
        this.neededEssence = 0;
    }


    private ItemStackContainer createEssenceSlot() {
        return new ItemStackContainer(1) {
            private boolean draining = false;

            @Override
            public boolean isValid(int index, ItemResource resource) {
                ItemStack stack = resource.toStack();
                return getEssenceValue(stack) > 0 || stack.has(ModDataComponents.STORED_ESSENCE);
            }

            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                if (draining) return;
                draining = true;
                try {
                    setStackInSlot(index, drainEssence(getStackInSlot(index)));
                } finally {
                    draining = false;
                }
            }
        };
    }

    private void setupSlots(Inventory playerInventory) {
        this.addSlot(new ResourceHandlerSlot(enchantableSlot, enchantableSlot::set, 0, 8, 130, Slot.Section.INPUT));
        this.addSlot(new ResourceHandlerSlot(essenceSlot, essenceSlot::set, 0, 134, 130, Slot.Section.SECOND_INPUT));
        addPlayerSlots(playerInventory, 154);
    }


    private ItemStack getEnchantableStack() {
        ItemStack stack = getItemInEnchantableSlot();
        return (!stack.isEmpty() && EnchantmentUtils.isEnchantableAndUnenchanted(stack)) ? stack : null;
    }

    private ItemStack getDiscoverableStack() {
        ItemStack stack = getItemInEnchantableSlot();
        return (!stack.isEmpty() && EnchantmentUtils.hasUndiscoveredEnchantments(stack, level, player)) ? stack : null;
    }

    public boolean hasDiscoverableStack() {
        return this.getDiscoverableStack() != null;
    }


    public boolean hasAnyUsableItem() {
        return this.enchantableSlot.isValid(0);
    }

    public boolean hasEnchantableStack() {
        return getEnchantableStack() != null;
    }

    public void updateEnchantment(EnchantmentUpdatePacket packet) {
        ResourceKey<Enchantment> key = packet.enchantment();
        if (packet.level() > 0 && !this.enchantMap.containsKey(key)) {
            Registry<Enchantment> registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            if (this.enchantMap.size() >= getMaxEnchantsForItem()
                    || !getEnchantmentsToDisplay().contains(key)
                    || !EnchantmentHelper.isEnchantmentCompatible(
                    this.enchantMap.keySet().stream().<Holder<Enchantment>>map(registry::getOrThrow).toList(),
                    registry.getOrThrow(key))) {
                return;
            }
        }
        int newLevel = packet.level() > 0 ? Math.min(packet.level(), getMaxLevelFor(key)) : 0;
        if (newLevel > 0) {
            this.enchantMap.put(key, newLevel);
        } else {
            this.enchantMap.remove(key);
        }
        this.neededEssence = computeEssenceCost(enchantMap, false);
    }

    public boolean enchant() {
        if (enchantMap.isEmpty() || !hasEnchantableStack() || !canEnchant()) {
            return false;
        }
        final int cost = this.neededEssence;
        ItemStack enchantableStack = this.getEnchantableStack();
        EnchantmentUtils.applyEnchantments(enchantableStack, enchantMap, level);
        enchantableStack.set(ModDataComponents.ESSENCE_USED_TO_ENCHANT, cost);
        blockEntity.consumeEssence(cost);
        setItemInEnchantableSlot(enchantableStack);
        playSound(SoundEvents.ENCHANTMENT_TABLE_USE);
        grantEnchantingAdvancements();
        return true;
    }

    private void grantEnchantingAdvancements() {
        if (this.player instanceof ServerPlayer p) {
            ModAdvancements.grantVanillaAdvancement(p, "story/enchant_item");
            if (blockEntity.isMaximal()) {
                ModAdvancements.grantCriterion(p, "max_enchanting_table");
            }
        }
    }


    public boolean enchantRandom() {
        ItemStack enchantableStack = this.getEnchantableStack();
        if (randomEnchantments.isEmpty() || enchantableStack == null || !canEnchantRandom()) {
            return false;
        }
        final int cost = this.neededEssenceForRandom;
        EnchantmentUtils.applyEnchantments(enchantableStack, randomEnchantments, level);
        enchantableStack.set(ModDataComponents.WAS_RANDOMLY_ENCHANTED, Unit.INSTANCE);
        enchantableStack.set(ModDataComponents.ESSENCE_USED_TO_ENCHANT, cost);
        blockEntity.consumeEssence(cost);
        setItemInEnchantableSlot(enchantableStack);
        player.onEnchantmentPerformed(enchantableStack, 0);
        updateRandomEnchantments();
        playSound(SoundEvents.ENCHANTMENT_TABLE_USE);
        grantEnchantingAdvancements();
        return true;
    }

    public boolean discover() {
        ItemStack discoverableStack = getDiscoverableStack();
        if (discoverableStack != null) {
            EnchantmentUtils.discoverEnchantments(level, player, discoverableStack);
            playSound(ModSounds.ENCHANTMENT_DISCOVERY.get());
            return true;
        }
        return false;
    }

    public void updateRandomEnchantments() {
        ItemStack enchantableStack = getEnchantableStack();
        if (enchantableStack == null) {
            randomEnchantments = Map.of();
            neededEssenceForRandom = 0;
            return;
        }
        this.randomEnchantments = blockEntity.getRandomEnchantments(level, enchantableStack, player.getEnchantmentSeed());
        this.neededEssenceForRandom = computeEssenceCost(randomEnchantments, true);
    }

    private int computeEssenceCost(Map<ResourceKey<Enchantment>, Integer> enchantmentMap, boolean randomized) {
        int baseCost = enchantmentMap.entrySet().stream()
                .mapToInt(entry -> EnchantmentUtils.getEssenceCost(entry.getKey(), entry.getValue(), level, randomized))
                .sum();
        ItemStack enchantableStack = this.getEnchantableStack();
        int cost = baseCost;
        if (enchantableStack != null) {
            double enchantabilityFactor = (double) BASELINE_ENCHANTABILITY / getItemEnchantability(enchantableStack);
            cost = (int) Math.ceil(enchantabilityFactor * baseCost);
        }
        double discount = this.getDiscount();
        return discount > 0.0D ? intRound(cost - (cost * discount)) : cost;
    }

    public boolean canEnchant() {
        return getEssenceAmount() >= neededEssence;
    }


    public boolean canEnchantRandom() {
        return getEssenceAmount() >= neededEssenceForRandom;
    }

    public boolean canDiscover() {
        return getDiscoverableStack() != null;
    }

    public List<ResourceKey<Enchantment>> getEnchantmentsToDisplay() {
        ItemStack enchantableStack = getEnchantableStack();
        return (enchantableStack != null) ?
                blockEntity.getDisplayedEnchantments(player, enchantableStack) :
                List.of();
    }

    public boolean hasAnyRandomEnchantments() {
        return !randomEnchantments.isEmpty();
    }


    private void dropAll(Player player) {
        ItemStack itemInEnchantableSlot = getItemInEnchantableSlot();
        if (!itemInEnchantableSlot.isEmpty()) {
            giveOrDrop(player, itemInEnchantableSlot);
        }
        ItemStack essenceItem = getEssenceItem();
        if (!essenceItem.isEmpty()) {
            giveOrDrop(player, essenceItem);
        }
    }

    private @NotNull ItemStack getEssenceItem() {
        return essenceSlot.getStackInSlot(0);
    }


    public @NotNull ItemStack getItemInEnchantableSlot() {
        return enchantableSlot.getStackInSlot(0);
    }

    public void setItemInEnchantableSlot(ItemStack stack) {
        enchantableSlot.setStackInSlot(0, stack);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.dropAll(player);
        blockEntity.closeMenu();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        return clickButton(id);
    }

    public boolean clickButton(int id) {
        return switch (id) {
            case ENCHANT_ID -> this.enchant();
            case DISCOVER_ID -> this.discover();
            case RANDOM_ENCHANT_ID -> this.enchantRandom();
            default -> false;
        };
    }


    private ItemStack drainEssence(ItemStack stack) {
        int maxDrainableEssence = ModConfig.Crafting.Enchanting.Table.MAX_ESSENCE.getAsInt() - blockEntity.getStoredEssence();
        if (maxDrainableEssence <= 0) return stack;
        if (EnchantmentUtils.getEssenceValue(stack) > 0) {
            int count = stack.getCount();
            int toDrain = Math.min(maxDrainableEssence, count);
            blockEntity.addEssence(toDrain);
            if (toDrain == count) return ItemStack.EMPTY;

            stack.shrink(toDrain);
            return stack;
        }
        int storedEssence = stack.getOrDefault(ModDataComponents.STORED_ESSENCE, 0);
        if (storedEssence <= 0) return stack;
        int count = stack.getCount();
        if (count == 1 && maxDrainableEssence < storedEssence) {
            blockEntity.addEssence(maxDrainableEssence);
            stack.set(ModDataComponents.STORED_ESSENCE, storedEssence - maxDrainableEssence);
            return stack;
        }
        int emptiedBottles = Math.min(count, maxDrainableEssence / storedEssence);
        if (emptiedBottles == 0) return stack;
        blockEntity.addEssence(emptiedBottles * storedEssence);
        ItemStack glassBottles = new ItemStack(Items.GLASS_BOTTLE, emptiedBottles);
        if (emptiedBottles == count) return glassBottles;
        giveOrDrop(player, glassBottles);
        stack.shrink(emptiedBottles);
        return stack;
    }

    public double getEssencePercentage() {
        return blockEntity.getEssencePercentage();
    }


    public int getEssenceAmount() {
        return blockEntity.getStoredEssence();
    }


    public int getLibrarySlots() {
        return blockEntity.getLibrarySlots();
    }


    public int getMaxLevelFor(ResourceKey<Enchantment> enchantment) {
        return blockEntity.getMaxLevelFor(enchantment);
    }
    public int getMaxEnchantsForItem() {
        return blockEntity.getMaxEnchantsFor(getItemInEnchantableSlot());
    }

    public int getLevelCountForItem() {
        return blockEntity.getLibraryLevels().getLevelCountMatching(getItemInEnchantableSlot());
    }

    public int getLevelCountForEnchant(Enchantment enchantment) {
        return blockEntity.getLibraryLevels().getLevelCount(EnchantmentUtils.toHolder(enchantment, level));

    }

    public double getDiscount() {
        return blockEntity.getDiscount();
    }

    public int getRandomEnchantCount() {
        return this.randomEnchantments.size();
    }

    public int getNeededEssence() {
        return neededEssence;
    }

    public int getBookCount() {
        return blockEntity.getBookCount();
    }

    public boolean canEnchant(Holder<Enchantment> enchantment) {
        return blockEntity.canEnchant(enchantment);
    }




}