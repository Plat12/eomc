package net.plat12.essenceofminecraft.util.payload;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class ClientStorage {
    public static final long FALLBACK_SEED = -1L;
    private static final LinkedList<ResourceKey<Enchantment>> DISCOVERED_ENCHANTMENTS = new LinkedList<>();
    private static RecipeMap clientRecipes;
    private static long seed = FALLBACK_SEED;
    private static int timeSinceDeath = 0;
    private static boolean usingCustomPanorama = true;
    private static boolean isShiftKeyDown = false;

    public static long getSeed() {
        return seed;
    }

    public static void setSeed(long newSeed) {
        seed = newSeed;
    }

    public static int getTimeSinceDeath() {
        return timeSinceDeath;
    }

    public static void setTimeSinceDeath(int newTime) {
        timeSinceDeath = newTime;
    }

    public static List<ResourceKey<Enchantment>> getDiscoveredEnchantments() {
        return Collections.unmodifiableList(DISCOVERED_ENCHANTMENTS);
    }

    public static void setDiscoveredEnchantments(List<ResourceKey<Enchantment>> enchantments) {
        DISCOVERED_ENCHANTMENTS.clear();
        DISCOVERED_ENCHANTMENTS.addAll(enchantments);
    }

    public static RecipeMap getClientRecipes() {
        return clientRecipes;
    }

    public static void setClientRecipes(RecipeMap map) {
        clientRecipes = map;
    }

    public static boolean isEnchantmentDiscovered(ResourceKey<Enchantment> enchantment) {
        return DISCOVERED_ENCHANTMENTS.contains(enchantment);
    }

    public static void discoverEnchantments(Collection<ResourceKey<Enchantment>> enchantments) {
        for (ResourceKey<Enchantment> enchantment : enchantments) {
            if (!DISCOVERED_ENCHANTMENTS.contains(enchantment)) {
                DISCOVERED_ENCHANTMENTS.addFirst(enchantment);
            }
        }
    }


    public static void reset() {
        DISCOVERED_ENCHANTMENTS.clear();
        seed = FALLBACK_SEED;
        timeSinceDeath = 0;
        clientRecipes = null;
    }


    public static boolean usingCustomPanorama() {
        return usingCustomPanorama;
    }

    public static void toggleCustomPanorama() {
        usingCustomPanorama = !usingCustomPanorama;
    }

    public static boolean isShiftKeyDown() {
        return isShiftKeyDown;
    }

    public static void setShiftKeyDown(boolean value) {
        isShiftKeyDown = value;
    }

}
